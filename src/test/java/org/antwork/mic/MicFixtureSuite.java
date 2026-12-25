package org.antwork.mic;

import java.util.*;
import org.antwork.core.biology.*;
import org.antwork.core.identity.*;
import org.antwork.core.species.*;
import org.antwork.core.simulation.*;
import org.antwork.core.pheromone.PheromoneChannel;
import org.antwork.core.mic.*;
import static org.antwork.core.mic.BrainContracts.*;
import static org.antwork.core.mic.BehaviorMachine.*;

/** Independent partial fixture witnesses. No assertion of full 90-gate acceptance. */
public final class MicFixtureSuite {
    private static int checks;
    static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);checks++;}
    static void reject(Runnable r,String label){try{r.run();}catch(IllegalArgumentException e){checks++;return;}throw new AssertionError(label);}
    public static Snapshot snapshot(long tick,long rev,long ant,boolean emergency,LifeStage stage,Caste caste,List<Target> targets){
        ColonyId colony=new ColonyId(1);
        AntBiologicalState b=new AntBiologicalState(new AntId(1,ant),colony,LasiusNigerProfile.ID,caste,stage,0,false,1000,tick,
            ColonyMaturityStage.FOUNDING_EARLY,stage==LifeStage.DEAD?DeathCause.ENVIRONMENTAL_HAZARD:null);
        return new Snapshot(tick,rev,new Scope("fixture","overworld",colony),new Position(0,0,0),b,FidelityTier.INDIVIDUAL,
            "fixture-1",Traits.neutral(),Traits.neutral(),emergency,targets);
    }
    static Target target(String id,Kind kind,long ant,long rev,int x,long expiry){
        return new Target(id,kind,new Scope("fixture","overworld",new ColonyId(1)),new Position(x,0,0),Origin.LOCAL,new AntId(1,ant),0,expiry,rev,true);
    }
    static Candidate candidate(Snapshot s,Goal g,String target,int need){return new Candidate(new Choice(g,target),new Factors(need,0,0,0,trait(s,g)));}
    public static void contracts(){
        var food=target("food",Kind.FOOD,1,1,4,100);var outside=target("remote",Kind.FOOD,1,1,5,100);
        Snapshot s=snapshot(1,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of(food,outside));
        var profile=LasiusNigerProfile.INSTANCE;
        check(eligible(s,profile,new Choice(Goal.FORAGE,"food")),"local");
        check(!eligible(s,profile,new Choice(Goal.FORAGE,"remote")),"outside perception");
        check(!eligible(snapshot(1,1,1,false,LifeStage.ADULT,Caste.QUEEN,List.of(food)),profile,new Choice(Goal.FORAGE,"food")),"queen");
        check(!eligible(snapshot(1,1,1,true,LifeStage.ADULT,Caste.WORKER,List.of(food)),profile,new Choice(Goal.FORAGE,"food")),"emergency");
        check(!eligible(snapshot(1,1,1,false,LifeStage.DEAD,Caste.WORKER,List.of(food)),profile,new Choice(Goal.SURVIVE,null)),"dead");
        check(new Factors(10000,10000,10000,10000,10000).score()==10000,"max score");
        check(new Factors(0,0,0,0,0).score()==0,"zero score");
        check(new Factors(10000,0,0,0,0).score()==4500,"need weight");
        reject(()->new Factors(-1,0,0,0,0),"negative factors");
        reject(()->snapshot(1,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of(food,food)),"duplicate target");
        Candidate a=candidate(s,Goal.FORAGE,"food",10000),b=candidate(s,Goal.MAINTAIN,null,0);
        check(select(s,profile,List.of(a,b),4).selectedAction().orElseThrow().equals(a.choice()),"selector");
        check(select(s,profile,List.of(b,a),4).equals(select(s,profile,List.of(a,b),4)),"stable order");
        reject(()->select(s,profile,List.of(a,a),4),"duplicate candidate");
        check(s.validTarget("food").isPresent()&&snapshot(100,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of(food)).validTarget("food").isEmpty(),"expiry");
    }
    public static void behavior(){
        BehaviorMachine m=new BehaviorMachine();
        check(!m.transition(0,State.EXECUTING,false,false),"illegal");
        check(m.transition(0,State.SENSING,false,false),"sense");
        check(m.transition(0,State.PLANNING,false,false),"plan");
        check(m.transition(0,State.EXECUTING,false,false),"execute");
        check(m.transition(0,State.WAITING,false,false),"wait");
        check(!m.transition(0,State.EXECUTING,false,false),"cap");
        check(m.transition(1,State.TERMINAL,true,false),"death");
        check(!m.transition(2,State.IDLE,false,false),"terminal");
        Cursor c=new Cursor(Node.seq(Action.LOCATE_FOOD,Action.OBSERVE_RESOURCE,Action.REPORT_DISCOVERY));
        check(c.next(32).orElseThrow()==Action.LOCATE_FOOD,"first");c.complete(Result.SUCCESS);
        check(c.next(32).orElseThrow()==Action.OBSERVE_RESOURCE,"second");c.complete(Result.RUNNING);
        check(c.next(32).orElseThrow()==Action.OBSERVE_RESOURCE,"resume");c.complete(Result.FAILURE);
        check(c.result().orElseThrow()==Result.FAILURE&&c.next(32).isEmpty(),"short-circuit");
        Cursor d=new Cursor(Node.seq(Action.CLAIM_TASK,Action.RELEASE_TASK));
        check(d.cancel()&&!d.cancel()&&d.next(32).isEmpty(),"cancel");
        Node shared=Node.leaf(Action.WAIT_SAFE);reject(()->validate(new Node(NodeType.SEQUENCE,null,List.of(shared,shared))),"shared");
        BoundedPlanner p=new BoundedPlanner(0,3,List.of(new BoundedPlanner.Step(Action.SCAN_LOCAL,0,1,0,1),
                new BoundedPlanner.Step(Action.MOVE_TO_KNOWN,1,2,0,2)),0,1);
        check(p.advance(0,1,16)==BoundedPlanner.Status.SUCCESS,"plan success");
        check(p.plan().equals(List.of(Action.SCAN_LOCAL,Action.MOVE_TO_KNOWN)),"legal plan");
        check(p.advance(1,2,1)==BoundedPlanner.Status.STALE&&p.plan().isEmpty(),"stale plan");
        BoundedPlanner q=new BoundedPlanner(0,1,List.of(),0,1);
        check(q.advance(0,1,1)==BoundedPlanner.Status.RUNNING || q.advance(1,1,1)==BoundedPlanner.Status.IMPOSSIBLE,"unreachable");
        check(q.advance(1,1,1)==BoundedPlanner.Status.IMPOSSIBLE,"no plan");
    }
    public static void coordination(){
        Snapshot s=snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of(target("task",Kind.TASK,1,1,1,100)));
        MechanicalMemory mem=new MechanicalMemory(MechanicalMemory.Type.DISCOVERY,s.scope());
        for(int i=0;i<17;i++)mem.observe("key"+i,i,1,9800);
        check(mem.snapshot().size()==16&&mem.read("key0",17,1).isEmpty(),"bounded memory");
        check(mem.feedback("key16",17,1,true,true)&&mem.read("key16",17,1).orElseThrow().confidence()==10000,"bounded feedback");
        check(!mem.feedback("key16",18,1,false,false),"uncommitted feedback");
        check(mem.read("key16",216,1).isEmpty(),"ttl");
        MechanicalMemory restored=new MechanicalMemory(MechanicalMemory.Type.DISCOVERY,s.scope());restored.restore(mem.snapshot());
        check(restored.snapshot().equals(mem.snapshot()),"snapshot roundtrip");
        var work=new ColonyWork();var physical=new ColonyWork.TargetKey("fixture","overworld","task");
        var d=new ColonyWork.Demand(s.scope(),"demand",physical,7000,1,100);
        check(work.publish(d,0),"demand");var token=work.claim(s,d).orElseThrow();check(work.activeClaims()==1,"claim");
        var other=snapshot(0,1,2,false,LifeStage.ADULT,Caste.WORKER,List.of(target("task",Kind.TASK,2,1,1,100)));
        check(work.claim(other,d).isEmpty(),"exclusive");
        check(work.valid(token,39,1)&&!work.valid(token,40,1),"lease expiry");
        var next=work.claim(snapshot(40,1,2,false,LifeStage.ADULT,Caste.WORKER,List.of(target("task",Kind.TASK,2,1,1,100))),d).orElseThrow();
        check(!work.release(token)&&work.release(next)&&!work.release(next),"generation cleanup");
        var f=new ScopedSignals();var c=new ScopedSignals.Cell(s.scope(),PheromoneChannel.FORAGING_TRAIL,new Position(0,0,0));
        check(f.deposit(c,8000,3000,0,0)==1000,"deposit");check(f.deposit(c,1000,3000,0,0)==0,"threshold");
        Set<ScopedSignals.Cell> loaded=new HashSet<>();for(Position p:List.of(new Position(1,0,0),new Position(-1,0,0),new Position(0,0,1),new Position(0,0,-1)))loaded.add(new ScopedSignals.Cell(s.scope(),PheromoneChannel.FORAGING_TRAIL,p));
        check(f.begin(20),"epoch");while(!f.advance(20,1,loaded)){}
        check(f.sample(c,20)==566&&loaded.stream().allMatch(x->f.sample(x,20)==46),"diffusion exact");
        check(f.sample(new ScopedSignals.Cell(new Scope("fixture","other",s.scope().colony()),c.channel(),c.pos()),20)==0,"scope isolation");
        var nav=new FixtureNavigation();var req=nav.request(s,"task").orElseThrow();
        check(nav.request(s,"task").isEmpty(),"one request");
        check(nav.answer(s,req,FixtureNavigation.Result.SUCCESS)==FixtureNavigation.Result.SUCCESS,"nav");
        check(nav.answer(s,req,FixtureNavigation.Result.SUCCESS)==FixtureNavigation.Result.STALE,"duplicate nav");
    }
    public static void integrated(){
        var runtime=new HeadlessMicRuntime(SpeciesRegistry.withDefaults(),42);
        var food=target("food",Kind.FOOD,1,1,1,100);var home=target("home",Kind.HOME,1,1,0,100);
        int reports=0;Snapshot s=null;
        for(int tick=0;tick<20;tick++){
            s=snapshot(tick,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of(food,home));
            var result=runtime.tick(s,Map.of(Goal.FORAGE,10000));
            if(result.receipt().filter(x->x.intent().action()==Action.REPORT_DISCOVERY&&x.result()==Result.SUCCESS).isPresent())reports++;
        }
        check(reports>0&&runtime.sample(new ScopedSignals.Cell(s.scope(),PheromoneChannel.FORAGING_TRAIL,food.pos()),19)>0,"verified report trail");
        Snapshot dead=snapshot(20,1,1,false,LifeStage.DEAD,Caste.WORKER,List.of(food,home));
        check(runtime.tick(dead,Map.of(Goal.FORAGE,10000)).receipt().isEmpty(),"integrated terminal");
        var task=target("task",Kind.TASK,2,1,1,100);
        var start=snapshot(0,1,2,false,LifeStage.ADULT,Caste.WORKER,List.of(task));
        var demand=new ColonyWork.Demand(start.scope(),"task",new ColonyWork.TargetKey("fixture","overworld","task"),10000,1,100);
        check(runtime.publishDemand(demand,0),"integrated demand");
        boolean accepted=false;
        for(int tick=0;tick<20;tick++){
            var view=snapshot(tick,1,2,false,LifeStage.ADULT,Caste.WORKER,List.of(task));
            var r=runtime.tick(view,Map.of(Goal.COLONY_WORK,10000));
            if(r.receipt().filter(x->x.intent().action()==Action.CLAIM_TASK&&x.result()==Result.SUCCESS).isPresent()){accepted=true;break;}
        }
        check(accepted&&runtime.claims()==1,"integrated claim");runtime.unload(new AntId(1,2));check(runtime.claims()==0,"integrated unload release");
    }
    public static long cycle(int ticks,boolean inspect){
        var brain=new MechanicalBrain(new AntId(1,1),SpeciesRegistry.withDefaults(),1234,inspect);
        long hash=0;int intents=0;
        for(long t=0;t<ticks;t++){
            Snapshot s=snapshot(t,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
            var i=brain.tick(s,List.of(candidate(s,Goal.MAINTAIN,null,5000)));
            if(i.isPresent()){var intent=i.get();var result=brain.accept(s,intent,Result.SUCCESS);
                if(result.isEmpty()||brain.accept(s,intent,Result.SUCCESS).isPresent())throw new AssertionError("receipt");
                hash=hash*31+intent.sequence();intents++;
            }
        }
        check(intents>0,"fixture progresses");check(brain.trace().size()<=64,"trace cap");return hash;
    }
    public static void scheduler(){
        var registry=SpeciesRegistry.withDefaults();var scheduler=new FixtureScheduler();var brains=new ArrayList<MechanicalBrain>();
        for(int i=1;i<=256;i++)brains.add(new MechanicalBrain(new AntId(1,i),registry,1,false));
        Set<AntId> seen=new HashSet<>();
        for(int tick=0;tick<32;tick++){
            for(int i=1;i<=256;i++){
                var v=snapshot(tick,1,i,false,LifeStage.ADULT,Caste.WORKER,List.of());
                scheduler.submit(new FixtureScheduler.Input(brains.get(i-1),v,List.of(candidate(v,Goal.MAINTAIN,null,5000))));
            }
            var r=scheduler.tick(tick);check(r.charged()<=3072&&r.decisions()<=24&&r.stale()==0,"scheduler admission");
            for(var i:r.intents())seen.add(i.ant());
        }
        check(!seen.isEmpty(),"scheduled progress");
    }
    public static void endurance(){
        // Fixed 16-agent, one-scope no-effect fixture. All time is logical tick time.
        for(int ticks:new int[]{1200,12000,72000,576000,1728000}){
            var registry=SpeciesRegistry.withDefaults();var a=new ArrayList<MechanicalBrain>();for(int i=1;i<=16;i++)a.add(new MechanicalBrain(new AntId(1,i),registry,123,false));
            long accepted=0,digest=0;
            for(int tick=0;tick<ticks;tick++)for(int j=0;j<16;j++){
                var v=snapshot(tick,1,j+1,false,LifeStage.ADULT,Caste.WORKER,List.of());
                var b=a.get(j);var intent=b.tick(v,List.of(candidate(v,Goal.MAINTAIN,null,5000)));
                if(intent.isPresent()){
                    var i=intent.get();if(b.accept(v,i,Result.SUCCESS).isEmpty()||b.accept(v,i,Result.SUCCESS).isPresent())throw new AssertionError("endurance receipt");
                    accepted++;digest=31*digest+i.sequence()+j;
                }
            }
            check(accepted>0,"endurance progress");System.out.println("[ANTWORK_MIC_ENDURANCE] ticks="+ticks+" ants=16 accepted="+accepted+" digest="+Long.toUnsignedString(digest));
        }
    }
    public static void main(String[] args){
        if(args.length==1&&args[0].equals("endurance")){endurance();return;}
        contracts();behavior();coordination();integrated();scheduler();check(cycle(1200,true)==cycle(1200,false),"diagnostic isolation");
        check(cycle(12000,false)==cycle(12000,false),"replay");
        check(cycle(72000,false)==cycle(72000,false),"long replay");
        MicBoundaryRegressionSuite.run();
        System.out.println("[ANTWORK_MIC_FIXTURE_CHECKS_PASSED] total="+checks);
    }
}
