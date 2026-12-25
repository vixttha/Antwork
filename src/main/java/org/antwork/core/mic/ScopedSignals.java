package org.antwork.core.mic;
import java.util.*;
import org.antwork.core.pheromone.PheromoneChannel;
import static org.antwork.core.mic.BrainContracts.*;

/** Sparse scoped fixture field; monotonic clocks, staged incremental decay/diffusion, explicit loss accounting. */
public final class ScopedSignals {
    public record Cell(Scope scope,PheromoneChannel channel,Position pos) implements Comparable<Cell> {
        public Cell{Objects.requireNonNull(scope);Objects.requireNonNull(channel);Objects.requireNonNull(pos);}
        @Override public int compareTo(Cell b){
            int c=scope.world().compareTo(b.scope.world());if(c!=0)return c;
            c=scope.dimension().compareTo(b.scope.dimension());if(c!=0)return c;
            c=Long.compare(scope.colony().value(),b.scope.colony().value());if(c!=0)return c;
            c=channel.compareTo(b.channel);if(c!=0)return c;
            c=Integer.compare(pos.x(),b.pos.x());if(c!=0)return c;
            c=Integer.compare(pos.y(),b.pos.y());return c!=0?c:Integer.compare(pos.z(),b.pos.z());
        }
    }
    private NavigableMap<Cell,Integer> published=new TreeMap<>(), staged;
    private Map<Scope,Integer> counts=new HashMap<>(), stagingCounts;
    private Iterator<Map.Entry<Cell,Integer>> cursor;
    private Map.Entry<Cell,Integer> current;private int neighbor,send;
    private boolean copying;
    private long epoch=-1,lastEpoch=-1,latestPublishedTick=-1,loss,pendingLoss;
    public boolean isStaged(){return staged!=null;}
    public int sample(Cell c,long tick){
        Objects.requireNonNull(c);
        if(tick<0)throw new IllegalArgumentException("negative signal read tick");
        // This field exposes current published state, not historical versions.
        if(tick<latestPublishedTick)return 0;
        return lastEpoch>=0&&tick-lastEpoch>=40?0:published.getOrDefault(c,0);
    }
    public int size(){return published.size();}
    public long loss(){return loss;}
    public int deposit(Cell c,int quality,int threshold,int crowd,long tick){
        Objects.requireNonNull(c);bp(quality);bp(threshold);if(crowd<0||tick<0)throw new IllegalArgumentException("signal");
        if(tick<latestPublishedTick||tick<lastEpoch)throw new IllegalArgumentException("retroactive signal deposit");
        if(staged!=null||quality<threshold||crowd>=8||c.channel==PheromoneChannel.CONSTRUCTION_CUE)return 0;
        int old=published.getOrDefault(c,0);int amount=(int)((1000L*(8-crowd)/8)*(BP-old)/BP);
        if(amount<=0)return 0;
        if(!published.containsKey(c)&&!admit(published,counts,c)){loss=Math.addExact(loss,amount);return 0;}
        published.put(c,old+amount);latestPublishedTick=Math.max(latestPublishedTick,tick);if(lastEpoch<0)lastEpoch=tick;return amount;
    }
    private static boolean admit(Map<Cell,Integer> m,Map<Scope,Integer> counts,Cell c){
        if(m.containsKey(c))return true;
        if(m.size()>=8192||counts.getOrDefault(c.scope,0)>=1024||(!counts.containsKey(c.scope)&&counts.size()>=64))return false;
        counts.merge(c.scope,1,Integer::sum);return true;
    }
    public boolean begin(long tick){
        if(tick<0)throw new IllegalArgumentException("negative maintenance tick");
        if(staged!=null||tick%20!=0||tick<=lastEpoch||tick<latestPublishedTick)return false;
        epoch=tick;pendingLoss=0;staged=new TreeMap<>();stagingCounts=new HashMap<>();cursor=published.entrySet().iterator();copying=true;current=null;return true;
    }
    /** Each budget unit copies one entry or handles one neighbor; caller supplies only bounded loaded fixture cells. */
    public boolean advance(long tick,int budget,Set<Cell> loaded){
        Objects.requireNonNull(loaded);
        if(tick<0||(staged!=null&&tick<epoch)||tick<latestPublishedTick)throw new IllegalArgumentException("invalid maintenance advance tick");
        if(budget<1||budget>4096||loaded.size()>8192)throw new IllegalArgumentException("maintenance limits");
        if(staged==null)return true;
        if(tick-epoch>=20){staged=null;cursor=null;current=null;return false;}
        while(budget-->0){
            if(copying){
                if(cursor.hasNext()){
                    var e=cursor.next();int v=e.getValue()-250;
                    if(v>0){if(admit(staged,stagingCounts,e.getKey()))staged.put(e.getKey(),v);else pendingLoss=Math.addExact(pendingLoss,v);}
                    continue;
                }
                copying=false;cursor=published.entrySet().iterator();
            }
            if(current==null){
                if(!cursor.hasNext()){
                    published=staged;counts=stagingCounts;staged=null;cursor=null;lastEpoch=epoch;latestPublishedTick=Math.max(latestPublishedTick,tick);loss=Math.addExact(loss,pendingLoss);return true;
                }
                current=cursor.next();neighbor=0;send=Math.max(0,current.getValue()-250)/16;
                if(send==0){current=null;continue;}
            }
            Cell source=current.getKey();Position p=source.pos;
            int dx=neighbor==0?1:neighbor==1?-1:0,dz=neighbor==2?1:neighbor==3?-1:0;
            long x=(long)p.x()+dx,z=(long)p.z()+dz;
            if(x>=Integer.MIN_VALUE&&x<=Integer.MAX_VALUE&&z>=Integer.MIN_VALUE&&z<=Integer.MAX_VALUE){
                Cell dest=new Cell(source.scope,source.channel,new Position((int)x,p.y(),(int)z));
                Integer srcVal=staged.get(source);
                if(srcVal!=null&&loaded.contains(dest)&&admit(staged,stagingCounts,dest)){
                    int before=staged.getOrDefault(dest,0),add=Math.min(send,BP-before);
                    staged.put(dest,before+add);staged.put(source,srcVal-send);
                    pendingLoss=Math.addExact(pendingLoss,send-add);
                }
            }
            if(++neighbor==4)current=null;
        }
        return false;
    }
}
