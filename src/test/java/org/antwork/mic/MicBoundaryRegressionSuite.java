package org.antwork.mic;

import java.util.*;
import org.antwork.core.biology.*;
import org.antwork.core.identity.*;
import org.antwork.core.species.*;
import org.antwork.core.pheromone.PheromoneChannel;
import org.antwork.core.mic.*;
import static org.antwork.core.mic.BrainContracts.*;
import static org.antwork.core.mic.BehaviorMachine.*;
import static org.antwork.mic.MicFixtureSuite.*;

/** Exact regressions for QA-MIC-PROBE-01..06 and independent merge-review probes MR-01..MR-05 (14 total). */
public final class MicBoundaryRegressionSuite {
    private MicBoundaryRegressionSuite() {}
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static boolean rejected(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException | IllegalStateException e) { return true; }
    }
    private static ScopedSignals.Cell cell() {
        return new ScopedSignals.Cell(snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of()).scope(),
                PheromoneChannel.FORAGING_TRAIL, new Position(0,0,0));
    }
    static void deadNavigation() {
        var t=target("task",Kind.TASK,1,1,1,100);
        var dead=snapshot(1,1,1,false,LifeStage.DEAD,Caste.WORKER,List.of(t));
        var nav=new FixtureNavigation();
        require(nav.request(dead,"task").isEmpty()&&nav.count()==0,"dead navigation must not acquire a request");
        var adult=snapshot(1,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of(t));
        require(nav.request(adult,"task").isPresent(),"valid adult navigation still allowed");
    }
    static void futureAdmission() {
        var brain=new MechanicalBrain(new AntId(1,1),SpeciesRegistry.withDefaults(),123,false);
        var s=snapshot(10,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        var scheduler=new FixtureScheduler();
        scheduler.submit(new FixtureScheduler.Input(brain,s,List.of(candidate(s,Goal.MAINTAIN,null,5000))));
        var early=scheduler.tick(9);
        require(early.deferred()==1&&early.decisions()==0&&early.stale()==0,"future snapshot must remain pending without execution");
        var due=scheduler.tick(10);
        require(due.decisions()==1&&due.deferred()==0&&due.stale()==0,"future snapshot must execute at its intended tick");
    }
    static void invalidDoesNotConsumeTick() {
        var brain=new MechanicalBrain(new AntId(1,1),SpeciesRegistry.withDefaults(),123,false);
        var s=snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        var choice=candidate(s,Goal.MAINTAIN,null,5000);
        boolean rej=false;
        try{brain.tick(s,List.of(choice,choice));}catch(IllegalArgumentException ex){rej=true;}
        require(rej&&brain.state()==State.IDLE&&brain.active().isEmpty(),"duplicate candidates rejected without state changes");
        brain.tick(s,List.of(choice));
        require(brain.active().isPresent(),"corrected same-tick input must be usable");
    }
    static void rejectNegativeSignalClock() {
        var s=snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        var f=new ScopedSignals();
        var c=new ScopedSignals.Cell(s.scope(),PheromoneChannel.FORAGING_TRAIL,new Position(0,0,0));
        require(f.deposit(c,8000,3000,0,10)==1000,"positive deposit");
        boolean rej=false;
        try{f.sample(c,-1);}catch(IllegalArgumentException ex){rej=true;}
        require(rej,"negative tick must reject");
        require(f.sample(c,9)==0,"read before a published deposit must not expose future signal");
        require(f.sample(c,10)==1000,"current signal remains readable");
        require(f.deposit(c,8000,3000,0,11)>0,"later deposit allowed");
        require(f.sample(c,10)==0,"read before the latest published mutation cannot expose newer signal");
    }
    static void invalidAgentAdmission() {
        var runtime=new HeadlessMicRuntime(SpeciesRegistry.withDefaults(),123);
        int rej=0;
        for(long seq=1;seq<=256;seq++){
            var s=snapshot(0,1,seq,false,LifeStage.ADULT,Caste.WORKER,List.of());
            try{runtime.tick(s,Map.of(Goal.MAINTAIN,-1));}catch(IllegalArgumentException e){rej++;}
        }
        require(rej==256,"invalid urgency rejected");
        var valid=snapshot(0,1,257,false,LifeStage.ADULT,Caste.WORKER,List.of());
        runtime.tick(valid,Map.of(Goal.MAINTAIN,5000));
    }
    static void rejectFutureReceipt() {
        var brain=new MechanicalBrain(new AntId(1,1),SpeciesRegistry.withDefaults(),123,false);
        MechanicalBrain.Intent pending=null; long t=0;
        for(;t<10&&pending==null;t++){
            var s=snapshot(t,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
            pending=brain.tick(s,List.of(candidate(s,Goal.MAINTAIN,null,5000))).orElse(null);
        }
        require(pending!=null,"fixture staged intent");
        var future=snapshot(t+5,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        require(brain.accept(future,pending,Result.SUCCESS).isEmpty(),"future receipt must not be committed");
        var due=snapshot(t,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        brain.tick(due,List.of(candidate(due,Goal.MAINTAIN,null,5000)));
        require(brain.accept(due,pending,Result.SUCCESS).isPresent(),"delayed receipt allowed after actual current tick");
        require(brain.accept(due,pending,Result.SUCCESS).isEmpty(),"duplicate current receipt denied");
    }
    static void mr01MeteredAccounting() {
        var scheduler=new FixtureScheduler();
        var s=snapshot(10,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        var b=new MechanicalBrain(new AntId(1,1),SpeciesRegistry.withDefaults(),42,false);
        scheduler.submit(new FixtureScheduler.Input(b,s,List.of(candidate(s,Goal.MAINTAIN,null,5000))));
        var future=scheduler.tick(9);
        var due=scheduler.tick(10);
        require(future.charged()==1&&future.decisions()==0&&future.deferred()==1,"future queue inspect charges exactly 1 unit");
        require(due.decisions()==1&&due.charged()>future.charged()&&due.charged()<=128,"due metered charge exceeds queue inspection and respects cap");
    }
    static void mr02BadAdmission() {
        var scheduler=new FixtureScheduler();
        var s=snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        var b=new MechanicalBrain(new AntId(1,2),SpeciesRegistry.withDefaults(),42,false);
        require(rejected(()->scheduler.submit(new FixtureScheduler.Input(b,s,List.of(candidate(s,Goal.MAINTAIN,null,5000))))),
                "mismatched brain/snapshot identity must be rejected before admission");
        var goodBrain=new MechanicalBrain(new AntId(1,1),SpeciesRegistry.withDefaults(),42,false);
        var dup=candidate(s,Goal.MAINTAIN,null,5000);
        require(rejected(()->scheduler.submit(new FixtureScheduler.Input(goodBrain,s,List.of(dup,dup)))),
                "duplicate candidate payload must be rejected before admission");
    }
    static void mr03RetroDeposit() {
        var f=new ScopedSignals();var c=cell();
        require(f.deposit(c,8000,3000,0,40)==1000,"setup deposit at 40");
        require(rejected(()->f.deposit(c,8000,3000,0,39)),"retroactive deposit at 39 must throw");
        require(f.sample(c,40)==1000,"retroactive deposit must not mutate state");
    }
    static void mr03RetroEpoch() {
        var f=new ScopedSignals();var c=cell();
        f.deposit(c,8000,3000,0,0);
        f.deposit(c,8000,3000,0,40);
        require(!f.begin(20),"maintenance epoch 20 denied after publication at 40");
    }
    static void mr03NegativeAdvance() {
        var f=new ScopedSignals();var c=cell();
        f.deposit(c,8000,3000,0,0);
        require(f.begin(20),"setup epoch 20");
        require(rejected(()->f.advance(-1,100,Set.of())),"negative advance tick must throw");
        require(rejected(()->f.advance(19,100,Set.of())),"advance before epoch 20 must throw");
        require(f.sample(c,20)==1000,"invalid advance must not commit decay");
    }
    static void mr04FutureClaim() {
        var task=target("task",Kind.TASK,1,1,1,200);
        var s=snapshot(100,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of(task));
        var w=new ColonyWork();
        var d=new ColonyWork.Demand(s.scope(),"task",new ColonyWork.TargetKey("fixture","overworld","task"),7000,1,200);
        require(w.publish(d,100),"publish");
        var c=w.claim(s,d).orElseThrow();
        require(!w.valid(c,99,1),"claim obtained at 100 must not validate at 99");
        require(w.valid(c,100,1)&&!w.valid(c,140,1),"lease boundary control");
    }
    static void mr04RetroRoute() {
        var task=target("task",Kind.TASK,1,1,1,200);
        var newer=snapWithObserved(100,1,1,task);
        var old=snapWithObserved(99,1,1,task);
        var network=new RouteNetwork();
        var e=new RouteNetwork.Edge(newer.scope(),newer.position(),task.pos());
        require(network.observe(newer,"task"),"setup route at 100");
        require(rejected(()->network.observe(old,"task")),"stale route at 99 must throw");
        require(network.read(e,100,1).orElseThrow().observed()==100,"newer route retained");
    }
    static void mr05RetryBoundaryControl() {
        var r=new RetryWindow();var c=new Choice(Goal.FORAGE,"food");
        var a=r.fail(c,Action.MOVE_TO_FOOD,100,1);require(a.attempts()==1&&a.retryAt()==120,"first retry");
        require(!r.permitted(c,119,1)&&r.permitted(c,120,1),"first boundary");
        var b=r.fail(c,Action.MOVE_TO_FOOD,120,1);require(b.attempts()==2&&b.retryAt()==160,"second retry");
        var d=r.fail(c,Action.MOVE_TO_FOOD,160,1);require(d.attempts()==3&&d.retryAt()==240,"third retry");
        require(!r.permitted(c,239,1)&&r.permitted(c,240,1),"third expiry boundary");
        require(!r.permittedWithObservation(c,170,1,160),"same observation still blocked");
        require(r.permittedWithObservation(c,170,1,161),"fresh observation unblocks 3-strike choice");
        r.revise(2);require(r.permitted(c,161,2),"new revision control");
    }
    private static Snapshot snapWithObserved(long tick,long rev,long ant,Target t) {
        return snapshot(tick,rev,ant,false,LifeStage.ADULT,Caste.WORKER,List.of(t));
    }
    public static void run() {
        String[] names={
            "QA-MIC-PROBE-01","QA-MIC-PROBE-02","QA-MIC-PROBE-03","QA-MIC-PROBE-04","QA-MIC-PROBE-05","QA-MIC-PROBE-06",
            "QA-MIC-MR-01-ACCOUNTING","QA-MIC-MR-02-ADMISSION-RECOVERY","QA-MIC-MR-03-RETRO-DEPOSIT",
            "QA-MIC-MR-03-RETRO-EPOCH","QA-MIC-MR-03-NEGATIVE-ADVANCE","QA-MIC-MR-04-FUTURE-CLAIM",
            "QA-MIC-MR-04-RETRO-ROUTE","QA-MIC-MR-05-RETRY-BOUNDARY-CONTROL"
        };
        Runnable[] cases={
            MicBoundaryRegressionSuite::deadNavigation,
            MicBoundaryRegressionSuite::futureAdmission,
            MicBoundaryRegressionSuite::invalidDoesNotConsumeTick,
            MicBoundaryRegressionSuite::rejectNegativeSignalClock,
            MicBoundaryRegressionSuite::invalidAgentAdmission,
            MicBoundaryRegressionSuite::rejectFutureReceipt,
            MicBoundaryRegressionSuite::mr01MeteredAccounting,
            MicBoundaryRegressionSuite::mr02BadAdmission,
            MicBoundaryRegressionSuite::mr03RetroDeposit,
            MicBoundaryRegressionSuite::mr03RetroEpoch,
            MicBoundaryRegressionSuite::mr03NegativeAdvance,
            MicBoundaryRegressionSuite::mr04FutureClaim,
            MicBoundaryRegressionSuite::mr04RetroRoute,
            MicBoundaryRegressionSuite::mr05RetryBoundaryControl
        };
        int failures=0;
        for(int i=0;i<cases.length;i++){
            try{cases[i].run();System.out.println(names[i]+" | PASS");}
            catch(RuntimeException|AssertionError e){failures++;System.out.println(names[i]+" | FAIL | "+e.getMessage());}
        }
        if(failures!=0)throw new AssertionError("MIC boundary regressions failed="+failures);
        System.out.println("[ANTWORK_MIC_SIX_BOUNDARIES_PASSED] total="+cases.length);
    }
    public static void main(String[] args){run();}
}
