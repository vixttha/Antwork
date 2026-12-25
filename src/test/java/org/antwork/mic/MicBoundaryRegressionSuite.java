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

/** Exact regressions for independently reproduced QA-MIC-PROBE-01 through -06. */
public final class MicBoundaryRegressionSuite {
    private MicBoundaryRegressionSuite() {}
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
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
        boolean rejected=false;
        try{brain.tick(s,List.of(choice,choice));}catch(IllegalArgumentException ex){rejected=true;}
        require(rejected&&brain.state()==State.IDLE&&brain.active().isEmpty(),"duplicate candidates rejected without state changes");
        brain.tick(s,List.of(choice));
        require(brain.active().isPresent(),"corrected same-tick input must be usable");
    }
    static void rejectNegativeSignalClock() {
        var s=snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        var f=new ScopedSignals();
        var cell=new ScopedSignals.Cell(s.scope(),PheromoneChannel.FORAGING_TRAIL,new Position(0,0,0));
        require(f.deposit(cell,8000,3000,0,10)==1000,"positive deposit");
        boolean rejected=false;
        try{f.sample(cell,-1);}catch(IllegalArgumentException ex){rejected=true;}
        require(rejected,"negative tick must reject");
        require(f.sample(cell,9)==0,"read before a published deposit must not expose future signal");
        require(f.sample(cell,10)==1000,"current signal remains readable");
        require(f.deposit(cell,8000,3000,0,11)>0,"later deposit allowed");
        require(f.sample(cell,10)==0,"read before the latest published mutation cannot expose newer signal");
    }
    static void invalidAgentAdmission() {
        var runtime=new HeadlessMicRuntime(SpeciesRegistry.withDefaults(),123);
        int rejected=0;
        for(long seq=1;seq<=256;seq++){
            var s=snapshot(0,1,seq,false,LifeStage.ADULT,Caste.WORKER,List.of());
            try{runtime.tick(s,Map.of(Goal.MAINTAIN,-1));}catch(IllegalArgumentException e){rejected++;}
        }
        require(rejected==256,"invalid urgency rejected");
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
    public static void run() {
        Runnable[] cases={MicBoundaryRegressionSuite::deadNavigation,MicBoundaryRegressionSuite::futureAdmission,
            MicBoundaryRegressionSuite::invalidDoesNotConsumeTick,MicBoundaryRegressionSuite::rejectNegativeSignalClock,
            MicBoundaryRegressionSuite::invalidAgentAdmission,MicBoundaryRegressionSuite::rejectFutureReceipt};
        int failures=0;
        for(int i=0;i<cases.length;i++){
            try{cases[i].run();System.out.printf("QA-MIC-PROBE-%02d | PASS%n",i+1);}
            catch(RuntimeException|AssertionError e){failures++;System.out.printf("QA-MIC-PROBE-%02d | FAIL | %s%n",i+1,e.getMessage());}
        }
        if(failures!=0)throw new AssertionError("MIC boundary regressions failed="+failures);
        System.out.println("[ANTWORK_MIC_SIX_BOUNDARIES_PASSED] total=6");
    }
    public static void main(String[] args){run();}
}
