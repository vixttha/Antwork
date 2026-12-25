package org.antwork.core.mic;
import java.util.*;
import static org.antwork.core.mic.BrainContracts.*;
/** Sparse, scoped observations with monotonic clock/revision protection, never a source of movement authority. */
public final class RouteNetwork {
    public static final int PER_SCOPE=256, GLOBAL=2048, SCOPES=64;
    public record Edge(Scope scope,Position from,Position to) {
        public Edge {
            Objects.requireNonNull(scope);Objects.requireNonNull(from);Objects.requireNonNull(to);
            if(from.equals(to)||from.distance(to)>4)throw new IllegalArgumentException("route extent");
            if(compare(from,to)>0){Position t=from;from=to;to=t;}
        }
        private static int compare(Position a,Position b){
            int n=Integer.compare(a.x(),b.x());if(n==0)n=Integer.compare(a.y(),b.y());return n==0?Integer.compare(a.z(),b.z()):n;
        }
    }
    public record Observation(Edge edge,long observed,long expiry,long revision){}
    private final Map<Edge,Observation> edges=new LinkedHashMap<>();
    private final Map<Scope,Integer> counts=new HashMap<>();
    public boolean observe(Snapshot s,String target){
        Target t=s.validTarget(target).orElse(null);
        if(t==null||t.origin()!=Origin.LOCAL||s.position().equals(t.pos()))return false;
        Edge e=new Edge(s.scope(),s.position(),t.pos());
        Observation old=edges.get(e);
        if(old!=null&&(s.revision()<old.revision()||(s.revision()==old.revision()&&s.tick()<old.observed())))
            throw new IllegalArgumentException("stale route observation");
        if(old==null){
            if(edges.size()>=GLOBAL||counts.getOrDefault(e.scope,0)>=PER_SCOPE||!counts.containsKey(e.scope)&&counts.size()>=SCOPES)return false;
            counts.merge(e.scope,1,Integer::sum);
        }
        edges.put(e,new Observation(e,s.tick(),Math.min(t.expiresAt(),Math.addExact(s.tick(),200)),s.revision()));return true;
    }
    public Optional<Observation> read(Edge e,long tick,long revision){
        var o=edges.get(e);
        return o!=null&&tick>=o.observed&&tick<o.expiry&&revision==o.revision?Optional.of(o):Optional.empty();
    }
    public boolean invalidate(Edge e){
        if(edges.remove(e)==null)return false;
        counts.compute(e.scope,(s,n)->n==1?null:n-1);return true;
    }
    public boolean expire(Edge e,long tick){var o=edges.get(e);return o!=null&&tick>=o.expiry&&invalidate(e);}
    public int size(){return edges.size();}
}
