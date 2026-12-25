package org.antwork.core.mic;

import java.util.*;
import static org.antwork.core.mic.BehaviorMachine.Action;

/** Compact predicate-state uniform-cost search. Bounded and resumable. */
public final class BoundedPlanner {
    public record Step(Action action,long requires,long adds,long removes,int cost) {
        public Step { Objects.requireNonNull(action);if(cost<1||cost>10000||(adds&removes)!=0)throw new IllegalArgumentException("step"); }
    }
    public enum Status { RUNNING,SUCCESS,IMPOSSIBLE,EXHAUSTED,STALE }
    private record Path(long facts,int cost,List<Action> actions) {}
    private final long goal,deadline,revision;
    private final List<Step> steps;
    // Depth is part of the search key: a cheaper longer path cannot prune a feasible shorter one.
    private record Key(long facts,int depth) {}
    private final Map<Key,Integer> best=new HashMap<>();
    private final PriorityQueue<Path> frontier=new PriorityQueue<>(Comparator.comparingInt(Path::cost)
        .thenComparingInt(p->p.actions.size()).thenComparing(p->p.actions.toString()).thenComparingLong(Path::facts));
    private int expanded;private int lastStepUnits;private Status status=Status.RUNNING;private List<Action> plan=List.of();
    public BoundedPlanner(long facts,long goal,List<Step> steps,long tick,long revision){
        if(tick<0||revision<0||steps.size()>32)throw new IllegalArgumentException("planner input");
        this.goal=goal;this.deadline=Math.addExact(tick,20);this.revision=revision;
        this.steps=steps.stream().sorted(Comparator.comparing(s->s.action.name())).toList();
        if(this.steps.stream().map(Step::action).distinct().count()!=steps.size())throw new IllegalArgumentException("duplicate action");
        frontier.add(new Path(facts,0,List.of()));best.put(new Key(facts,0),0);
    }
    public int lastStepUnits(){return lastStepUnits;}
    public Status advance(long tick,long liveRevision,int slice){
        if(slice<1||slice>16||tick<0)throw new IllegalArgumentException("slice");
        lastStepUnits=0;
        if(liveRevision!=revision){status=Status.STALE;plan=List.of();return status;}
        if(status!=Status.RUNNING)return status;
        if(tick>=deadline){return status=Status.EXHAUSTED;}
        while(slice-->0){
            Path p=frontier.poll();if(p==null)return status=Status.IMPOSSIBLE;
            lastStepUnits++;
            if(p.cost!=best.getOrDefault(new Key(p.facts,p.actions.size()),Integer.MAX_VALUE))continue;
            if((p.facts&goal)==goal){plan=p.actions;return status=Status.SUCCESS;}
            if(expanded>=128)return status=Status.EXHAUSTED;
            expanded++;
            if(p.actions.size()>=8)continue;
            for(Step s:steps){
                if((p.facts&s.requires)!=s.requires)continue;
                long next=(p.facts|s.adds)&~s.removes;
                if(next==p.facts)continue;
                int cost=p.cost+s.cost;Key key=new Key(next,p.actions.size()+1);
                if(cost>=best.getOrDefault(key,Integer.MAX_VALUE))continue;
                if(frontier.size()>=256||best.size()>=384)return status=Status.EXHAUSTED;
                List<Action> actions=new ArrayList<>(p.actions);actions.add(s.action);
                best.put(key,cost);frontier.add(new Path(next,cost,List.copyOf(actions)));
                lastStepUnits++;
            }
        }
        return status;
    }
    public List<Action> plan(){return plan;}public int expanded(){return expanded;}public int frontierSize(){return frontier.size();}
}
