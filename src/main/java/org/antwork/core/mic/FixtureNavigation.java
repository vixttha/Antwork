package org.antwork.core.mic;
import java.util.*;
import org.antwork.core.identity.*;
import static org.antwork.core.mic.BrainContracts.*;

/** Headless asynchronous interface, not vanilla navigation. */
public final class FixtureNavigation {
    public enum Result { SUCCESS,UNREACHABLE,PENDING,STALE }
    public record Request(long id,AntId ant,Scope scope,String target,long revision,long issued,long deadline){}
    private final Map<AntId,Request> pending=new HashMap<>();
    private long sequence;
    public Optional<Request> request(Snapshot s,String target){
        // Adapter must enforce lifecycle/fidelity even when invoked directly.
        if(s.bio().stage()!=org.antwork.core.biology.LifeStage.ADULT
            ||s.fidelity()!=org.antwork.core.simulation.FidelityTier.INDIVIDUAL)return Optional.empty();
        var observed=s.validTarget(target);
        if(pending.size()>=128||pending.containsKey(s.bio().id())||observed.isEmpty()
            ||(s.emergency()&&observed.get().kind()!=Kind.SAFE))return Optional.empty();
        long deadline=Math.addExact(s.tick(),40);
        long id=Math.incrementExact(sequence);sequence=id;
        Request r=new Request(id,s.bio().id(),s.scope(),target,s.revision(),s.tick(),deadline);pending.put(r.ant,r);return Optional.of(r);
    }
    public Result answer(Snapshot s,Request r,Result result){
        Objects.requireNonNull(result);
        if(!r.equals(pending.get(r.ant))||!r.ant.equals(s.bio().id())||!r.scope.equals(s.scope())||r.revision!=s.revision()
            ||s.tick()<r.issued||s.tick()>=r.deadline||s.validTarget(r.target).isEmpty())return Result.STALE;
        if(result==Result.STALE)return Result.STALE;
        if(result!=Result.PENDING)pending.remove(r.ant);
        return result;
    }
    public boolean cancel(Request r){return pending.remove(r.ant,r);}
    public boolean expire(Request r,long tick){return tick>=r.deadline&&cancel(r);}
    public int count(){return pending.size();}
}
