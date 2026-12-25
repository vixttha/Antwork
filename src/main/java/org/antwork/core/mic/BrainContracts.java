package org.antwork.core.mic;

import java.nio.charset.StandardCharsets;
import java.util.*;
import org.antwork.core.biology.*;
import org.antwork.core.identity.*;
import org.antwork.core.simulation.*;
import org.antwork.core.species.*;
import org.antwork.core.decision.*;

/** Headless fixture contracts, AM-MIC-001 P-01–04, P-09, P-17–22. */
public final class BrainContracts {
    private BrainContracts() {}
    public static final int MAX_TARGETS=16, MAX_CANDIDATES=16, BP=10000;
    public enum Goal { SURVIVE, MAINTAIN, FORAGE, COLONY_WORK, SOCIAL, EXPLORE }
    public enum Kind { SAFE, HOME, FOOD, TASK, SIGNAL, DISCOVERY }
    public enum Origin { LOCAL, SCOPED_REPORT }
    public record Scope(String world, String dimension, ColonyId colony) {
        public Scope { key(world); key(dimension); Objects.requireNonNull(colony); }
    }
    public record Position(int x, int y, int z) {
        public long distance(Position b) {
            return Math.abs((long)x-b.x)+Math.abs((long)y-b.y)+Math.abs((long)z-b.z);
        }
    }
    public record Target(String id, Kind kind, Scope scope, Position pos, Origin origin,
                         AntId source, long observedAt, long expiresAt, long revision, boolean available) {
        public Target {
            key(id); Objects.requireNonNull(kind); Objects.requireNonNull(scope); Objects.requireNonNull(pos);
            Objects.requireNonNull(origin); Objects.requireNonNull(source);
            if (source.colonyValue()!=scope.colony().value() || observedAt<0 || expiresAt<=observedAt || revision<0)
                throw new IllegalArgumentException("invalid target provenance");
        }
        boolean valid(Snapshot s) {
            return available && scope.equals(s.scope) && observedAt<=s.tick && s.tick<expiresAt && revision==s.revision
                && (origin==Origin.SCOPED_REPORT || (source.equals(s.bio.id()) && pos.distance(s.position)<=4));
        }
    }
    public record Traits(int exploration, int recruitmentThreshold, int riskTolerance) {
        public Traits { bp(exploration); bp(recruitmentThreshold); bp(riskTolerance); }
        public static Traits neutral() { return new Traits(5000,3000,5000); }
    }
    public record Snapshot(long tick, long revision, Scope scope, Position position, AntBiologicalState bio,
                           FidelityTier fidelity, String profileVersion, Traits inherited, Traits expressed,
                           boolean emergency, List<Target> targets) {
        public Snapshot {
            if(tick<0||revision<0) throw new IllegalArgumentException("negative clock");
            Objects.requireNonNull(scope); Objects.requireNonNull(position); Objects.requireNonNull(bio);
            Objects.requireNonNull(fidelity); key(profileVersion); Objects.requireNonNull(inherited); Objects.requireNonNull(expressed);
            if(!scope.colony.equals(bio.colonyId())||bio.id().colonyValue()!=scope.colony.value())
                throw new IllegalArgumentException("colony identity mismatch");
            Objects.requireNonNull(targets);
            if(targets.size()>MAX_TARGETS) throw new IllegalArgumentException("target cap");
            targets=List.copyOf(targets);
            Set<String> seen=new HashSet<>();
            for(Target t:targets) if(!seen.add(t.id)) throw new IllegalArgumentException("duplicate target");
        }
        public Optional<Target> validTarget(String id) {
            return targets.stream().filter(t->t.id.equals(id)&&t.valid(this)).findFirst();
        }
    }
    public record Choice(Goal goal, String target) {
        public Choice { Objects.requireNonNull(goal); if(target!=null)key(target); }
    }
    public record Factors(int need,int demand,int signal,int memory,int trait) {
        public Factors { bp(need);bp(demand);bp(signal);bp(memory);bp(trait); }
        public int score(){return (int)((45L*need+25L*demand+15L*signal+10L*memory+5L*trait)/100L);}
    }
    public record Candidate(Choice choice, Factors factors) {
        public Candidate { Objects.requireNonNull(choice);Objects.requireNonNull(factors); }
    }
    public static void key(String s) {
        Objects.requireNonNull(s);
        if(s.isBlank()||s.getBytes(StandardCharsets.UTF_8).length>128 || s.chars().anyMatch(Character::isISOControl))
            throw new IllegalArgumentException("invalid key");
    }
    public static int bp(int x){if(x<0||x>BP)throw new IllegalArgumentException("basis points");return x;}
    public static boolean eligible(Snapshot s, SpeciesProfile profile, Choice c) {
        if(!s.bio.speciesId().equals(profile.id())||!profile.supportedCastes().contains(s.bio.caste())
            ||s.bio.stage()!=LifeStage.ADULT||s.fidelity!=FidelityTier.INDIVIDUAL|| (s.emergency&&c.goal!=Goal.SURVIVE))return false;
        if(c.target==null) return c.goal==Goal.SURVIVE||c.goal==Goal.MAINTAIN;
        Optional<Target> t=s.validTarget(c.target);
        if(t.isEmpty())return false;
        if(c.goal==Goal.SURVIVE)return t.get().kind==Kind.SAFE;
        if(c.goal==Goal.MAINTAIN)return t.get().kind==Kind.HOME;
        if(s.bio.caste()!=Caste.WORKER||!profile.supportedBehaviors().contains("foraging"))return false;
        return switch(c.goal) {
            case FORAGE -> t.get().kind==Kind.FOOD;
            case COLONY_WORK -> t.get().kind==Kind.TASK;
            case SOCIAL -> t.get().kind==Kind.SIGNAL&&profile.supportedBehaviors().contains("trail_recruitment");
            case EXPLORE -> t.get().kind==Kind.DISCOVERY;
            default -> false;
        };
    }
    public static int trait(Snapshot s,Goal g) {
        return switch(g){case EXPLORE->s.expressed.exploration;case SURVIVE->BP-s.expressed.riskTolerance;
            case SOCIAL,FORAGE->BP-s.expressed.recruitmentThreshold;default->5000;};
    }
    public static final Set<String> KNOWN_BEHAVIORS = Set.of(
            "claustral_founding",
            "egg_laying",
            "brood_care",
            "foraging",
            "trail_recruitment",
            "stigmergic_excavation",
            "nest_defense",
            "alarm_response",
            "discovery_scouting"
    );
    public static void validateProfile(SpeciesProfile profile, String profileVersion) {
        Objects.requireNonNull(profile, "profile");
        key(profileVersion);
        Objects.requireNonNull(profile.id(), "profile.id");
        Set<Caste> castes = Objects.requireNonNull(profile.supportedCastes(), "supportedCastes");
        if (castes.isEmpty()) throw new IllegalArgumentException("empty supportedCastes");
        Set<String> behaviors = Objects.requireNonNull(profile.supportedBehaviors(), "supportedBehaviors");
        for (String token : behaviors) {
            key(token);
            if (!KNOWN_BEHAVIORS.contains(token))
                throw new IllegalArgumentException("unknown capability token: " + token);
        }
        if (profile.claustralEggCostMicro() <= 0L)
            throw new IllegalArgumentException("invalid claustralEggCostMicro");
        if (profile.diapauseEntryTempTenthsC() > profile.minDevelopmentTempTenthsC())
            throw new IllegalArgumentException("invalid temperature range");
    }
    /** Validate the immutable candidate payload before an authoritative tick is consumed. */
    public static void validateCandidates(Snapshot s,List<Candidate> input) {
        Objects.requireNonNull(input);
        if(input.size()>MAX_CANDIDATES)throw new IllegalArgumentException("candidate cap");
        Set<Choice> seen=new HashSet<>();
        for(Candidate c:input) {
            Objects.requireNonNull(c);
            if(!seen.add(c.choice))throw new IllegalArgumentException("duplicate candidate");
            if(c.factors.trait!=trait(s,c.choice.goal))throw new IllegalArgumentException("trait mismatch");
        }
    }
    /** Existing authoritative selector, canonical order, zero integrated jitter. */
    public static DecisionTrace<Choice> select(Snapshot s,SpeciesProfile profile,List<Candidate> input,long seed) {
        validateCandidates(s,input);
        List<Candidate> sorted=new ArrayList<>(input);
        sorted.sort(Comparator.comparing((Candidate x)->x.choice.goal.name())
                .thenComparing(x->x.choice.target,Comparator.nullsFirst(Comparator.naturalOrder())));
        List<DecisionCandidate<Choice,Snapshot>> ds=new ArrayList<>();
        for(Candidate c:sorted) {
            Factors f=c.factors;
            ds.add(new DecisionCandidate<>(c.choice,c.choice.goal.ordinal(),x->eligible(x,profile,c.choice),x->f.score()));
        }
        return new MechanicalDecisionEngine().select(s.tick,s,ds,DeterministicRng.forContext(seed,0x4d4943L,s.bio.id().sequence(),s.tick),0);
    }
}
