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
    public void submit(Input i){
        AntId id=i.snapshot.bio().id();
        if(!pending.containsKey(id)&&pending.size()>=256)throw new IllegalStateException("backpressure");
        Input old=pending.get(id);
        if(old!=null&&i.snapshot.tick()<=old.snapshot.tick())throw new IllegalArgumentException("stale input");
        pending.put(id,i);
    }
    public TickResult tick(long tick){
        if(tick<0)throw new IllegalArgumentException("tick");
        int used=0,done=0,stale=0;List<MechanicalBrain.Intent> intents=new ArrayList<>();
        // Charge a conservative fixed slice per admitted brain; 1024 left outside optional admission.
        while(used+128<=3072&&!pending.isEmpty()){
            var next=cursor==null?pending.firstEntry():pending.higherEntry(cursor);
            if(next==null)next=pending.firstEntry();
            Input i=next.getValue();cursor=next.getKey();pending.remove(cursor);
            used+=128;
            if(i.snapshot.tick()!=tick){ // explicitly report stale input; producer must supply fresh input
                stale++;continue;
            }
            done++;i.brain.tick(i.snapshot,i.candidates).ifPresent(intents::add);
        }
        return new TickResult(used,done,pending.size(),stale,intents);
    }
}
