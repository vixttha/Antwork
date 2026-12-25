package org.antwork.core.mic;
import java.util.*;
import org.antwork.core.biology.LifeStage;
import org.antwork.core.identity.AntId;
import static org.antwork.core.mic.BrainContracts.*;

/** Bounded fixture scheduler with pre-admission validation, reserved critical budget, and exact primitive metering. */
public final class FixtureScheduler {
    public static final int MAX_TOTAL_UNITS=4096, RESERVED_CRITICAL_UNITS=1024, MAX_OPTIONAL_UNITS=3072;
    public static final int MAX_AGENT_UNITS=128, MAX_DECISIONS_PER_TICK=64, MAX_PENDING_AGENTS=256, MAX_CRITICAL_QUEUE=4096;
    public record Input(MechanicalBrain brain,Snapshot snapshot,List<Candidate> candidates) {
        public Input{
            Objects.requireNonNull(brain);Objects.requireNonNull(snapshot);Objects.requireNonNull(candidates);
            if(!brain.id().equals(snapshot.bio().id()))throw new IllegalArgumentException("brain/snapshot identity mismatch");
            if(candidates.size()>16)throw new IllegalArgumentException("candidates");
            candidates=List.copyOf(candidates);
            BrainContracts.validateProfile(brain.registry().getOrThrow(snapshot.bio().speciesId()),snapshot.profileVersion());
            if(snapshot.bio().stage()!=LifeStage.DEAD)BrainContracts.validateCandidates(snapshot,candidates);
        }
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
        Objects.requireNonNull(cleanup);if(critical.size()>=MAX_CRITICAL_QUEUE)return false;
        critical.addLast(cleanup);return true;
    }
    public Accounting accounting(){return accounting;}
    public void submit(Input i){
        Objects.requireNonNull(i);
        if(!i.brain.canAcceptOnCurrentThread())throw new IllegalStateException("brain authority unavailable");
        AntId id=i.snapshot.bio().id();
        if(!pending.containsKey(id)&&pending.size()>=MAX_PENDING_AGENTS)throw new IllegalStateException("backpressure");
        Input old=pending.get(id);
        if(old!=null&&i.snapshot.tick()<=old.snapshot.tick())throw new IllegalArgumentException("stale input");
        pending.put(id,i);
    }
    public TickResult tick(long tick){
        if(tick<0)throw new IllegalArgumentException("tick");
        int used=0,done=0,stale=0,cleaned=0,committed=0;
        while(cleaned<RESERVED_CRITICAL_UNITS&&!critical.isEmpty()){
            Cleanup task=critical.removeFirst();cleaned++;if(task.work.release(task.token))committed++;
        }
        int optionalCap=Math.min(MAX_OPTIONAL_UNITS,MAX_TOTAL_UNITS-cleaned);
        List<MechanicalBrain.Intent> intents=new ArrayList<>();
        int remaining=pending.size();
        while(critical.isEmpty()&&done<MAX_DECISIONS_PER_TICK&&!pending.isEmpty()&&remaining-->0){
            var next=cursor==null?pending.firstEntry():pending.higherEntry(cursor);
            if(next==null)next=pending.firstEntry();
            Input i=next.getValue();cursor=next.getKey();
            if(i.snapshot.tick()>tick){
                if(used+1>optionalCap)break;
                used+=1;continue;
            }
            if(i.snapshot.tick()<tick){
                if(used+1>optionalCap)break;
                pending.remove(cursor);used+=1;stale++;continue;
            }
            if(used+MAX_AGENT_UNITS>optionalCap)break;
            Optional<MechanicalBrain.Intent> out;
            try{
                out=i.brain.tick(i.snapshot,i.candidates);
            }catch(RuntimeException e){
                pending.remove(cursor);stale++;used+=1;
                accounting=new Accounting(done,stale,cleaned,committed,used,critical.size());
                throw e;
            }
            pending.remove(cursor);
            int cost=Math.max(1,Math.min(MAX_AGENT_UNITS,i.brain.lastConsumedUnits()));
            used+=cost;done++;out.ifPresent(intents::add);
        }
        accounting=new Accounting(done,stale,cleaned,committed,used,critical.size());
        return new TickResult(used+cleaned,done,pending.size(),stale,intents);
    }
}
