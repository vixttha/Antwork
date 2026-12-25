package org.antwork.core.mic;
import java.util.*;
import org.antwork.core.identity.*;
import static org.antwork.core.mic.BrainContracts.*;

/** Typed fixture demand and generation-safe exclusive physical-target reservations with issuedAt lower-bound validation. */
public final class ColonyWork {
    public record TargetKey(String world,String dimension,String target) {
        public TargetKey{key(world);key(dimension);key(target);}
    }
    public record Demand(Scope scope,String id,TargetKey target,int priority,long revision,long expiry) {
        public Demand{Objects.requireNonNull(scope);key(id);Objects.requireNonNull(target);bp(priority);
            if(revision<0||expiry<0||!scope.world().equals(target.world)||!scope.dimension().equals(target.dimension))throw new IllegalArgumentException("demand");}
    }
    public record Claim(TargetKey target,AntId holder,long generation,long issuedAt,long expiresAt,long revision) {
        public Claim(TargetKey target,AntId holder,long generation,long expiresAt,long revision){
            this(target,holder,generation,0L,expiresAt,revision);
        }
    }
    private final Map<TargetKey,Claim> claims=new HashMap<>();
    private final Map<AntId,TargetKey> byHolder=new HashMap<>();
    private final Map<Scope,Map<String,Demand>> demand=new HashMap<>();
    private long generation=0;private int demandCount;
    public boolean publish(Demand d,long tick){
        if(tick<0||tick>=d.expiry)return false;
        Map<String,Demand> m=demand.get(d.scope);
        if(m==null){if(demand.size()>=64||demandCount>=1024)return false;m=new HashMap<>();demand.put(d.scope,m);}
        Demand old=m.get(d.id);
        if(old!=null&&old.revision>d.revision)return false;
        if(old==null){if(m.size()>=128||demandCount>=1024)return false;demandCount++;}
        m.put(d.id,d);return true;
    }
    public Optional<Demand> read(Scope s,String id,long tick,long revision){
        Demand d=demand.getOrDefault(s,Map.of()).get(id);
        return d!=null&&tick>=0&&tick<d.expiry&&d.revision==revision?Optional.of(d):Optional.empty();
    }
    public boolean expireDemand(Scope s,String id,long tick){
        Map<String,Demand> m=demand.get(s);if(m==null)return false;
        Demand d=m.get(id);if(d==null||tick<d.expiry)return false;
        m.remove(id);demandCount--;if(m.isEmpty())demand.remove(s);return true;
    }
    private boolean eligibleClaim(Snapshot s,Demand d){
        return !(!s.scope().equals(d.scope)||read(d.scope,d.id,s.tick(),s.revision()).filter(d::equals).isEmpty()
           ||s.bio().stage()!=org.antwork.core.biology.LifeStage.ADULT||s.bio().caste()!=org.antwork.core.species.Caste.WORKER
           ||s.fidelity()!=org.antwork.core.simulation.FidelityTier.INDIVIDUAL||s.emergency()||s.validTarget(d.target.target).filter(t->t.kind()==Kind.TASK).isEmpty());
    }
    public Optional<Claim> claim(Snapshot s,Demand d){
        if(!eligibleClaim(s,d))return Optional.empty();
        TargetKey existing=byHolder.get(s.bio().id());if(existing!=null)expire(existing,s.tick());
        expire(d.target,s.tick());
        if(byHolder.containsKey(s.bio().id())||claims.containsKey(d.target)||claims.size()>=1024)return Optional.empty();
        long end=Math.min(d.expiry,Math.addExact(s.tick(),40));long g=Math.incrementExact(generation);
        Claim c=new Claim(d.target,s.bio().id(),g,s.tick(),end,s.revision());generation=g;
        claims.put(c.target,c);byHolder.put(c.holder,c.target);return Optional.of(c);
    }
    public Optional<Claim> renew(Snapshot s,Demand d,Claim token){
        if(!eligibleClaim(s,d)||!token.holder.equals(s.bio().id())||!token.target.equals(d.target)||!valid(token,s.tick(),s.revision()))return Optional.empty();
        if(s.tick()<token.issuedAt())return Optional.empty();
        long end=Math.min(d.expiry,Math.addExact(s.tick(),40));
        long g=Math.incrementExact(generation);generation=g;
        Claim next=new Claim(token.target,token.holder,g,s.tick(),end,token.revision);
        claims.put(next.target,next);return Optional.of(next);
    }
    public boolean releaseHolder(AntId holder){
        TargetKey target=byHolder.get(holder);return target!=null&&release(claims.get(target));
    }
    public boolean release(Claim token){
        if(token==null)return false;
        Claim c=claims.get(token.target);if(!token.equals(c))return false;
        claims.remove(c.target);byHolder.remove(c.holder,c.target);return true;
    }
    public boolean expire(TargetKey target,long tick){
        Claim c=claims.get(target);return c!=null&&tick>=c.expiresAt&&release(c);
    }
    public boolean valid(Claim c,long tick,long revision){
        return c!=null&&c.equals(claims.get(c.target))&&tick>=0&&tick>=c.issuedAt&&tick<c.expiresAt&&revision==c.revision;
    }
    public int activeClaims(){return claims.size();}
}
