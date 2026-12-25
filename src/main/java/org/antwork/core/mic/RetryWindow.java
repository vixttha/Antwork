package org.antwork.core.mic;
import java.util.*;
import static org.antwork.core.mic.BrainContracts.*;
/** Bounded per-ant failure history. Enforces 20/40/80 backoff, saturation at 3, expired-first eviction, and fresh-observation clearing. */
public final class RetryWindow {
    public record Failure(Choice choice,BehaviorMachine.Action action,long revision,int attempts,long retryAt,long lastFailedAt){
        public Failure(Choice choice,BehaviorMachine.Action action,long revision,int attempts,long retryAt){
            this(choice,action,revision,attempts,retryAt,0L);
        }
    }
    private final LinkedHashMap<Choice,Failure> failures=new LinkedHashMap<>();
    public void revise(long revision){failures.values().removeIf(f->f.revision()!=revision);}
    public void observeFresh(Choice c,long observedAt,long revision){
        Failure f=failures.get(c);
        if(f!=null&&f.revision()==revision&&f.attempts()>=3&&observedAt>f.lastFailedAt())failures.remove(c);
    }
    public boolean permitted(Choice c,long tick,long revision){
        Failure f=failures.get(c);return f==null||f.revision()!=revision||tick>=f.retryAt();
    }
    public boolean permittedWithObservation(Choice c,long tick,long revision,long latestTargetObservedAt){
        Failure f=failures.get(c);
        if(f==null||f.revision()!=revision)return true;
        if(f.attempts()>=3)return latestTargetObservedAt>f.lastFailedAt()||tick>=f.retryAt();
        return tick>=f.retryAt();
    }
    public Failure fail(Choice c,BehaviorMachine.Action action,long tick,long revision){
        Objects.requireNonNull(c);
        if(tick<0||revision<0)throw new IllegalArgumentException("retry clock");
        Failure old=failures.get(c);
        if(old==null&&failures.size()>=16){
            Choice evict=null;
            for(var e:failures.entrySet()){
                Failure x=e.getValue();
                if(x.revision()!=revision||tick>=x.retryAt()){evict=e.getKey();break;}
            }
            if(evict==null)evict=failures.keySet().iterator().next();
            failures.remove(evict);
        }
        int n=old==null||old.revision()!=revision?1:Math.min(3,old.attempts()+1);
        Failure f=new Failure(c,action,revision,n,Math.addExact(tick,20L<<(n-1)),tick);
        failures.put(c,f);return f;
    }
    public void succeeded(Choice c){failures.remove(c);}
    public Optional<Failure> failure(Choice c){return Optional.ofNullable(failures.get(c));}
    public int size(){return failures.size();}
}
