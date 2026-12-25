package org.antwork.core.mic;
import java.util.*;
import org.antwork.core.identity.AntId;
import static org.antwork.core.mic.BrainContracts.*;

/** Conservative fixture admission; not a claim that every nested field/planner operation is metered. */
public final class FixtureScheduler {
    public record Input(MechanicalBrain brain,Snapshot snapshot,List<Candidate> candidates) {
        public Input{Objects.requireNonNull(brain);Objects.requireNonNull(snapshot);Objects.requireNonNull(candidates);
            if(candidates.size()>16)throw new IllegalArgumentException("candidates");candidates=List.copyOf(candidates);}
    }
    public record TickResult(int charged,int decisions,int deferred,int stale,List<MechanicalBrain.Intent> intents) {
        public TickResult{intents=List.copyOf(intents);}
    }
    private static final Comparator<AntId> ORDER=Comparator.comparingLong(AntId::colonyValue).thenComparingLong(AntId::sequence);
    private final TreeMap<AntId,Input> pending=new TreeMap<>(ORDER);
    private AntId cursor;
    public record Cleanup(ColonyWork work,ColonyWork.Claim token){
        public Cleanup{Objects.requireNonNull(work);Objects.requireNonNull(token);}
    }
    public record Accounting(int dispatches,int staleDiscards,int cleanupAttempts,int cleanupCommits,int reservedOptionalUnits,int criticalDeferred){}
    private final ArrayDeque<Cleanup> critical=new ArrayDeque<>();
    private Accounting accounting=new Accounting(0,0,0,0,0,0);
    public boolean submitCleanup(Cleanup cleanup){
        Objects.requireNonNull(cleanup);if(critical.size()>=4096)return false;
        critical.addLast(cleanup);return true;
    }
    public Accounting accounting(){return accounting;}
    public void submit(Input i){
        AntId id=i.snapshot.bio().id();
        if(!pending.containsKey(id)&&pending.size()>=256)throw new IllegalStateException("backpressure");
        Input old=pending.get(id);
        if(old!=null&&i.snapshot.tick()<=old.snapshot.tick())throw new IllegalArgumentException("stale input");
        pending.put(id,i);
    }
    public TickResult tick(long tick){
        if(tick<0)throw new IllegalArgumentException("tick");
        int used=0,done=0,stale=0,cleaned=0,committed=0;
        while(cleaned<1024&&!critical.isEmpty()){
            Cleanup task=critical.removeFirst();cleaned++;if(task.work.release(task.token))committed++;
        }List<MechanicalBrain.Intent> intents=new ArrayList<>();
        // Charge a conservative fixed slice per admitted brain; 1024 left outside optional admission.
        // Visit each pending input at most once; retain future inputs for their scheduled tick.
        int remaining=pending.size();
        while(critical.isEmpty()&&used+128<=3072&&!pending.isEmpty()&&remaining-->0){
            var next=cursor==null?pending.firstEntry():pending.higherEntry(cursor);
            if(next==null)next=pending.firstEntry();
            Input i=next.getValue();cursor=next.getKey();
            used+=128;
            if(i.snapshot.tick()>tick)continue;
            pending.remove(cursor);
            if(i.snapshot.tick()<tick){ // explicitly report stale input; producer must supply fresh input
                stale++;continue;
            }
            done++;i.brain.tick(i.snapshot,i.candidates).ifPresent(intents::add);
        }
        accounting=new Accounting(done,stale,cleaned,committed,used,critical.size());
        return new TickResult(used+cleaned,done,pending.size(),stale,intents);
    }
}
