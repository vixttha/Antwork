package org.antwork.core.mic;
import java.util.*;
import org.antwork.core.biology.LifeStage;
import org.antwork.core.identity.AntId;
import org.antwork.core.pheromone.PheromoneChannel;
import org.antwork.core.species.*;
import static org.antwork.core.mic.BrainContracts.*;
import static org.antwork.core.mic.BehaviorMachine.*;

/** Fixture-only coordinator with per-agent fail-stop isolation. No Minecraft world/resource mutations; confined to one thread. */
public final class HeadlessMicRuntime {
    public record TickOutcome(Optional<MechanicalBrain.Receipt> receipt,int claims,int signals){}
    private static final class Agent {
        final MechanicalBrain brain;final MechanicalMemory memory;
        final Scope scope;ColonyWork.Claim claim;boolean failed;
        Agent(MechanicalBrain b,Scope scope){brain=b;this.scope=scope;memory=new MechanicalMemory(MechanicalMemory.Type.DISCOVERY,scope);}
    }
    private final Thread owner=Thread.currentThread();
    private final SpeciesRegistry registry;private final long seed;
    private final Map<AntId,Agent> agents=new HashMap<>();
    private final Set<Scope> scopes=new HashSet<>();
    private final RouteNetwork routes=new RouteNetwork();
    private final ColonyWork work=new ColonyWork();private final ScopedSignals signals=new ScopedSignals();private final FixtureNavigation navigation=new FixtureNavigation();
    public HeadlessMicRuntime(SpeciesRegistry registry,long seed){this.registry=Objects.requireNonNull(registry);if(!registry.isFrozen())throw new IllegalArgumentException("registry");this.seed=seed;}
    private void guard(){if(Thread.currentThread()!=owner)throw new IllegalStateException("fixture authority unavailable");}
    public boolean publishDemand(ColonyWork.Demand d,long tick){guard();return work.publish(d,tick);}
    public int sample(ScopedSignals.Cell cell,long tick){guard();return signals.sample(cell,tick);}
    public int routes(){guard();return routes.size();}
    public boolean invalidateRoute(RouteNetwork.Edge edge){guard();return routes.invalidate(edge);}
    public Optional<RouteNetwork.Observation> route(RouteNetwork.Edge edge,long tick,long revision){guard();return routes.read(edge,tick,revision);}
    public int claims(){guard();return work.activeClaims();}
    public boolean isAgentFailed(AntId id){guard();Agent a=agents.get(id);return a!=null&&a.failed;}
    public boolean maintainSignals(long tick,int budget,Set<ScopedSignals.Cell> loaded){
        guard();
        if(!signals.isStaged()&&!signals.begin(tick))return false;
        return signals.advance(tick,budget,loaded);
    }
    private Agent agent(Snapshot s){
        Agent a=agents.get(s.bio().id());
        if(a!=null){if(!a.scope.equals(s.scope()))throw new IllegalArgumentException("scope migration deferred");return a;}
        if(agents.size()>=256||(!scopes.contains(s.scope())&&scopes.size()>=64))throw new IllegalStateException("fixture capacity");
        a=new Agent(new MechanicalBrain(s.bio().id(),registry,seed,false),s.scope());agents.put(s.bio().id(),a);scopes.add(s.scope());return a;
    }
    private void release(Agent a){if(a.claim!=null){work.release(a.claim);a.claim=null;}}
    public void unload(AntId id){guard();Agent a=agents.remove(id);if(a!=null){release(a);if(agents.values().stream().noneMatch(x->x.scope.equals(a.scope)))scopes.remove(a.scope);}}
    private static Goal goal(Kind k){return switch(k){case SAFE->Goal.SURVIVE;case HOME->Goal.MAINTAIN;case FOOD->Goal.FORAGE;case TASK->Goal.COLONY_WORK;case SIGNAL->Goal.SOCIAL;case DISCOVERY->Goal.EXPLORE;};}
    private static ScopedSignals.Cell trail(Target t){return new ScopedSignals.Cell(t.scope(),PheromoneChannel.FORAGING_TRAIL,t.pos());}
    /** Target ID doubles as fixture task ID for RESOURCE_OBSERVATION; no arbitrary task definitions. */
    private Optional<ColonyWork.Demand> demand(Snapshot s,String id){
        return work.read(s.scope(),id,s.tick(),s.revision()).filter(d->d.target().target().equals(id));
    }
    private List<Candidate> candidates(Snapshot s,Agent a,Map<Goal,Integer> urgency){
        List<Candidate> result=new ArrayList<>();
        var profile=registry.getOrThrow(s.bio().speciesId());
        for(Target t:s.targets()){
            Goal g=goal(t.kind());Choice c=new Choice(g,t.id());
            if(!eligible(s,profile,c))continue;
            Optional<ColonyWork.Demand> d=g==Goal.COLONY_WORK?demand(s,t.id()):Optional.empty();
            if(g==Goal.COLONY_WORK&&d.isEmpty())continue;
            int signal=(g==Goal.FORAGE||g==Goal.SOCIAL)?signals.sample(trail(t),s.tick()):0;
            int m=a.memory.read(t.id(),s.tick(),s.revision()).map(MechanicalMemory.Observation::confidence).orElse(0);
            result.add(new Candidate(c,new Factors(urgency.getOrDefault(g,0),d.map(ColonyWork.Demand::priority).orElse(0),signal,m,trait(s,g))));
        }
        Goal idle=s.emergency()?Goal.SURVIVE:Goal.MAINTAIN;
        if(result.size()<MAX_CANDIDATES) result.add(new Candidate(new Choice(idle,null),new Factors(0,0,0,0,trait(s,idle))));
        return List.copyOf(result);
    }
    public TickOutcome tick(Snapshot s,Map<Goal,Integer> urgency){
        return tick(s,urgency,Set.of());
    }
    /** Fixture-supplied blocked target receipts, never a live world query. */
    public TickOutcome tick(Snapshot s,Map<Goal,Integer> urgency,Set<String> blocked){
        guard();Objects.requireNonNull(s);Objects.requireNonNull(urgency);Objects.requireNonNull(blocked);
        if(urgency.size()>6)throw new IllegalArgumentException("urgency cap");
        urgency.forEach((k,v)->{Objects.requireNonNull(k);bp(v);});
        if(blocked.size()>MAX_TARGETS)throw new IllegalArgumentException("blocked target cap");
        blocked.forEach(BrainContracts::key);
        BrainContracts.validateProfile(registry.getOrThrow(s.bio().speciesId()),s.profileVersion());
        Agent a=agent(s);
        if(a.failed)throw new IllegalStateException("agent fail-stop");
        // Release invalid lease before asking the brain to make another decision.
        if(a.claim!=null&&(!work.valid(a.claim,s.tick(),s.revision())||s.emergency()||s.bio().stage()==LifeStage.DEAD
            ||s.fidelity()!=org.antwork.core.simulation.FidelityTier.INDIVIDUAL||demand(s,a.claim.target().target()).isEmpty()))release(a);
        Optional<MechanicalBrain.Intent> next=a.brain.tick(s,candidates(s,a,urgency));
        if(a.claim!=null&&a.brain.active().map(c->c.goal()!=Goal.COLONY_WORK||!Objects.equals(c.target(),a.claim.target().target())).orElse(true))release(a);
        if(next.isEmpty())return new TickOutcome(Optional.empty(),work.activeClaims(),signals.size());
        MechanicalBrain.Intent i=next.get();Result result=Result.SUCCESS;Target t=i.goal().target()==null?null:s.validTarget(i.goal().target()).orElse(null);
        ColonyWork.Claim acquired=null;
        try{
            switch(i.action()){
                case CLAIM_TASK -> {
                    acquired=demand(s,i.goal().target()).flatMap(d->work.claim(s,d)).orElse(null);
                    if(acquired==null)result=Result.FAILURE;
                }
                case INSPECT_TASK,REPORT_TASK,RELEASE_TASK -> {
                    if(a.claim==null||!work.valid(a.claim,s.tick(),s.revision())||!a.claim.target().target().equals(i.goal().target()))result=Result.FAILURE;
                }
                case MOVE_TO_FOOD,MOVE_TO_KNOWN,RETREAT_TO_SAFE,RETURN_HOME -> {
                    String target=i.goal().target();
                    if(i.action()==Action.RETURN_HOME&&i.goal().goal()!=Goal.MAINTAIN)
                        target=s.targets().stream().filter(x->x.kind()==Kind.HOME&&s.validTarget(x.id()).isPresent()).map(Target::id).sorted().findFirst().orElse(null);
                    if(target==null)result=Result.FAILURE;
                    else{
                        var request=navigation.request(s,target);
                        if(request.isEmpty())result=Result.FAILURE;
                        else if(navigation.answer(s,request.get(),blocked.contains(target)?FixtureNavigation.Result.UNREACHABLE:FixtureNavigation.Result.SUCCESS)!=FixtureNavigation.Result.SUCCESS){navigation.cancel(request.get());result=Result.FAILURE;
                            var observed=s.validTarget(target).orElse(null);if(observed!=null&&!observed.pos().equals(s.position())&&observed.pos().distance(s.position())<=4)routes.invalidate(new RouteNetwork.Edge(s.scope(),s.position(),observed.pos()));}
                    }
                }
                case OBSERVE_RESOURCE,LOCATE_FOOD,SCAN_LOCAL,SAMPLE_SIGNAL,REPORT_DISCOVERY -> {if(t==null)result=Result.FAILURE;}
                case WAIT_SAFE -> {}
            }
            Optional<MechanicalBrain.Receipt> receipt=a.brain.accept(s,i,result);
            if(receipt.isEmpty()){
                if(acquired!=null)work.release(acquired);
                release(a);a.failed=true;throw new IllegalStateException("unconfirmed fixture effect");
            }
            if(result==Result.SUCCESS){
                if(acquired!=null)a.claim=acquired;
                if(i.action()==Action.RELEASE_TASK)release(a);
                if(i.action()==Action.REPORT_DISCOVERY&&t!=null){
                    routes.observe(s,t.id());
                    a.memory.observe(t.id(),s.tick(),s.revision(),5000);
                    if(i.goal().goal()==Goal.FORAGE&&registry.getOrThrow(s.bio().speciesId()).supportedBehaviors().contains("trail_recruitment"))
                        signals.deposit(trail(t),8000,s.expressed().recruitmentThreshold(),0,s.tick());
                }
            }else release(a);
            return new TickOutcome(receipt,work.activeClaims(),signals.size());
        }catch(RuntimeException|Error e){
            if(acquired!=null)work.release(acquired);
            release(a);a.failed=true;throw e;
        }
    }
}
