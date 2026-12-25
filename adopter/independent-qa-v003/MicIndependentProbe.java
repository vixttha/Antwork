package org.antwork.mic;
import java.util.*;
import org.antwork.core.biology.*;
import org.antwork.core.identity.*;
import org.antwork.core.species.*;
import org.antwork.core.pheromone.PheromoneChannel;
import org.antwork.core.mic.*;
import static org.antwork.core.mic.BrainContracts.*;
import static org.antwork.mic.MicFixtureSuite.*;

/** Independent probes for the exact initial candidate; no full MIC qualification. */
public final class MicIndependentProbe {
    static int observed=0, notReproduced=0;
    static void report(String id,boolean defect,String detail){
        if(defect)observed++;else notReproduced++;
        System.out.println(id+" | "+(defect?"OBSERVED_CONTRACT_GAP":"NOT_REPRODUCED")+" | "+detail);
    }
    static void deadNavigation(){
        var t=target("task",Kind.TASK,1,1,1,100);
        var s=snapshot(1,1,1,false,LifeStage.DEAD,Caste.WORKER,List.of(t));
        var nav=new FixtureNavigation();
        boolean accepted=nav.request(s,"task").isPresent();
        report("QA-MIC-PROBE-01",accepted,"dead individual navigation request accepted="+accepted+"; pending="+nav.count());
    }
    static void futureAdmission(){
        var brain=new MechanicalBrain(new AntId(1,1),SpeciesRegistry.withDefaults(),123,false);
        var s=snapshot(10,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        var scheduler=new FixtureScheduler();
        scheduler.submit(new FixtureScheduler.Input(brain,s,List.of(candidate(s,Goal.MAINTAIN,null,5000))));
        var early=scheduler.tick(9);var due=scheduler.tick(10);
        report("QA-MIC-PROBE-02",early.deferred()==0&&due.decisions()==0,
          "future input tick=10; after tick9 deferred="+early.deferred()+"; tick10 decisions="+due.decisions());
    }
    static void invalidConsumesTick(){
        var brain=new MechanicalBrain(new AntId(1,1),SpeciesRegistry.withDefaults(),123,false);
        var s=snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        var choice=candidate(s,Goal.MAINTAIN,null,5000);
        boolean firstRejected=false,retryRejected=false;
        try{brain.tick(s,List.of(choice,choice));}catch(IllegalArgumentException ex){firstRejected=true;}
        try{brain.tick(s,List.of(choice));}catch(IllegalArgumentException ex){retryRejected=true;}
        report("QA-MIC-PROBE-03",firstRejected&&retryRejected,"duplicate rejected="+firstRejected+"; corrected same-tick input rejected="+retryRejected);
    }
    static void negativeClockSignal(){
        var s=snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        var f=new ScopedSignals();
        var cell=new ScopedSignals.Cell(s.scope(),PheromoneChannel.FORAGING_TRAIL,new Position(0,0,0));
        f.deposit(cell,8000,3000,0,10);
        boolean admitted=false;int value=0;
        try{value=f.sample(cell,-1);admitted=value>0;}catch(IllegalArgumentException expected){}
        report("QA-MIC-PROBE-04",admitted,"sample from negative tick after deposit at tick10="+value);
    }
    static void invalidAgentAdmission(){
        var runtime=new HeadlessMicRuntime(SpeciesRegistry.withDefaults(),123);
        int rejected=0;
        for(long seq=1;seq<=256;seq++){
            var s=snapshot(0,1,seq,false,LifeStage.ADULT,Caste.WORKER,List.of());
            try{runtime.tick(s,Map.of(Goal.MAINTAIN,-1));}catch(IllegalArgumentException e){rejected++;}
        }
        boolean legitimateBlocked=false;
        var valid=snapshot(0,1,257,false,LifeStage.ADULT,Caste.WORKER,List.of());
        try{runtime.tick(valid,Map.of(Goal.MAINTAIN,5000));}catch(IllegalStateException e){legitimateBlocked=e.getMessage().contains("capacity");}
        report("QA-MIC-PROBE-05",rejected==256&&legitimateBlocked,"rejected invalid inputs="+rejected+"; valid 257th blocked by admission cap="+legitimateBlocked);
    }
    static void futureReceiptPoisonsClock(){
        var brain=new MechanicalBrain(new AntId(1,1),SpeciesRegistry.withDefaults(),123,false);
        MechanicalBrain.Intent pending=null; long t=0;
        for(;t<10&&pending==null;t++){
            var s=snapshot(t,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
            pending=brain.tick(s,List.of(candidate(s,Goal.MAINTAIN,null,5000))).orElse(null);
        }
        if(pending==null)throw new AssertionError("fixture never staged intent");
        var future=snapshot(t+5,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        boolean accepted=brain.accept(future,pending,BehaviorMachine.Result.SUCCESS).isPresent();
        boolean nextRejected=false;
        var due=snapshot(t,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of());
        try{brain.tick(due,List.of(candidate(due,Goal.MAINTAIN,null,5000)));}catch(IllegalArgumentException|IllegalStateException ex){nextRejected=true;}
        report("QA-MIC-PROBE-06",accepted&&nextRejected,"future asynchronous result accepted="+accepted+"; next chronological tick rejected="+nextRejected);
    }
    public static void main(String[] args){
        deadNavigation();futureAdmission();invalidConsumesTick();negativeClockSignal();invalidAgentAdmission();futureReceiptPoisonsClock();
        System.out.println("QA_PROBES_EXECUTED=6; OBSERVED="+observed+"; NOT_REPRODUCED="+notReproduced+"; NOT_A_QUALIFICATION_PASS");
    }
}
