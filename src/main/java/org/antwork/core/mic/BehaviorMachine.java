package org.antwork.core.mic;

import java.util.*;
import static org.antwork.core.mic.BrainContracts.*;

/** Explicit finite states and immutable action templates. No arbitrary callbacks. */
public final class BehaviorMachine {
    public enum State { IDLE,SENSING,PLANNING,EXECUTING,WAITING,RECOVERING,TERMINAL }
    public enum Action { RETREAT_TO_SAFE,WAIT_SAFE,SCAN_LOCAL,MOVE_TO_KNOWN,LOCATE_FOOD,MOVE_TO_FOOD,
        OBSERVE_RESOURCE,REPORT_DISCOVERY,RETURN_HOME,SAMPLE_SIGNAL,CLAIM_TASK,INSPECT_TASK,REPORT_TASK,RELEASE_TASK }
    public enum Result { SUCCESS,FAILURE,RUNNING }
    public enum NodeType { SEQUENCE,SELECTOR,CONDITION,ACTION }
    public record Node(NodeType type,Action action,List<Node> children) {
        public Node {
            Objects.requireNonNull(type);Objects.requireNonNull(children);
            if(children.size()>64)throw new IllegalArgumentException("children");
            children=List.copyOf(children);
            boolean leaf=type==NodeType.ACTION||type==NodeType.CONDITION;
            if(leaf?(action==null||!children.isEmpty()):(action!=null||children.isEmpty()))
                throw new IllegalArgumentException("node shape");
        }
        public static Node leaf(Action a){return new Node(NodeType.ACTION,a,List.of());}
        public static Node seq(Action... a){return new Node(NodeType.SEQUENCE,null,Arrays.stream(a).map(Node::leaf).toList());}
    }
    public static Node template(Choice c) {
        return switch(c.goal()){
            case SURVIVE->Node.leaf(c.target()==null?Action.WAIT_SAFE:Action.RETREAT_TO_SAFE);
            case MAINTAIN->Node.leaf(c.target()==null?Action.WAIT_SAFE:Action.RETURN_HOME);
            case EXPLORE->Node.seq(Action.SCAN_LOCAL,Action.MOVE_TO_KNOWN);
            case FORAGE->Node.seq(Action.LOCATE_FOOD,Action.MOVE_TO_FOOD,Action.OBSERVE_RESOURCE,Action.REPORT_DISCOVERY,Action.RETURN_HOME);
            case SOCIAL->Node.seq(Action.SAMPLE_SIGNAL,Action.REPORT_DISCOVERY);
            case COLONY_WORK->Node.seq(Action.CLAIM_TASK,Action.INSPECT_TASK,Action.REPORT_TASK,Action.RELEASE_TASK);
        };
    }
    public static void validate(Node root) {
        record Item(Node node,int depth){}
        Deque<Item> q=new ArrayDeque<>();q.push(new Item(root,1));
        Set<Node> seen=Collections.newSetFromMap(new IdentityHashMap<>());
        while(!q.isEmpty()){
            Item i=q.pop();if(i.depth>8||!seen.add(i.node)||seen.size()>64)throw new IllegalArgumentException("tree bound/shared node");
            for(Node n:i.node.children)q.push(new Item(n,i.depth+1));
        }
    }
    /** Cursor yields one leaf at a time; successful earlier children are never repeated. */
    public static final class Cursor {
        private static final class Frame {final Node node;int index;Frame(Node n){node=n;}}
        private final Deque<Frame> frames=new ArrayDeque<>();
        private boolean done,cancelled; private Result result;private Action outstanding;private NodeType outstandingType;private int lastStepUnits;
        public Cursor(Node root){validate(root);frames.push(new Frame(root));}
        public int lastStepUnits(){return lastStepUnits;}
        public Optional<Action> next(int budget){
            if(budget<1||budget>32)throw new IllegalArgumentException("tree slice");
            lastStepUnits=0;
            if(done||cancelled)return Optional.empty();
            if(outstanding!=null)return Optional.of(outstanding);
            while(budget-->0&&!frames.isEmpty()){
                lastStepUnits++;
                Frame f=frames.peek();Node n=f.node;
                if(n.type==NodeType.ACTION||n.type==NodeType.CONDITION){outstanding=n.action;outstandingType=n.type;return Optional.of(outstanding);}
                frames.push(new Frame(n.children.get(f.index)));
            }
            return Optional.empty();
        }
        public boolean condition(){return outstandingType==NodeType.CONDITION;}
        public void complete(Result r){
            Objects.requireNonNull(r);if(outstanding==null||done||cancelled)throw new IllegalStateException("no leaf");
            if(r==Result.RUNNING){if(condition())throw new IllegalArgumentException("condition must be synchronous");return;}
            outstanding=null;outstandingType=null;frames.pop();
            while(!frames.isEmpty()){
                Frame parent=frames.peek();
                boolean stop=parent.node.type==NodeType.SEQUENCE?r==Result.FAILURE:r==Result.SUCCESS;
                if(!stop&&++parent.index<parent.node.children.size())return;
                frames.pop();
            }
            done=true;result=r;
        }
        public boolean cancel(){if(done||cancelled)return false;cancelled=true;frames.clear();outstanding=null;outstandingType=null;return true;}
        public Optional<Result> result(){return Optional.ofNullable(result);}
    }
    private State state=State.IDLE;private long tick=-1;private int transitions;private String lastReason="initial";
    public State state(){return state;}
    public String lastReason(){return lastReason;}
    public boolean transition(long at,State next,boolean authoritativeDeath,boolean validCachedPlan){
        Objects.requireNonNull(next);
        if(at<0||at<tick)throw new IllegalArgumentException("stale tick");
        if(at!=tick){tick=at;transitions=0;}
        if(state==State.TERMINAL){lastReason="terminal_locked";return false;}
        if(authoritativeDeath){state=State.TERMINAL;transitions++;lastReason="authoritative_death";return true;}
        if(transitions>=4){lastReason="transition_cap";return false;}
        if(next==State.TERMINAL){lastReason="illegal_edge";return false;}
        boolean valid=switch(state){
            case IDLE->next==State.SENSING;
            case SENSING->next==State.PLANNING||(next==State.EXECUTING&&validCachedPlan)||next==State.RECOVERING;
            case PLANNING->next==State.EXECUTING||next==State.RECOVERING;
            case EXECUTING->next==State.WAITING||next==State.IDLE||next==State.RECOVERING;
            case WAITING->next==State.EXECUTING||next==State.RECOVERING;
            case RECOVERING->next==State.IDLE;
            case TERMINAL->false;
        };
        if(valid){state=next;transitions++;lastReason="legal_transition";}else{lastReason="illegal_edge";}
        return valid;
    }
}
