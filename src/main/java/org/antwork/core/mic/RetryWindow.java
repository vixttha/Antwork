package org.antwork.core.mic;
import java.util.*;
import static org.antwork.core.mic.BrainContracts.*;
/** Bounded per-ant failure history. No failed intent can update another revision. */
public final class RetryWindow {
    public record Failure(Choice choice,BehaviorMachine.Action action,long revision,int attempts,long retryAt){}
    private final LinkedHashMap<Choice,Failure> failures=new LinkedHashMap<>();
    public void revise(long revision){failures.values().removeIf(f->f.revision()!=revision);}
    public boolean permitted(Choice c,long tick,long revision){
        Failure f=failures.get(c);return f==null||f.revision()!=revision||tick>=f.retryAt();
    }
    public Failure fail(Choice c,BehaviorMachine.Action action,long tick,long revision){
        Failure old=failures.get(c);
        if(old==null&&failures.size()>=16)failures.remove(failures.keySet().iterator().next());
        int n=old==null||old.revision()!=revision||old.attempts()==3&&tick>=old.retryAt()?1:Math.min(3,old.attempts()+1);
        Failure f=new Failure(c,action,revision,n,Math.addExact(tick,20L<<(n-1)));
        failures.put(c,f);return f;
    }
    public void succeeded(Choice c){failures.remove(c);}
    public Optional<Failure> failure(Choice c){return Optional.ofNullable(failures.get(c));}
    public int size(){return failures.size();}
}
