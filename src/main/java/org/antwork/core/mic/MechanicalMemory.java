package org.antwork.core.mic;

import java.util.*;
import static org.antwork.core.mic.BrainContracts.*;

/** Bounded fixture memory; no durable world persistence. */
public final class MechanicalMemory {
    public enum Type { DISCOVERY,OUTCOME,COLONY }
    public record Observation(String key, Scope scope, long observedAt,long expiresAt,long revision,int confidence) {
        public Observation { BrainContracts.key(key);Objects.requireNonNull(scope);bp(confidence);
            if(observedAt<0||expiresAt<=observedAt||revision<0)throw new IllegalArgumentException("observation clock"); }
    }
    private final Type type;private final Scope scope;private final NavigableMap<String,Observation> entries=new TreeMap<>();
    public MechanicalMemory(Type type,Scope scope){this.type=Objects.requireNonNull(type);this.scope=Objects.requireNonNull(scope);}
    public int capacity(){return switch(type){case DISCOVERY->16;case OUTCOME->8;case COLONY->128;};}
    private long ttl(){return switch(type){case DISCOVERY->200;case OUTCOME->80;case COLONY->400;};}
    public Optional<Observation> read(String key,long tick,long revision){
        Observation o=entries.get(key);return o!=null&&o.observedAt<=tick&&tick<o.expiresAt&&o.revision==revision?Optional.of(o):Optional.empty();
    }
    public void observe(String key,long tick,long revision,int confidence){
        Observation o=new Observation(key,scope,tick,Math.addExact(tick,ttl()),revision,confidence);
        Observation old=entries.get(key);if(old!=null&&(tick<old.observedAt||revision<old.revision))throw new IllegalArgumentException("stale memory");
        if(old==null&&entries.size()==capacity()){
            Observation evict=entries.values().stream().min(Comparator.comparing((Observation x)->x.expiresAt>tick)
                .thenComparingLong(Observation::observedAt).thenComparingInt(Observation::confidence).thenComparing(Observation::key)).orElseThrow();
            entries.remove(evict.key);
        }
        entries.put(key,o);
    }
    public boolean feedback(String key,long tick,long revision,boolean committed,boolean success){
        if(!committed)return false;
        Optional<Observation> old=read(key,tick,revision);if(old.isEmpty())return false;
        int next=Math.max(0,Math.min(BP,old.get().confidence+(success?500:-1000)));
        // Feedback alone does not extend expiry; the observation defines freshness.
        Observation o=old.get();entries.put(key,new Observation(key,scope,o.observedAt,o.expiresAt,revision,next));return true;
    }
    public List<Observation> snapshot(){return List.copyOf(entries.values());}
    public void restore(List<Observation> values){
        if(values.size()>capacity())throw new IllegalArgumentException("memory cap");
        TreeMap<String,Observation> next=new TreeMap<>();
        for(Observation o:values)if(!scope.equals(o.scope)||o.expiresAt-o.observedAt!=ttl()||next.putIfAbsent(o.key,o)!=null)
            throw new IllegalArgumentException("memory snapshot");
        entries.clear();entries.putAll(next);
    }
}
