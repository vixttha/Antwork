package org.antwork.mic;
import java.util.*;
import org.antwork.core.biology.*;
import org.antwork.core.identity.*;
import org.antwork.core.species.*;
import org.antwork.core.mic.*;
import static org.antwork.core.mic.BrainContracts.*;
import static org.antwork.mic.MicFixtureSuite.*;
public final class MicAdversarialProbe {
    static void require(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
    static boolean rejected(Runnable r){try{r.run();return false;}catch(IllegalArgumentException|IllegalStateException e){return true;}}
    static void staleRuntimeLease(){
        var rt=new HeadlessMicRuntime(SpeciesRegistry.withDefaults(),42);
        var task=target("task",Kind.TASK,1,1,1,200);
        var init=snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of(task));
        var d=new ColonyWork.Demand(init.scope(),"task",new ColonyWork.TargetKey("fixture","overworld","task"),10000,1,200);
        require(rt.publishDemand(d,0),"setup demand");
        long issued=-1;
        for(long t=0;t<15;t++){
            rt.tick(snapshot(t,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of(task)),Map.of(Goal.COLONY_WORK,10000));
            if(rt.claims()==1){issued=t;break;}
        }
        require(issued>=0,"positive control: claim obtained");
        var duplicate=snapshot(issued,1,1,true,LifeStage.ADULT,Caste.WORKER,List.of(task));
        boolean denied=rejected(()->rt.tick(duplicate,Map.of(Goal.COLONY_WORK,10000)));
        System.out.println("STALE_LEASE observed rejected="+denied+" claims="+rt.claims()+" tick="+issued);
        require(denied,"duplicate authoritative tick must be rejected");
        require(rt.claims()==1,"rejected duplicate emergency mutated valid claim");
    }
    static void repeatedSchedulerBudget(){
        var work=new ColonyWork();var scope=new Scope("fixture","overworld",new ColonyId(1));
        var d=new ColonyWork.Demand(scope,"task",new ColonyWork.TargetKey("fixture","overworld","task"),10000,1,200);
        require(work.publish(d,0),"setup demand");
        var s=snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of(target("task",Kind.TASK,1,1,1,200)));
        var tok=work.claim(s,d).orElseThrow();
        var scheduler=new FixtureScheduler();
        for(int i=0;i<4096;i++)require(scheduler.submitCleanup(new FixtureScheduler.Cleanup(work,tok)),"accepted work");
        var first=scheduler.tick(1);
        require(first.charged()==1024,"first reserved slice");
        int cumulative=first.charged();int calls=1;boolean denied=false;
        for(int i=0;i<4;i++){
            for(int q=0;q<1024;q++)require(scheduler.submitCleanup(new FixtureScheduler.Cleanup(work,tok)),"refill accepted cleanup");
            try{cumulative+=scheduler.tick(1).charged();calls++;}catch(IllegalArgumentException|IllegalStateException e){denied=true;break;}
        }
        System.out.println("REPEAT_BUDGET observed same_logical_tick="+calls+" charged="+cumulative+" denied="+denied);
        require(cumulative<=FixtureScheduler.MAX_TOTAL_UNITS,"same logical tick bypasses total operation budget");
    }
    public static void main(String[] args){
        String[] ids={"QA-MR-02-STALE-RUNTIME-LEASE","QA-MR-01-REPEAT-TICK-BUDGET"};
        Runnable[] probes={MicAdversarialProbe::staleRuntimeLease,MicAdversarialProbe::repeatedSchedulerBudget};
        for(int i=0;i<probes.length;i++){try{probes[i].run();System.out.println(ids[i]+" | PASS");}catch(RuntimeException|AssertionError e){System.out.println(ids[i]+" | FAIL | "+e.getClass().getSimpleName()+": "+e.getMessage());}}
        System.out.println("ADVERSARIAL_PROBES_EXECUTED="+probes.length);
    }
}
