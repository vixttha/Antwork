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
public final class MicMergeReviewProbe {
 static Snapshot snap(long tick,long ant,List<Target> targets){return snapshot(tick,1,ant,false,LifeStage.ADULT,Caste.WORKER,targets);}
 static MechanicalBrain brain(long ant){return new MechanicalBrain(new AntId(1,ant),SpeciesRegistry.withDefaults(),42,false);}
 static void require(boolean v,String label){if(!v)throw new AssertionError(label);}
 static boolean rejected(Runnable r){try{r.run();return false;}catch(IllegalArgumentException|IllegalStateException e){return true;}}
 static ScopedSignals.Cell cell(){return new ScopedSignals.Cell(snap(0,1,List.of()).scope(),PheromoneChannel.FORAGING_TRAIL,new Position(0,0,0));}
 static void accounting(){
  var scheduler=new FixtureScheduler();var s=snap(10,1,List.of());
  scheduler.submit(new FixtureScheduler.Input(brain(1),s,List.of(candidate(s,Goal.MAINTAIN,null,5000))));
  var future=scheduler.tick(9);var due=scheduler.tick(10);
  System.out.printf("MR-01 OBSERVED future_charge=%d future_decisions=%d due_charge=%d due_decisions=%d%n",future.charged(),future.decisions(),due.charged(),due.decisions());
  require(future.deferred()==1&&due.decisions()==1,"admission positive control");
  // This is a characterization, not a universal operation-count oracle.
 }
 static void badAdmission(){
  var scheduler=new FixtureScheduler();var s=snap(0,1,List.of());var b=brain(2);
  if(rejected(()->scheduler.submit(new FixtureScheduler.Input(b,s,List.of(candidate(s,Goal.MAINTAIN,null,5000))))))return;
  boolean escaped=rejected(()->scheduler.tick(0));
  if(!escaped)return; // New API may handle rejection via a typed receipt.
  var after=scheduler.tick(0);
  require(after.deferred()>0||after.stale()>0,"accepted malformed input removed before exception with no pending or stale accounting");
 }
 static void retroDeposit(){
  var f=new ScopedSignals();var c=cell();require(f.deposit(c,8000,3000,0,40)==1000,"setup");
  boolean denied=rejected(()->f.deposit(c,8000,3000,0,39));
  require(denied||f.sample(c,40)==1000,"retroactive deposit mutates current intensity");
 }
 static void retroMaintenance(){
  var f=new ScopedSignals();var c=cell();f.deposit(c,8000,3000,0,0);f.deposit(c,8000,3000,0,40);
  boolean denied=false;try{denied=!f.begin(20);}catch(IllegalArgumentException|IllegalStateException e){denied=true;}
  require(denied,"maintenance epoch 20 admitted after publication at 40");
 }
 static void negativeAdvance(){
  var f=new ScopedSignals();var c=cell();f.deposit(c,8000,3000,0,0);require(f.begin(20),"setup epoch");
  require(rejected(()->f.advance(-1,100,Set.of()))||f.sample(c,20)==1000,"negative advance committed decay");
 }
 static void futureClaim(){
  var task=target("task",Kind.TASK,1,1,1,200);var s=snap(100,1,List.of(task));
  var w=new ColonyWork();var d=new ColonyWork.Demand(s.scope(),"task",new ColonyWork.TargetKey("fixture","overworld","task"),7000,1,200);
  require(w.publish(d,100),"publish");var c=w.claim(s,d).orElseThrow();
  require(!w.valid(c,99,1),"claim obtained at 100 validates against prior tick 99");
  require(w.valid(c,100,1)&&!w.valid(c,140,1),"lease boundary control");
 }
 static void retroRoute(){
  var task=target("task",Kind.TASK,1,1,1,200);var newer=snap(100,1,List.of(task));var old=snap(99,1,List.of(task));
  var network=new RouteNetwork();var e=new RouteNetwork.Edge(newer.scope(),newer.position(),task.pos());
  require(network.observe(newer,"task"),"setup route");
  if(rejected(()->network.observe(old,"task")))return;
  require(network.read(e,100,1).orElseThrow().observed()==100,"stale route replaced newer observation");
 }
 static void retryControl(){
  var r=new RetryWindow();var c=new Choice(Goal.FORAGE,"food");
  var a=r.fail(c,Action.MOVE_TO_FOOD,100,1);require(a.attempts()==1&&a.retryAt()==120,"first retry");
  require(!r.permitted(c,119,1)&&r.permitted(c,120,1),"first boundary");
  var b=r.fail(c,Action.MOVE_TO_FOOD,120,1);require(b.attempts()==2&&b.retryAt()==160,"second retry");
  var d=r.fail(c,Action.MOVE_TO_FOOD,160,1);require(d.attempts()==3&&d.retryAt()==240,"third retry");
  require(!r.permitted(c,239,1)&&r.permitted(c,240,1),"third expiry boundary");
  r.revise(2);require(r.permitted(c,161,2),"new revision control");
 }
 public static void main(String[] args){
  String[] ids={"MR-01-ACCOUNTING","MR-02-ADMISSION-RECOVERY","MR-03-RETRO-DEPOSIT","MR-03-RETRO-EPOCH","MR-03-NEGATIVE-ADVANCE","MR-04-FUTURE-CLAIM","MR-04-RETRO-ROUTE","MR-05-RETRY-BOUNDARY-CONTROL"};
  Runnable[] probes={MicMergeReviewProbe::accounting,MicMergeReviewProbe::badAdmission,MicMergeReviewProbe::retroDeposit,MicMergeReviewProbe::retroMaintenance,MicMergeReviewProbe::negativeAdvance,MicMergeReviewProbe::futureClaim,MicMergeReviewProbe::retroRoute,MicMergeReviewProbe::retryControl};
  for(int i=0;i<probes.length;i++){try{probes[i].run();System.out.println(ids[i]+" | "+(i==0?"OBSERVED":"PASS"));}catch(RuntimeException|AssertionError e){System.out.println(ids[i]+" | FAIL | "+e.getClass().getSimpleName()+": "+e.getMessage());}}
  System.out.println("MR_PROBES_EXECUTED="+probes.length);
 }
}
