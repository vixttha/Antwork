package org.antwork.core.mic;
import java.util.*;
import org.antwork.core.biology.LifeStage;
import org.antwork.core.identity.*;
import org.antwork.core.species.*;
import static org.antwork.core.mic.BrainContracts.*;
import static org.antwork.core.mic.BehaviorMachine.*;

/**
 * Headless individual fixture execution. Owns only behavioral state, never biological state or world mutation.
 * All entry points confined to the constructing server/scheduler thread.
 */
public final class MechanicalBrain {
    public record Intent(AntId ant,Scope scope,long tick,long revision,long sequence,Choice goal,Action action){}
    public record Receipt(Intent intent,Result result){}
    public record Inspector(long tick,State state,Choice goal,String reason,int score){}
    private final Thread owner=Thread.currentThread();private final AntId id;private final SpeciesRegistry registry;private final long seed;
    private final BehaviorMachine machine=new BehaviorMachine();
    private final RetryWindow retries=new RetryWindow();
    private final IdempotentLedger ledger=new IdempotentLedger(64);
    private Choice active,previous;private long committedAt,lastDecision=-1,previousUntil,lastTick=-1,lastRevision=-1,sequence,lastProgress;
    private Scope scope;private String profileVersion;
    private Cursor cursor;private BoundedPlanner planner;private Intent pending;private boolean failed, safeFallback;
    private int lastConsumedUnits;
    private final ArrayDeque<Inspector> trace=new ArrayDeque<>();private final boolean diagnostics;
    public MechanicalBrain(AntId id,SpeciesRegistry registry,long seed,boolean diagnostics){
        this.id=Objects.requireNonNull(id);this.registry=Objects.requireNonNull(registry);if(!registry.isFrozen())throw new IllegalArgumentException("freeze registry");
        this.seed=seed;this.diagnostics=diagnostics;
    }
    public AntId id(){return id;}
    public SpeciesRegistry registry(){return registry;}
    public boolean canAcceptOnCurrentThread(){return Thread.currentThread()==owner&&!failed;}
    public int lastConsumedUnits(){thread();return lastConsumedUnits;}
    public String lastMachineReason(){thread();return machine.lastReason();}
    private void thread(){if(Thread.currentThread()!=owner)throw new IllegalStateException("server thread only");if(failed)throw new IllegalStateException("fail-stop");}
    private void record(long tick,String reason,int score){
        if(!diagnostics)return;if(trace.size()>=64)trace.removeFirst();trace.addLast(new Inspector(tick,machine.state(),active,reason,score));
    }
    public List<Inspector> trace(){thread();return List.copyOf(trace);}
    public State state(){thread();return machine.state();}
    public Optional<Choice> active(){thread();return Optional.ofNullable(active);}
    private SpeciesProfile profile(Snapshot s){
        if(!s.bio().id().equals(id))throw new IllegalArgumentException("identity");
        SpeciesProfile p=registry.getOrThrow(s.bio().speciesId());
        BrainContracts.validateProfile(p,s.profileVersion());
        return p;
    }
    private void clear(){if(cursor!=null)cursor.cancel();cursor=null;planner=null;pending=null;active=null;}
    private void recover(long tick,String reason){
        clear();machine.transition(tick,State.RECOVERING,false,false);record(tick,reason,0);
    }
    private static List<Action> flattenTemplate(Choice c){
        Node n=BehaviorMachine.template(c);return n.type()==NodeType.ACTION?List.of(n.action()):n.children().stream().map(Node::action).toList();
    }
    private void start(Snapshot s,Choice c){
        active=c;committedAt=s.tick();lastProgress=s.tick();
        if(machine.state()==State.IDLE)machine.transition(s.tick(),State.SENSING,false,false);
        if(machine.state()!=State.SENSING||!machine.transition(s.tick(),State.PLANNING,false,false))throw new IllegalStateException("start state");
        List<Action> actions=flattenTemplate(c);
        if(actions.size()>8)throw new IllegalArgumentException("template plan bound");
        List<BoundedPlanner.Step> steps=new ArrayList<>();
        for(int i=0;i<actions.size();i++)steps.add(new BoundedPlanner.Step(actions.get(i),(1L<<i)-1,1L<<i,0,1));
        // A locally observed food target needs no additional locating action. A scoped
        // report may instead use the explicit locate step; both reach the same predicates.
        if(c.goal()==Goal.FORAGE&&s.validTarget(c.target()).filter(t->t.origin()==Origin.LOCAL).isPresent()){
            steps.set(0,new BoundedPlanner.Step(Action.LOCATE_FOOD,0,1,0,3));
            steps.add(new BoundedPlanner.Step(Action.SCAN_LOCAL,0,1,0,1));
        }
        planner=new BoundedPlanner(0,(1L<<actions.size())-1,steps,s.tick(),s.revision());
    }
    /** At most one intent per tick. Inputs are immutable authorized fixture snapshots. */
    public Optional<Intent> tick(Snapshot s,List<Candidate> candidates){
        thread();SpeciesProfile p=profile(s);if(s.tick()<=lastTick||s.revision()<lastRevision)throw new IllegalArgumentException("stale tick/revision");
        // Authoritative death is processed even if optional candidate data is unavailable.
        if(s.bio().stage()!=LifeStage.DEAD&&machine.state()!=State.TERMINAL)BrainContracts.validateCandidates(s,candidates);
        int units=1;
        lastTick=s.tick();
        if(s.bio().stage()==LifeStage.DEAD){clear();machine.transition(s.tick(),State.TERMINAL,true,false);lastRevision=s.revision();lastConsumedUnits=units;return Optional.empty();}
        if(machine.state()==State.TERMINAL){lastConsumedUnits=units;return Optional.empty();}
        boolean changed=lastRevision>=0&&(s.revision()!=lastRevision||!Objects.equals(scope,s.scope())||!Objects.equals(profileVersion,s.profileVersion()));
        lastRevision=s.revision();scope=s.scope();profileVersion=s.profileVersion();retries.revise(s.revision());
        if(active!=null&&(changed||!eligible(s,p,active)||s.tick()-lastProgress>=40)){
            if(!changed&&eligible(s,p,active))retries.fail(active,pending==null?null:pending.action(),s.tick(),s.revision());
            recover(s.tick(),"invalidated/no_progress");lastConsumedUnits=units;return Optional.empty();
        }
        if(machine.state()==State.RECOVERING){machine.transition(s.tick(),State.IDLE,false,false);lastConsumedUnits=units;return Optional.empty();}
        if(pending!=null){lastConsumedUnits=units;return Optional.empty();}
        if(lastDecision<0||s.tick()-lastDecision>=20||s.emergency()){
            for(Candidate c:candidates){
                if(c.choice().target()!=null){
                    s.validTarget(c.choice().target()).ifPresent(t->retries.observeFresh(c.choice(),t.observedAt(),s.revision()));
                }
            }
            var allowed=candidates.stream().filter(c->{
                if(safeFallback&&c.choice().target()!=null)return false;
                if(s.emergency())return true;
                long observedAt=c.choice().target()==null?0L:s.validTarget(c.choice().target()).map(Target::observedAt).orElse(0L);
                return retries.permittedWithObservation(c.choice(),s.tick(),s.revision(),observedAt)
                        &&(!c.choice().equals(previous)||s.tick()>=previousUntil);
            }).toList();
            safeFallback=false;
            units=Math.min(128,units+Math.max(1,allowed.size()));
            var selected=BrainContracts.select(s,p,allowed,seed);lastDecision=s.tick();
            Choice winner=selected.selectedAction().orElse(null);
            int winScore=selected.evaluations().stream().filter(e->e.action().equals(winner)).mapToInt(e->e.finalScoreBp()).findFirst().orElse(0);
            if(active!=null&&winner!=null&&!winner.equals(active)&&s.tick()-committedAt>=20){
                int old=selected.evaluations().stream().filter(e->e.action().equals(active)&&e.gatePassed()).mapToInt(e->e.finalScoreBp()).findFirst().orElse(-1);
                if((!winner.equals(previous)||s.tick()>=previousUntil)&&(old<0||winScore-old>=500)){
                    previous=active;previousUntil=Math.addExact(s.tick(),20);recover(s.tick(),"goal_switch");lastConsumedUnits=units;return Optional.empty();
                }
            }
            if(active==null&&winner!=null&&(!winner.equals(previous)||s.tick()>=previousUntil||s.emergency()))start(s,winner);
            record(s.tick(),"selection",winScore);
        }
        if(active==null){lastConsumedUnits=units;return Optional.empty();}
        if(machine.state()==State.PLANNING){
            var r=planner.advance(s.tick(),s.revision(),1);
            units=Math.min(128,units+Math.max(1,planner.lastStepUnits()));
            if(r==BoundedPlanner.Status.RUNNING){lastConsumedUnits=units;return Optional.empty();}
            if(r!=BoundedPlanner.Status.SUCCESS){
                retries.fail(active,null,s.tick(),s.revision());safeFallback=true;recover(s.tick(),"no_plan");lastConsumedUnits=units;return Optional.empty();
            }
            List<Action> actions=planner.plan();if(actions.isEmpty()){recover(s.tick(),"empty_plan");lastConsumedUnits=units;return Optional.empty();}
            cursor=new Cursor(Node.seq(actions.toArray(Action[]::new)));planner=null;
            if(!machine.transition(s.tick(),State.EXECUTING,false,false)){lastConsumedUnits=units;return Optional.empty();}
        }
        if(machine.state()!=State.EXECUTING){lastConsumedUnits=units;return Optional.empty();}
        Optional<Action> action=cursor.next(32);
        units=Math.min(128,units+Math.max(1,cursor.lastStepUnits()));
        if(action.isEmpty()){lastConsumedUnits=units;return Optional.empty();}
        pending=new Intent(id,s.scope(),s.tick(),s.revision(),sequence=Math.incrementExact(sequence),active,action.get());
        machine.transition(s.tick(),State.WAITING,false,false);
        lastConsumedUnits=Math.min(128,units+1);
        return Optional.of(pending);
    }
    /** Only confirms a fixture outcome. No arbitrary effect callback. */
    public Optional<Receipt> accept(Snapshot s,Intent intent,Result result){
        thread();SpeciesProfile p=profile(s);Objects.requireNonNull(result);
        if(!intent.equals(pending)||s.tick()<intent.tick||s.tick()!=lastTick||s.revision()!=lastRevision||s.revision()!=intent.revision||
            !s.scope().equals(scope)||!s.scope().equals(intent.scope)||!eligible(s,p,intent.goal)||!Objects.equals(profileVersion,s.profileVersion()))return Optional.empty();
        if(s.tick()-intent.tick>=40)return Optional.empty();
        if(result==Result.RUNNING)return Optional.of(new Receipt(intent,result));
        long rev=ledger.currentRevision();
        try{
            IdempotentLedger.Outcome outcome=ledger.apply(new TransactionId("mic-"+intent.sequence,rev),rev,()->cursor.complete(result));
            if(outcome!=IdempotentLedger.Outcome.APPLIED)return Optional.empty();
            pending=null;lastProgress=s.tick();
            if(cursor.result().isPresent()){
                if(cursor.result().get()==Result.SUCCESS){retries.succeeded(active);machine.transition(s.tick(),State.EXECUTING,false,false);machine.transition(s.tick(),State.IDLE,false,false);clear();}
                else {retries.fail(active,intent.action(),s.tick(),s.revision());recover(s.tick(),"leaf_failure");}
            }else machine.transition(s.tick(),State.EXECUTING,false,false);
            return Optional.of(new Receipt(intent,result));
        }catch(RuntimeException|Error e){failed=true;throw e;}
    }
}
