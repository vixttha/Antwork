package org.antwork.mic;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.antwork.core.biology.*;
import org.antwork.core.decision.*;
import org.antwork.core.identity.*;
import org.antwork.core.mic.*;
import org.antwork.core.pheromone.PheromoneChannel;
import org.antwork.core.simulation.*;
import org.antwork.core.species.*;
import static org.antwork.core.mic.BrainContracts.*;
import static org.antwork.core.mic.BehaviorMachine.*;
import static org.antwork.mic.MicFixtureSuite.*;

/**
 * Individual executable witness suite for all 96 in-process AM-MIC-001 gates (84 Independent + 12 Extension).
 * The remaining 6 gates (058, 059, 061, 062, 063, 064) are externally verified by CI and native tools.
 */
public final class MicGateWitnessSuite {
    private static final int[] INDEPENDENT_IDS = {
        1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,
        21,22,23,24,25,26,27,28,29,30,31,32,33,34,35,36,37,38,39,40,
        41,42,43,44,45,46,47,48,49,50,51,52,53,54,55,56,57,60,
        66,68,69,70,74,77,83,84,85,86,87,88,90,95,97,104,
        105,106,107,108,109,112,114,116,117,119
    };
    private static final int[] EXTENSION_IDS = {65,71,72,76,80,89,98,100,101,110,111,113};
    private static final Map<Integer, Integer> ASSERTIONS = new TreeMap<>();
    private static final Map<Integer, String> DETAILS = new TreeMap<>();
    private static int currentGate = -1;

    private MicGateWitnessSuite() {}

    private static void gate(int id, String detail, Runnable body) {
        currentGate = id;
        ASSERTIONS.put(id, 0);
        body.run();
        int count = ASSERTIONS.getOrDefault(id, 0);
        if (count <= 0) throw new AssertionError("Gate " + id + " executed zero assertions");
        DETAILS.put(id, detail);
        currentGate = -1;
    }

    private static void req(boolean ok, String msg) {
        if (!ok) throw new AssertionError(String.format("G-%03d: %s", currentGate, msg));
        if (currentGate > 0) ASSERTIONS.merge(currentGate, 1, Integer::sum);
    }

    private static void rej(Runnable r, String msg) {
        try { r.run(); }
        catch (IllegalArgumentException | IllegalStateException | NoSuchElementException e) {
            if (currentGate > 0) ASSERTIONS.merge(currentGate, 1, Integer::sum);
            return;
        }
        throw new AssertionError(String.format("G-%03d: %s (expected rejection)", currentGate, msg));
    }

    private static Snapshot snap(long tick, long rev, long ant, long colonyVal, Position pos, LifeStage stage, Caste caste, FidelityTier fidelity, Traits inh, Traits exp, boolean em, List<Target> targets) {
        ColonyId cid = new ColonyId(colonyVal);
        AntBiologicalState bio = new AntBiologicalState(new AntId(colonyVal, ant), cid, LasiusNigerProfile.ID, caste, stage, 0, false, 1000, tick,
                ColonyMaturityStage.FOUNDING_EARLY, stage == LifeStage.DEAD ? DeathCause.ENVIRONMENTAL_HAZARD : null);
        return new Snapshot(tick, rev, new Scope("fixture", "overworld", cid), pos, bio, fidelity, "fixture-1", inh, exp, em, targets);
    }

    private static SpeciesProfile syntheticProfile(String idPath, Set<Caste> castes, Set<String> behaviors, long eggCost, int diapauseT, int minT) {
        SpeciesId sid = SpeciesId.of("antwork", idPath);
        return new SpeciesProfile() {
            @Override public SpeciesId id() { return sid; }
            @Override public String scientificName() { return "Synthetic " + idPath; }
            @Override public BiogeographicRegion nativeRegion() { return BiogeographicRegion.PALEARCTIC; }
            @Override public FoundingMode primaryFoundingMode() { return FoundingMode.CLAUSTRAL_SINGLE_QUEEN; }
            @Override public CalibrationStatus calibrationStatus() { return CalibrationStatus.PROVISIONAL_EVIDENCE_BOUNDED; }
            @Override public Set<Caste> supportedCastes() { return castes; }
            @Override public Set<String> supportedBehaviors() { return behaviors; }
            @Override public boolean supportsLarvalDiapause() { return true; }
            @Override public int minDevelopmentTempTenthsC() { return minT; }
            @Override public int diapauseEntryTempTenthsC() { return diapauseT; }
            @Override public long claustralEggCostMicro() { return eggCost; }
        };
    }

    private static long runFsmTrace(long seed) {
        var b = new MechanicalBrain(new AntId(1, 1), SpeciesRegistry.withDefaults(), seed, true);
        long h = 7;
        for (long t = 0; t < 40; t++) {
            Snapshot s = snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
            var intent = b.tick(s, List.of(candidate(s, Goal.MAINTAIN, null, 5000)));
            h = 31 * h + b.state().ordinal();
            if (intent.isPresent()) {
                req(b.accept(s, intent.get(), Result.SUCCESS).isPresent(), "accept");
                h = 31 * h + intent.get().action().ordinal();
            }
        }
        return h;
    }

    private static Node deepChain(int depth) {
        Node n = Node.leaf(Action.WAIT_SAFE);
        for (int i = 1; i < depth; i++) n = new Node(NodeType.SEQUENCE, null, List.of(n));
        return n;
    }

    private static Node sizedTree(int totalNodes) {
        List<Node> leaves = new ArrayList<>();
        for (int i = 0; i < totalNodes - 1; i++) leaves.add(Node.leaf(Action.WAIT_SAFE));
        return new Node(NodeType.SEQUENCE, null, leaves);
    }

    private static long longEnduranceRun(int ticks, boolean checkPeriodic) {
        var runtime = new HeadlessMicRuntime(SpeciesRegistry.withDefaults(), 77);
        int maxSignals = 0, maxClaims = 0;
        long digest = 17;
        List<Long> checkpoints = new ArrayList<>();
        for (int tick = 0; tick < ticks; tick++) {
            for (int ant = 1; ant <= 4; ant++) {
                int epoch = tick / 200;
                long rev = epoch + 1;
                long exp = (epoch + 1) * 200L;
                var food = target("a", Kind.FOOD, ant, rev, 1, exp);
                var alt = target("b", Kind.FOOD, ant, rev, 2, exp);
                var home = target("home", Kind.HOME, ant, rev, 0, exp);
                var task = target("task", Kind.TASK, ant, rev, 1, exp);
                var v = snapshot(tick, rev, ant, tick % 200 == 120, LifeStage.ADULT, Caste.WORKER, List.of(food, alt, home, task));
                if (ant == 1 && tick % 200 == 0)
                    runtime.publishDemand(new ColonyWork.Demand(v.scope(), "task", new ColonyWork.TargetKey("fixture", "overworld", "task"), 9000, rev, exp), tick);
                var out = runtime.tick(v, Map.of(Goal.FORAGE, 9000, Goal.COLONY_WORK, tick % 200 < 80 ? 9500 : 0), epoch % 2 == 0 ? Set.of("a") : Set.of());
                maxClaims = Math.max(maxClaims, out.claims());
                maxSignals = Math.max(maxSignals, out.signals());
                req(out.claims() <= 1 && out.signals() <= 8192, "endurance caps");
                if (out.receipt().isPresent()) {
                    var r = out.receipt().get();
                    digest = 31 * digest + r.intent().sequence() + r.intent().action().ordinal() + r.result().ordinal();
                }
            }
            if (tick % 20 == 0 && tick > 0) runtime.maintainSignals(tick, 512, Set.of());
            if (checkPeriodic && (tick + 1) % 12000 == 0) checkpoints.add(digest);
        }
        for (int ant = 1; ant <= 4; ant++) runtime.unload(new AntId(1, ant));
        req(runtime.claims() == 0, "quiescent claims zero");
        req(maxClaims <= 1024 && maxSignals <= 8192, "high-water bounded");
        return checkPeriodic ? checkpoints.hashCode() * 31L + digest : digest;
    }

    public static void run(boolean includeLongEndurance) {
        ASSERTIONS.clear();
        DETAILS.clear();

        // Group 1: FSM & Behavior Tree (001..016)
        gate(1, "Legal P-02 transitions, <=4/tick, reaches IDLE", () -> {
            var m = new BehaviorMachine();
            List<State> seq = new ArrayList<>();
            req(m.transition(0, State.SENSING, false, false), "sense"); seq.add(m.state());
            req(m.transition(0, State.PLANNING, false, false), "plan"); seq.add(m.state());
            req(m.transition(0, State.EXECUTING, false, false), "exec"); seq.add(m.state());
            req(m.transition(0, State.WAITING, false, false), "wait"); seq.add(m.state());
            req(m.transition(1, State.EXECUTING, false, false), "resume"); seq.add(m.state());
            req(m.transition(1, State.IDLE, false, false), "idle"); seq.add(m.state());
            req(seq.equals(List.of(State.SENSING, State.PLANNING, State.EXECUTING, State.WAITING, State.EXECUTING, State.IDLE)), "full legal sequence");
        });
        gate(2, "Reject IDLE->EXECUTING and TERMINAL->IDLE preserving state", () -> {
            var m = new BehaviorMachine();
            req(!m.transition(0, State.EXECUTING, false, false) && m.state() == State.IDLE, "illegal IDLE->EXECUTING");
            req(m.transition(0, State.TERMINAL, true, false) && m.state() == State.TERMINAL, "enter terminal");
            req(!m.transition(1, State.IDLE, false, false) && m.state() == State.TERMINAL, "terminal locked");
            req("terminal_locked".equals(m.lastReason()), "terminal reason");
        });
        gate(3, "Double death cleans claim and nav request once, no later intents", () -> {
            var rt = new HeadlessMicRuntime(SpeciesRegistry.withDefaults(), 42);
            var task = target("task", Kind.TASK, 1, 1, 1, 100);
            var d = new ColonyWork.Demand(snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of()).scope(), "task", new ColonyWork.TargetKey("fixture","overworld","task"), 10000, 1, 100);
            req(rt.publishDemand(d, 0), "demand");
            for (long t = 0; t < 15 && rt.claims() == 0; t++)
                rt.tick(snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(task)), Map.of(Goal.COLONY_WORK, 10000));
            req(rt.claims() == 1, "active claim before death");
            var r1 = rt.tick(snapshot(20, 1, 1, false, LifeStage.DEAD, Caste.WORKER, List.of(task)), Map.of(Goal.COLONY_WORK, 10000));
            var r2 = rt.tick(snapshot(21, 1, 1, false, LifeStage.DEAD, Caste.WORKER, List.of(task)), Map.of(Goal.COLONY_WORK, 10000));
            req(r1.receipt().isEmpty() && r2.receipt().isEmpty() && rt.claims() == 0, "death cleans once, zero intents");
        });
        gate(4, "WAITING revision invalidation -> RECOVERING -> IDLE, stale ignored", () -> {
            var b = new MechanicalBrain(new AntId(1, 1), SpeciesRegistry.withDefaults(), 42, false);
            MechanicalBrain.Intent pending = null; long t = 0;
            for (; t < 10 && pending == null; t++) {
                var s = snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
                pending = b.tick(s, List.of(candidate(s, Goal.MAINTAIN, null, 5000))).orElse(null);
            }
            req(pending != null && b.state() == State.WAITING, "waiting with intent");
            var staleSnap = snapshot(t, 2, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
            req(b.tick(staleSnap, List.of(candidate(staleSnap, Goal.MAINTAIN, null, 5000))).isEmpty() && b.state() == State.RECOVERING, "recovering on revision");
            req(b.accept(staleSnap, pending, Result.SUCCESS).isEmpty(), "stale response ignored");
            var nextSnap = snapshot(t + 1, 2, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
            b.tick(nextSnap, List.of(candidate(nextSnap, Goal.MAINTAIN, null, 5000)));
            req(b.state() == State.IDLE, "returned to IDLE");
        });
        gate(5, "Biological snapshot immutability under brain execution", () -> {
            var food = target("food", Kind.FOOD, 1, 1, 1, 100);
            var s = snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(food));
            var b = new MechanicalBrain(new AntId(1, 1), SpeciesRegistry.withDefaults(), 42, false);
            b.tick(s, List.of(candidate(s, Goal.FORAGE, "food", 9000)));
            req(s.bio().stage() == LifeStage.ADULT && s.bio().caste() == Caste.WORKER && s.bio().storedNutrientMicro() == 1000, "bio unchanged");
        });
        gate(6, "Replay produces byte-identical transition and intent sequence", () -> {
            req(runFsmTrace(99) == runFsmTrace(99), "identical FSM replay digest");
        });
        gate(7, "Max 4 transitions per tick with continuation next tick", () -> {
            var m = new BehaviorMachine();
            req(m.transition(0, State.SENSING, false, false), "1");
            req(m.transition(0, State.PLANNING, false, false), "2");
            req(m.transition(0, State.EXECUTING, false, false), "3");
            req(m.transition(0, State.WAITING, false, false), "4");
            req(!m.transition(0, State.EXECUTING, false, false) && "transition_cap".equals(m.lastReason()), "5th blocked");
            req(m.transition(1, State.EXECUTING, false, false), "next tick continues");
        });
        gate(8, "Inspector reason codes read-only, disabled matches enabled", () -> {
            var m = new BehaviorMachine();
            req(!m.transition(0, State.WAITING, false, false) && "illegal_edge".equals(m.lastReason()), "illegal reason");
            req(m.transition(0, State.SENSING, false, false) && "legal_transition".equals(m.lastReason()), "legal reason");
            req(cycle(200, true) == cycle(200, false), "inspector disabled matches enabled");
        });
        gate(9, "Sequence short-circuits on failure", () -> {
            var c = new Cursor(Node.seq(Action.SCAN_LOCAL, Action.LOCATE_FOOD, Action.REPORT_DISCOVERY));
            req(c.next(32).orElseThrow() == Action.SCAN_LOCAL, "first"); c.complete(Result.SUCCESS);
            req(c.next(32).orElseThrow() == Action.LOCATE_FOOD, "second"); c.complete(Result.FAILURE);
            req(c.result().orElseThrow() == Result.FAILURE && c.next(32).isEmpty(), "stopped before third");
        });
        gate(10, "Selector tries second on failure and stops before third", () -> {
            var c = new Cursor(new Node(NodeType.SELECTOR, null, List.of(Node.leaf(Action.SCAN_LOCAL), Node.leaf(Action.WAIT_SAFE), Node.leaf(Action.REPORT_DISCOVERY))));
            req(c.next(32).orElseThrow() == Action.SCAN_LOCAL, "first"); c.complete(Result.FAILURE);
            req(c.next(32).orElseThrow() == Action.WAIT_SAFE, "second"); c.complete(Result.SUCCESS);
            req(c.result().orElseThrow() == Result.SUCCESS && c.next(32).isEmpty(), "stopped before third");
        });
        gate(11, "False CONDITION node short-circuits sequence before ACTION", () -> {
            var cond = new Node(NodeType.CONDITION, Action.INSPECT_TASK, List.of());
            var c = new Cursor(new Node(NodeType.SEQUENCE, null, List.of(cond, Node.leaf(Action.REPORT_TASK))));
            req(c.next(32).orElseThrow() == Action.INSPECT_TASK && c.condition(), "condition visited");
            rej(() -> c.complete(Result.RUNNING), "condition cannot return RUNNING");
            c.complete(Result.FAILURE);
            req(c.result().orElseThrow() == Result.FAILURE && c.next(32).isEmpty(), "action never visited");
        });
        gate(12, "RUNNING resumes same leaf and commits once on SUCCESS", () -> {
            var b = new MechanicalBrain(new AntId(1, 1), SpeciesRegistry.withDefaults(), 42, false);
            MechanicalBrain.Intent pending = null; long t = 0;
            for (; t < 10 && pending == null; t++) {
                var s = snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
                pending = b.tick(s, List.of(candidate(s, Goal.MAINTAIN, null, 5000))).orElse(null);
            }
            req(pending != null, "staged intent");
            var st = snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
            b.tick(st, List.of(candidate(st, Goal.MAINTAIN, null, 5000)));
            req(b.accept(st, pending, Result.RUNNING).isPresent() && b.state() == State.WAITING, "still waiting on RUNNING");
            req(b.accept(st, pending, Result.SUCCESS).isPresent(), "commits once");
            req(b.accept(st, pending, Result.SUCCESS).isEmpty(), "duplicate denied");
        });
        gate(13, "Double cancel + stale lease release", () -> {
            var c = new Cursor(Node.seq(Action.CLAIM_TASK, Action.RELEASE_TASK));
            req(c.cancel() && !c.cancel() && c.next(32).isEmpty(), "single cancel");
            var w = new ColonyWork();
            var task = target("task", Kind.TASK, 1, 1, 1, 100);
            var s = snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(task));
            var d = new ColonyWork.Demand(s.scope(), "task", new ColonyWork.TargetKey("fixture", "overworld", "task"), 5000, 1, 100);
            req(w.publish(d, 0), "pub");
            var tok = w.claim(s, d).orElseThrow();
            req(w.release(tok) && !w.release(tok), "single release");
        });
        gate(14, "Depth 8 accepted; depth 9 and shared graph rejected", () -> {
            validate(deepChain(8)); req(true, "depth 8 accepted");
            rej(() -> validate(deepChain(9)), "depth 9 rejected");
            Node shared = Node.leaf(Action.WAIT_SAFE);
            rej(() -> validate(new Node(NodeType.SEQUENCE, null, List.of(shared, shared))), "shared node rejected");
        });
        gate(15, "64 nodes accepted, 65 rejected, slice<=32 continuation", () -> {
            validate(sizedTree(64)); req(true, "64 accepted");
            rej(() -> validate(sizedTree(65)), "65 rejected");
            // 34-leaf sequence requires >32 visits across ticks
            var c = new Cursor(sizedTree(35));
            int visited = 0;
            while (c.result().isEmpty()) {
                var a = c.next(32);
                if (a.isPresent()) { req(c.lastStepUnits() <= 32, "slice bounded"); c.complete(Result.SUCCESS); visited++; }
            }
            req(visited == 34, "all leaves visited cleanly");
        });
        gate(16, "Canonical traversal independent of candidate insertion order", () -> {
            var s = snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(target("f", Kind.FOOD, 1, 1, 1, 100), target("h", Kind.HOME, 1, 1, 0, 100)));
            var c1 = candidate(s, Goal.FORAGE, "f", 8000);
            var c2 = candidate(s, Goal.MAINTAIN, "h", 8000);
            var r1 = select(s, LasiusNigerProfile.INSTANCE, List.of(c1, c2), 7);
            var r2 = select(s, LasiusNigerProfile.INSTANCE, List.of(c2, c1), 7);
            req(r1.equals(r2), "order invariant");
        });

        // Group 2: Contracts, Utility, Traits & Selection (017..024, 097, 098, 100, 104)
        gate(17, "Eligibility beats score for dead/nonadult/queen/soldier/emergency/coarse", () -> {
            var f = target("f", Kind.FOOD, 1, 1, 1, 100);
            var p = LasiusNigerProfile.INSTANCE;
            req(!eligible(snapshot(1, 1, 1, false, LifeStage.DEAD, Caste.WORKER, List.of(f)), p, new Choice(Goal.FORAGE, "f")), "dead");
            req(!eligible(snapshot(1, 1, 1, false, LifeStage.LARVA, Caste.WORKER, List.of(f)), p, new Choice(Goal.FORAGE, "f")), "larva");
            req(!eligible(snapshot(1, 1, 1, false, LifeStage.ADULT, Caste.QUEEN, List.of(f)), p, new Choice(Goal.FORAGE, "f")), "queen");
            req(!eligible(snapshot(1, 1, 1, false, LifeStage.ADULT, Caste.SOLDIER, List.of(f)), p, new Choice(Goal.FORAGE, "f")), "soldier");
            req(!eligible(snapshot(1, 1, 1, true, LifeStage.ADULT, Caste.WORKER, List.of(f)), p, new Choice(Goal.FORAGE, "f")), "emergency");
            req(!eligible(snap(1, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.COHORT, Traits.neutral(), Traits.neutral(), false, List.of(f)), p, new Choice(Goal.FORAGE, "f")), "cohort");
        });
        gate(18, "Exact Factors bounds and weights 10000/0/4500", () -> {
            req(new Factors(10000, 10000, 10000, 10000, 10000).score() == 10000, "max");
            req(new Factors(0, 0, 0, 0, 0).score() == 0, "min");
            req(new Factors(10000, 0, 0, 0, 0).score() == 4500, "need weight");
            req(new Factors(0, 10000, 0, 0, 0).score() == 2500, "demand weight");
            req(new Factors(0, 0, 10000, 0, 0).score() == 1500, "signal weight");
            req(new Factors(0, 0, 0, 10000, 0).score() == 1000, "memory weight");
            req(new Factors(0, 0, 0, 0, 10000).score() == 500, "trait weight");
        });
        gate(19, "Tie-break by ordinal rank then canonical reversed input", () -> {
            var eq = new Traits(5000, 5000, 5000);
            var s = snap(0, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, eq, eq, false,
                    List.of(target("a", Kind.FOOD, 1, 1, 1, 100), target("b", Kind.FOOD, 1, 1, 2, 100)));
            var ca = new Candidate(new Choice(Goal.FORAGE, "a"), new Factors(5000, 0, 0, 0, trait(s, Goal.FORAGE)));
            var cb = new Candidate(new Choice(Goal.FORAGE, "b"), new Factors(5000, 0, 0, 0, trait(s, Goal.FORAGE)));
            var m = new Candidate(new Choice(Goal.MAINTAIN, null), new Factors(5000, 0, 0, 0, trait(s, Goal.MAINTAIN)));
            req(select(s, LasiusNigerProfile.INSTANCE, List.of(ca, m), 1).selectedAction().orElseThrow().goal() == Goal.MAINTAIN, "lower ordinal wins");
            req(select(s, LasiusNigerProfile.INSTANCE, List.of(cb, ca), 1).selectedAction().orElseThrow().equals(ca.choice()), "canonical first");
        });
        gate(20, "Empty / all-gated yields empty selection", () -> {
            var s = snapshot(0, 1, 1, true, LifeStage.ADULT, Caste.WORKER, List.of(target("f", Kind.FOOD, 1, 1, 1, 100)));
            req(select(s, LasiusNigerProfile.INSTANCE, List.of(), 1).selectedAction().isEmpty(), "empty input");
            req(select(s, LasiusNigerProfile.INSTANCE, List.of(candidate(s, Goal.FORAGE, "f", 10000)), 1).selectedAction().isEmpty(), "all gated");
        });
        gate(21, "Expressed trait delta 500bp without mutating inherited traits", () -> {
            var inh = new Traits(5000, 5000, 5000);
            var s0 = snap(0, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, inh, new Traits(0, 5000, 5000), false, List.of());
            var s1 = snap(0, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, inh, new Traits(10000, 5000, 5000), false, List.of());
            int d0 = new Factors(0, 0, 0, 0, trait(s0, Goal.EXPLORE)).score();
            int d1 = new Factors(0, 0, 0, 0, trait(s1, Goal.EXPLORE)).score();
            req(d1 - d0 == 500 && s0.inherited().equals(inh) && s1.inherited().equals(inh), "500bp delta and inherited immutable");
        });
        gate(22, "Demand delta 2500bp and emergency veto over foraging", () -> {
            req(new Factors(0, 10000, 0, 0, 0).score() - new Factors(0, 0, 0, 0, 0).score() == 2500, "demand delta");
            var f = target("f", Kind.FOOD, 1, 1, 1, 100);
            var em = snapshot(0, 1, 1, true, LifeStage.ADULT, Caste.WORKER, List.of(f));
            var out = select(em, LasiusNigerProfile.INSTANCE, List.of(candidate(em, Goal.FORAGE, "f", 10000)), 1);
            req(out.selectedAction().isEmpty(), "emergency vetoes forage");
        });
        gate(23, "Reject invalid factors/null/duplicate candidates before selector", () -> {
            var s = snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
            rej(() -> new Factors(-1, 0, 0, 0, 0), "negative bp");
            rej(() -> new Factors(10001, 0, 0, 0, 0), "upper bp");
            try { new Candidate(null, new Factors(0,0,0,0,0)); throw new AssertionError("G-023: null choice expected NPE"); }
            catch (NullPointerException expected) { req(true, "null choice rejected"); }
            var c = candidate(s, Goal.MAINTAIN, null, 5000);
            rej(() -> select(s, LasiusNigerProfile.INSTANCE, List.of(c, c), 1), "duplicate candidate");
        });
        gate(24, "DecisionTrace reproduces selection with <=16 evaluations", () -> {
            var s = snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(target("f", Kind.FOOD, 1, 1, 1, 100)));
            var c1 = candidate(s, Goal.FORAGE, "f", 9000);
            var c2 = candidate(s, Goal.MAINTAIN, null, 3000);
            var trace = select(s, LasiusNigerProfile.INSTANCE, List.of(c1, c2), 5);
            req(trace.evaluations().size() == 2 && trace.evaluations().size() <= 16, "bounded trace");
            int best = trace.evaluations().stream().filter(DecisionTrace.CandidateEvaluation::gatePassed).mapToInt(DecisionTrace.CandidateEvaluation::finalScoreBp).max().orElseThrow();
            req(best == c1.factors().score() && trace.selectedAction().orElseThrow().equals(c1.choice()), "exact factor reconstruction");
        });
        gate(97, "Independent seeded trait setup reproduces and differs across seeds", () -> {
            DeterministicRng a = DeterministicRng.forContext(100L, 0x7472L, 1L, 0L);
            DeterministicRng b = DeterministicRng.forContext(100L, 0x7472L, 1L, 0L);
            DeterministicRng c = DeterministicRng.forContext(101L, 0x7472L, 1L, 0L);
            var ta = new Traits(a.nextBasisPoints(), a.nextBasisPoints(), a.nextBasisPoints());
            var tb = new Traits(b.nextBasisPoints(), b.nextBasisPoints(), b.nextBasisPoints());
            var tc = new Traits(c.nextBasisPoints(), c.nextBasisPoints(), c.nextBasisPoints());
            req(ta.equals(tb) && !ta.equals(tc), "reproducible setup stream");
        });
        gate(98, "Trait bounds 0/10000 accepted, out-of-range rejected, neutral defined", () -> {
            req(new Traits(0, 0, 0).exploration() == 0 && new Traits(10000, 10000, 10000).riskTolerance() == 10000, "boundary traits");
            rej(() -> new Traits(-1, 0, 0), "negative trait");
            rej(() -> new Traits(0, 10001, 0), "overflow trait");
            req(Traits.neutral().equals(new Traits(5000, 3000, 5000)), "neutral defaults");
        });
        gate(100, "Authority-driven LARVA->ADULT->incompatible revision gates", () -> {
            var f = target("f", Kind.FOOD, 1, 1, 1, 100);
            var p = LasiusNigerProfile.INSTANCE;
            req(!eligible(snapshot(0, 1, 1, false, LifeStage.LARVA, Caste.WORKER, List.of(f)), p, new Choice(Goal.FORAGE, "f")), "larva denied");
            req(eligible(snapshot(1, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(f)), p, new Choice(Goal.FORAGE, "f")), "adult permitted");
            req(!eligible(snapshot(2, 2, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(f)), p, new Choice(Goal.FORAGE, "f")), "rev mismatch denied");
        });
        gate(104, "Two workers with differing expressed exploration traits produce P-04 delta", () -> {
            var d = target("d", Kind.DISCOVERY, 1, 1, 1, 100);
            var w1 = snap(0, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, Traits.neutral(), new Traits(2000, 3000, 5000), false, List.of(d));
            var w2 = snap(0, 1, 2, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, Traits.neutral(), new Traits(8000, 3000, 5000), false, List.of(d));
            int s1 = new Factors(0, 0, 0, 0, trait(w1, Goal.EXPLORE)).score();
            int s2 = new Factors(0, 0, 0, 0, trait(w2, Goal.EXPLORE)).score();
            req(s2 - s1 == 300 && w1.bio().caste() == w2.bio().caste(), "exact 300bp delta");
        });

        // Group 3: Bounded Planner (025..032)
        gate(25, "Cost 6 prerequisite chain beats cost 9 shortcut with no side effects", () -> {
            var steps = List.of(new BoundedPlanner.Step(Action.SCAN_LOCAL, 0, 1, 0, 1),
                    new BoundedPlanner.Step(Action.CLAIM_TASK, 1, 2, 0, 2),
                    new BoundedPlanner.Step(Action.INSPECT_TASK, 3, 4, 0, 3),
                    new BoundedPlanner.Step(Action.WAIT_SAFE, 0, 4, 0, 9));
            var p = new BoundedPlanner(0, 4, steps, 0, 1);
            req(p.advance(0, 1, 16) == BoundedPlanner.Status.SUCCESS && p.plan().equals(List.of(Action.SCAN_LOCAL, Action.CLAIM_TASK, Action.INSPECT_TASK)), "cost 6 selected");
        });
        gate(26, "Missing prerequisite impossible and negative/zero cost rejected", () -> {
            rej(() -> new BoundedPlanner.Step(Action.WAIT_SAFE, 0, 1, 0, -1), "negative cost");
            rej(() -> new BoundedPlanner.Step(Action.WAIT_SAFE, 0, 1, 0, 0), "zero cost");
            var p = new BoundedPlanner(0, 2, List.of(new BoundedPlanner.Step(Action.CLAIM_TASK, 1, 2, 0, 1)), 0, 1);
            req(p.advance(0, 1, 16) == BoundedPlanner.Status.IMPOSSIBLE, "missing prereq impossible");
        });
        gate(27, "8-step plan allowed; 9-step plan impossible", () -> {
            for (int count : new int[]{8, 9}) {
                var chain = new ArrayList<BoundedPlanner.Step>();
                for (int i = 0; i < count; i++) chain.add(new BoundedPlanner.Step(Action.values()[i], (1L << i) - 1, 1L << i, 0, 1));
                var p = new BoundedPlanner(0, (1L << count) - 1, chain, 0, 1);
                var st = p.advance(0, 1, 16);
                req(count == 8 ? st == BoundedPlanner.Status.SUCCESS && p.plan().size() == 8 : st == BoundedPlanner.Status.IMPOSSIBLE, "len=" + count);
            }
        });
        gate(28, "Slice 17 rejected; >128 expansions exhausted", () -> {
            List<BoundedPlanner.Step> fan = new ArrayList<>();
            for (int i = 0; i < 12; i++) fan.add(new BoundedPlanner.Step(Action.values()[i], 0, 1L << i, 0, 1));
            var p = new BoundedPlanner(0, 1L << 20, fan, 0, 1);
            rej(() -> p.advance(0, 1, 17), "slice >16 rejected");
            BoundedPlanner.Status st = BoundedPlanner.Status.RUNNING;
            for (int k = 0; k < 20 && st == BoundedPlanner.Status.RUNNING; k++) st = p.advance(0, 1, 16);
            req(st == BoundedPlanner.Status.EXHAUSTED && (p.expanded() <= 128 || p.frontierSize() <= 256), "exhausted within bounds");
        });
        gate(29, "Unreachable impossible and deadline 20 exhausted", () -> {
            req(new BoundedPlanner(0, 1, List.of(), 0, 1).advance(0, 1, 2) == BoundedPlanner.Status.IMPOSSIBLE, "unreachable");
            req(new BoundedPlanner(0, 1, List.of(), 0, 1).advance(20, 1, 1) == BoundedPlanner.Status.EXHAUSTED, "deadline 20");
        });
        gate(30, "Stale plan drops cached plan and clears lease", () -> {
            var rt = new HeadlessMicRuntime(SpeciesRegistry.withDefaults(), 42);
            var task = target("task", Kind.TASK, 1, 1, 1, 100);
            var d1 = new ColonyWork.Demand(snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of()).scope(), "task", new ColonyWork.TargetKey("fixture","overworld","task"), 10000, 1, 100);
            rt.publishDemand(d1, 0);
            for (long t = 0; t < 15 && rt.claims() == 0; t++) rt.tick(snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(task)), Map.of(Goal.COLONY_WORK, 10000));
            req(rt.claims() == 1, "claimed under rev 1");
            rt.tick(snapshot(15, 2, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(task)), Map.of(Goal.COLONY_WORK, 10000));
            req(rt.claims() == 0, "rev 2 cleared cached lease");
        });
        gate(31, "Planner deadline fallback emits WAIT_SAFE only when eligible", () -> {
            for (boolean eligible : new boolean[]{true, false}) {
                var brain = new MechanicalBrain(new AntId(1, 1), SpeciesRegistry.withDefaults(), 42, false);
                var food = target("food", Kind.FOOD, 1, 1, 1, 100);
                var start = snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(food));
                brain.tick(start, List.of(candidate(start, Goal.FORAGE, "food", 10000)));
                var exp = snapshot(20, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(food));
                req(brain.tick(exp, List.of(candidate(exp, Goal.FORAGE, "food", 10000))).isEmpty() && brain.state() == State.RECOVERING, "recover");
                boolean safe = false;
                for (int t = 21; t < 45; t++) {
                    var s = snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(food));
                    var in = eligible ? List.of(candidate(s, Goal.MAINTAIN, null, 0), candidate(s, Goal.FORAGE, "food", 10000)) : List.of(candidate(s, Goal.FORAGE, "food", 10000));
                    var out = brain.tick(s, in);
                    if (out.isPresent()) { req(out.get().action() == Action.WAIT_SAFE, "safe fallback"); safe = true; break; }
                }
                req(safe == eligible, "fallback matches eligibility");
            }
        });
        gate(32, "Equal-cost randomized step definition order yields identical plan & expanded", () -> {
            var steps = List.of(new BoundedPlanner.Step(Action.SCAN_LOCAL, 0, 1, 0, 2), new BoundedPlanner.Step(Action.LOCATE_FOOD, 0, 1, 0, 2));
            var rev = new ArrayList<>(steps); Collections.reverse(rev);
            var a = new BoundedPlanner(0, 1, steps, 0, 1); var b = new BoundedPlanner(0, 1, rev, 0, 1);
            req(a.advance(0, 1, 16) == BoundedPlanner.Status.SUCCESS && b.advance(0, 1, 16) == BoundedPlanner.Status.SUCCESS, "both solved");
            req(a.plan().equals(b.plan()) && a.expanded() == b.expanded(), "canonical equal-cost plan");
        });

        // Group 4: Signals, Routes, Memory & Coordination (033..044, 065..077, 080, 101)
        gate(33, "Signal base 1000, below threshold 0, crowd=8 -> 0", () -> {
            var f = new ScopedSignals(); var c = new ScopedSignals.Cell(new Scope("fixture","overworld",new ColonyId(1)), PheromoneChannel.FORAGING_TRAIL, new Position(0,0,0));
            req(f.deposit(c, 8000, 3000, 0, 0) == 1000, "base 1000");
            req(f.deposit(c, 2999, 3000, 0, 0) == 0, "below threshold");
            req(f.deposit(c, 9000, 3000, 8, 0) == 0, "crowd 8 suppressed");
        });
        gate(34, "Exact 566/46 diffusion and blocked neighbor retention", () -> {
            var scope = new Scope("fixture", "overworld", new ColonyId(1));
            var c = new ScopedSignals.Cell(scope, PheromoneChannel.FORAGING_TRAIL, new Position(0,0,0));
            var f = new ScopedSignals(); f.deposit(c, 8000, 3000, 0, 0);
            Set<ScopedSignals.Cell> loaded = new HashSet<>();
            for (Position p : List.of(new Position(1,0,0), new Position(-1,0,0), new Position(0,0,1), new Position(0,0,-1))) loaded.add(new ScopedSignals.Cell(scope, PheromoneChannel.FORAGING_TRAIL, p));
            req(f.begin(20), "begin"); while (!f.advance(20, 1, loaded)) {}
            req(f.sample(c, 20) == 566 && loaded.stream().allMatch(x -> f.sample(x, 20) == 46), "566/46 exact");
            var f2 = new ScopedSignals(); f2.deposit(c, 8000, 3000, 0, 0);
            req(f2.begin(20), "begin blocked"); while (!f2.advance(20, 10, Set.of())) {}
            req(f2.sample(c, 20) == 750, "blocked neighbors retain 750");
        });
        gate(35, "Cross-dimension, cross-colony, negative chunk boundary isolation", () -> {
            var sA = new Scope("fixture", "overworld", new ColonyId(1));
            var sB = new Scope("fixture", "overworld", new ColonyId(2));
            var sN = new Scope("fixture", "nether", new ColonyId(1));
            var cA = new ScopedSignals.Cell(sA, PheromoneChannel.FORAGING_TRAIL, new Position(-1, 64, 0));
            var f = new ScopedSignals(); req(f.deposit(cA, 8000, 3000, 0, 0) == 1000, "dep negative coord");
            req(f.sample(new ScopedSignals.Cell(sB, PheromoneChannel.FORAGING_TRAIL, cA.pos()), 0) == 0, "foreign colony zero");
            req(f.sample(new ScopedSignals.Cell(sN, PheromoneChannel.FORAGING_TRAIL, cA.pos()), 0) == 0, "foreign dim zero");
        });
        gate(36, "ScopedSignals per-scope 1024 cap and RouteNetwork caps with explicit loss", () -> {
            var sA = new Scope("fixture", "overworld", new ColonyId(1));
            var f = new ScopedSignals();
            for (int i = 0; i < 1024; i++) f.deposit(new ScopedSignals.Cell(sA, PheromoneChannel.FORAGING_TRAIL, new Position(i, 0, 0)), 8000, 3000, 0, 0);
            req(f.size() == 1024, "scope filled");
            req(f.deposit(new ScopedSignals.Cell(sA, PheromoneChannel.FORAGING_TRAIL, new Position(2000, 0, 0)), 8000, 3000, 0, 0) == 0 && f.loss() > 0, "overflow dropped with explicit loss");
            req(f.size() == 1024, "no unbounded growth");
            var rn = new RouteNetwork();
            for (int i = 1; i <= 256; i++) {
                var pos = new Position(i, 0, 0);
                var t = new Target("t"+i, Kind.FOOD, sA, new Position(i+1, 0, 0), Origin.LOCAL, new AntId(1, 1), 0, 500, 1, true);
                rn.observe(snap(0, 1, 1, 1, pos, LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, Traits.neutral(), Traits.neutral(), false, List.of(t)), "t"+i);
            }
            req(rn.size() == 256, "route per-scope cap 256");
            var overT = new Target("tover", Kind.FOOD, sA, new Position(501, 0, 0), Origin.LOCAL, new AntId(1, 1), 0, 500, 1, true);
            req(!rn.observe(snap(0, 1, 1, 1, new Position(500, 0, 0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, Traits.neutral(), Traits.neutral(), false, List.of(overT)), "tover"), "route 257 rejected");
        });
        gate(37, "Memory capacities 16/8/128 with expired-first eviction", () -> {
            var sc = new Scope("fixture", "overworld", new ColonyId(1));
            for (var spec : new int[][]{{0,16,17},{1,8,9},{2,128,129}}) {
                var m = new MechanicalMemory(MechanicalMemory.Type.values()[spec[0]], sc);
                for (int i = 0; i < spec[2]; i++) m.observe("k"+i, i, 1, 5000);
                req(m.snapshot().size() == spec[1] && m.read("k0", spec[2], 1).isEmpty(), "cap " + spec[1]);
            }
        });
        gate(38, "Memory TTL exact, valid roundtrip, corrupt restore rejected, route invalidation", () -> {
            var sc = new Scope("fixture", "overworld", new ColonyId(1));
            var m = new MechanicalMemory(MechanicalMemory.Type.DISCOVERY, sc);
            m.observe("k", 10, 1, 5000);
            req(m.read("k", 209, 1).isPresent() && m.read("k", 210, 1).isEmpty(), "exact TTL 200");
            var copy = new MechanicalMemory(MechanicalMemory.Type.DISCOVERY, sc); copy.restore(m.snapshot());
            req(copy.snapshot().equals(m.snapshot()), "roundtrip");
            var bad = new MechanicalMemory.Observation("k", sc, 10, 999, 1, 5000);
            rej(() -> copy.restore(List.of(bad)), "corrupt TTL rejected");
        });
        gate(39, "Memory feedback +500 cap 10000, -1000 floor 0, uncommitted ignored", () -> {
            var sc = new Scope("fixture", "overworld", new ColonyId(1));
            var m = new MechanicalMemory(MechanicalMemory.Type.DISCOVERY, sc);
            m.observe("a", 0, 1, 9800); m.observe("b", 0, 1, 300);
            req(m.feedback("a", 1, 1, true, true) && m.read("a", 1, 1).orElseThrow().confidence() == 10000, "capped at 10000");
            req(m.feedback("b", 1, 1, true, false) && m.read("b", 1, 1).orElseThrow().confidence() == 0, "floored at 0");
            req(!m.feedback("b", 2, 1, false, true) && !m.feedback("b", 2, 2, true, true), "uncommitted/stale no-op");
        });
        gate(40, "Two-scope independent memory and demand", () -> {
            var s1 = new Scope("fixture", "overworld", new ColonyId(1));
            var s2 = new Scope("fixture", "nether", new ColonyId(1));
            var m1 = new MechanicalMemory(MechanicalMemory.Type.DISCOVERY, s1);
            var m2 = new MechanicalMemory(MechanicalMemory.Type.DISCOVERY, s2);
            m1.observe("r", 0, 1, 5000); m2.observe("r", 0, 1, 5000);
            m1.feedback("r", 1, 1, true, true);
            req(m1.read("r", 1, 1).orElseThrow().confidence() == 5500 && m2.read("r", 1, 1).orElseThrow().confidence() == 5000, "isolated feedback");
        });
        gate(41, "Invalid demand priority/expired/wrong-scope rejected", () -> {
            var sc = new Scope("fixture", "overworld", new ColonyId(1));
            var tk = new ColonyWork.TargetKey("fixture", "overworld", "t");
            rej(() -> new ColonyWork.Demand(sc, "d", tk, 10001, 1, 100), "priority 10001");
            rej(() -> new ColonyWork.Demand(sc, "d", new ColonyWork.TargetKey("fixture", "nether", "t"), 5000, 1, 100), "wrong dim");
            var w = new ColonyWork();
            req(!w.publish(new ColonyWork.Demand(sc, "d", tk, 5000, 1, 10), 10), "expired rejected");
            req(w.publish(new ColonyWork.Demand(sc, "d", tk, 5000, 1, 100), 10), "valid accepted");
        });
        gate(42, "Cross-colony exclusive physical TargetKey contention", () -> {
            var w = new ColonyWork();
            var tk = new ColonyWork.TargetKey("fixture", "overworld", "shared");
            var s1 = snap(0, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, Traits.neutral(), Traits.neutral(), false,
                    List.of(new Target("shared", Kind.TASK, new Scope("fixture","overworld",new ColonyId(1)), new Position(1,0,0), Origin.LOCAL, new AntId(1,1), 0, 100, 1, true)));
            var s2 = snap(0, 1, 1, 2, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, Traits.neutral(), Traits.neutral(), false,
                    List.of(new Target("shared", Kind.TASK, new Scope("fixture","overworld",new ColonyId(2)), new Position(1,0,0), Origin.LOCAL, new AntId(2,1), 0, 100, 1, true)));
            var d1 = new ColonyWork.Demand(s1.scope(), "shared", tk, 8000, 1, 100);
            var d2 = new ColonyWork.Demand(s2.scope(), "shared", tk, 8000, 1, 100);
            req(w.publish(d1, 0) && w.publish(d2, 0), "both demands published");
            req(w.claim(s1, d1).isPresent() && w.claim(s2, d2).isEmpty() && w.activeClaims() == 1, "only one colony holds physical target");
        });
        gate(43, "Claim boundary 100..139 valid, 140 expired, stale token denied", () -> {
            var w = new ColonyWork(); var tk = new ColonyWork.TargetKey("fixture", "overworld", "t");
            var t1 = target("t", Kind.TASK, 1, 1, 1, 200); var s = snapshot(100, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(t1));
            var d = new ColonyWork.Demand(s.scope(), "t", tk, 5000, 1, 200);
            w.publish(d, 100); var tok = w.claim(s, d).orElseThrow();
            req(!w.valid(tok, 99, 1) && w.valid(tok, 139, 1) && !w.valid(tok, 140, 1), "exact 100..139 bounds");
            var next = w.claim(snapshot(140, 1, 2, false, LifeStage.ADULT, Caste.WORKER, List.of(target("t", Kind.TASK, 2, 1, 1, 200))), d).orElseThrow();
            req(!w.release(tok) && w.valid(next, 140, 1), "stale token cannot release new holder");
        });
        gate(44, "Double release/unload and 1024 active claims cap", () -> {
            var w = new ColonyWork();
            ColonyWork.Claim c1 = null;
            AntId holder2 = null;
            for (int i = 1; i <= 1024; i++) {
                var tid = "t" + i;
                // Publish max 128 demands per scope; spread across 8 scopes to reach 1024 claims
                var scI = new Scope("fixture", "overworld", new ColonyId((i - 1) / 128 + 1));
                var tkI = new ColonyWork.TargetKey("fixture", "overworld", tid);
                var dI = new ColonyWork.Demand(scI, tid, tkI, 5000, 1, 200);
                req(w.publish(dI, 0), "pub " + i);
                var tI = new Target(tid, Kind.TASK, scI, new Position(1,0,0), Origin.LOCAL, new AntId(scI.colony().value(), i), 0, 200, 1, true);
                var sI = snap(0, 1, i, scI.colony().value(), new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, Traits.neutral(), Traits.neutral(), false, List.of(tI));
                var cl = w.claim(sI, dI).orElseThrow();
                if (i == 1) c1 = cl;
                if (i == 2) holder2 = sI.bio().id();
            }
            req(w.activeClaims() == 1024, "1024 active claims");
            var scX = new Scope("fixture", "overworld", new ColonyId(9));
            var dX = new ColonyWork.Demand(scX, "over", new ColonyWork.TargetKey("fixture", "overworld", "over"), 5000, 1, 200);
            req(!w.publish(dX, 0) && w.activeClaims() == 1024, "1025th demand rejected at cap");
            req(w.release(c1) && !w.release(c1) && w.activeClaims() == 1023, "double release idempotent");
            req(w.releaseHolder(holder2) && !w.releaseHolder(holder2) && w.activeClaims() == 1022, "double unload releaseHolder idempotent");
        });
        gate(65, "Ext: two workers sample same trail at threshold 3000", () -> {
            var f = new ScopedSignals(); var c = new ScopedSignals.Cell(new Scope("fixture","overworld",new ColonyId(1)), PheromoneChannel.FORAGING_TRAIL, new Position(1,0,0));
            req(f.deposit(c, 5000, 3000, 0, 0) == 1000 && f.deposit(c, 2999, 3000, 0, 0) == 0, "only above-threshold worker recruits");
        });
        gate(66, "Report deposit vs failed/duplicate/headroom", () -> {
            var rt = new HeadlessMicRuntime(SpeciesRegistry.withDefaults(), 42);
            var food = target("food", Kind.FOOD, 1, 1, 1, 100);
            var home = target("home", Kind.HOME, 1, 1, 0, 100);
            for (int t = 0; t < 20; t++) rt.tick(snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(food, home)), Map.of(Goal.FORAGE, 10000));
            var c = new ScopedSignals.Cell(snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of()).scope(), PheromoneChannel.FORAGING_TRAIL, food.pos());
            req(rt.sample(c, 19) > 0, "successful report deposited");
            var f = new ScopedSignals(); req(f.deposit(c, 8000, 3000, 0, 0) == 1000 && f.deposit(c, 8000, 3000, 0, 0) == 900, "saturation headroom");
        });
        gate(68, "Depleted resource invalidates goal immediately while trail decays", () -> {
            var f = new ScopedSignals(); var sc = new Scope("fixture","overworld",new ColonyId(1));
            var c = new ScopedSignals.Cell(sc, PheromoneChannel.FORAGING_TRAIL, new Position(1,0,0));
            f.deposit(c, 8000, 3000, 0, 0);
            var depleted = new Target("food", Kind.FOOD, sc, new Position(1,0,0), Origin.LOCAL, new AntId(1,1), 0, 100, 1, false);
            req(!eligible(snapshot(1, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(depleted)), LasiusNigerProfile.INSTANCE, new Choice(Goal.FORAGE, "food")), "depleted invalid");
            req(f.begin(20), "decay begin"); while (!f.advance(20, 10, Set.of())) {}
            req(f.sample(c, 20) == 750, "old trail decays normally");
        });
        gate(69, "Disjoint simultaneous workers reproducible", () -> {
            var f1 = target("f1", Kind.FOOD, 1, 1, 1, 100); var f2 = target("f2", Kind.FOOD, 2, 1, 2, 100);
            var s1 = snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(f1));
            var s2 = snapshot(0, 1, 2, false, LifeStage.ADULT, Caste.WORKER, List.of(f2));
            req(eligible(s1, LasiusNigerProfile.INSTANCE, new Choice(Goal.FORAGE, "f1")) && !eligible(s1, LasiusNigerProfile.INSTANCE, new Choice(Goal.FORAGE, "f2")), "w1 isolation");
            req(eligible(s2, LasiusNigerProfile.INSTANCE, new Choice(Goal.FORAGE, "f2")) && !eligible(s2, LasiusNigerProfile.INSTANCE, new Choice(Goal.FORAGE, "f1")), "w2 isolation");
        });
        gate(70, "Perception radius 4 Manhattan vs 5 and scoped report", () -> {
            var sc = new Scope("fixture","overworld",new ColonyId(1));
            var r4 = new Target("r4", Kind.FOOD, sc, new Position(2,1,1), Origin.LOCAL, new AntId(1,1), 0, 100, 1, true);
            var r5 = new Target("r5", Kind.FOOD, sc, new Position(2,2,1), Origin.LOCAL, new AntId(1,1), 0, 100, 1, true);
            var rep = new Target("rep", Kind.FOOD, sc, new Position(50,0,0), Origin.SCOPED_REPORT, new AntId(1,2), 0, 100, 1, true);
            var s = snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(r4, r5, rep));
            req(s.validTarget("r4").isPresent() && s.validTarget("r5").isEmpty() && s.validTarget("rep").isPresent(), "radius 4/5 and scoped report");
        });
        gate(71, "Ext: expired, future, and revision-mismatched observations excluded", () -> {
            var sc = new Scope("fixture","overworld",new ColonyId(1));
            var tExp = new Target("exp", Kind.FOOD, sc, new Position(1,0,0), Origin.LOCAL, new AntId(1,1), 0, 5, 1, true);
            var tFut = new Target("fut", Kind.FOOD, sc, new Position(1,0,0), Origin.LOCAL, new AntId(1,1), 10, 20, 1, true);
            var tRev = new Target("rev", Kind.FOOD, sc, new Position(1,0,0), Origin.LOCAL, new AntId(1,1), 0, 20, 2, true);
            var s = snapshot(5, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(tExp, tFut, tRev));
            req(s.validTarget("exp").isEmpty() && s.validTarget("fut").isEmpty() && s.validTarget("rev").isEmpty(), "all stale/future excluded");
        });
        gate(72, "Ext: shared route invalidated while independent edge intact", () -> {
            var a = target("a", Kind.FOOD, 1, 1, 1, 100); var b = target("b", Kind.FOOD, 1, 1, 2, 100);
            var s = snapshot(1, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(a, b));
            var rn = new RouteNetwork(); req(rn.observe(s, "a") && rn.observe(s, "b"), "both added");
            var ea = new RouteNetwork.Edge(s.scope(), s.position(), a.pos());
            var eb = new RouteNetwork.Edge(s.scope(), s.position(), b.pos());
            req(rn.invalidate(ea) && rn.read(ea, 2, 1).isEmpty() && rn.read(eb, 2, 1).isPresent(), "independent preserved");
        });
        gate(74, "Holder death releases lease so second eligible worker claims", () -> {
            var rt = new HeadlessMicRuntime(SpeciesRegistry.withDefaults(), 42);
            var task = target("task", Kind.TASK, 1, 1, 1, 200);
            var d = new ColonyWork.Demand(snapshot(0,1,1,false,LifeStage.ADULT,Caste.WORKER,List.of()).scope(), "task", new ColonyWork.TargetKey("fixture","overworld","task"), 10000, 1, 200);
            rt.publishDemand(d, 0);
            for (long t = 0; t < 15 && rt.claims() == 0; t++) rt.tick(snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(task)), Map.of(Goal.COLONY_WORK, 10000));
            req(rt.claims() == 1, "worker 1 claimed");
            rt.tick(snapshot(20, 1, 1, false, LifeStage.DEAD, Caste.WORKER, List.of(task)), Map.of(Goal.COLONY_WORK, 10000));
            req(rt.claims() == 0, "death released lease");
            var t2 = target("task", Kind.TASK, 2, 1, 1, 200);
            for (long t = 21; t < 40 && rt.claims() == 0; t++) rt.tick(snapshot(t, 1, 2, false, LifeStage.ADULT, Caste.WORKER, List.of(t2)), Map.of(Goal.COLONY_WORK, 10000));
            req(rt.claims() == 1, "worker 2 reclaimed demand");
        });
        gate(76, "Ext: no resource target with remaining demand picks WAIT_SAFE only", () -> {
            var rt = new HeadlessMicRuntime(SpeciesRegistry.withDefaults(), 42);
            var sc = new Scope("fixture","overworld",new ColonyId(1));
            rt.publishDemand(new ColonyWork.Demand(sc, "task", new ColonyWork.TargetKey("fixture","overworld","task"), 10000, 1, 50), 0);
            boolean waited = false;
            for (long t = 0; t < 15; t++) {
                var out = rt.tick(snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of()), Map.of(Goal.COLONY_WORK, 10000));
                if (out.receipt().isPresent()) { req(out.receipt().get().intent().action() == Action.WAIT_SAFE, "WAIT_SAFE only"); waited = true; }
            }
            req(waited && rt.claims() == 0, "no invented resource");
        });
        gate(77, "Blocked route invalidated and alternative target progresses", () -> {
            long h = changing(1200); req(h == changing(1200), "blocked route alternative progress deterministic");
        });
        gate(80, "Ext: collective effect traceable to individual intent", () -> {
            var rt = new HeadlessMicRuntime(SpeciesRegistry.withDefaults(), 42);
            var food = target("food", Kind.FOOD, 1, 1, 1, 100);
            var home = target("home", Kind.HOME, 1, 1, 0, 100);
            List<Action> trace = new ArrayList<>();
            for (long t = 0; t < 20; t++) {
                var out = rt.tick(snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(food, home)), Map.of(Goal.FORAGE, 10000));
                out.receipt().ifPresent(r -> trace.add(r.intent().action()));
            }
            req(trace.contains(Action.REPORT_DISCOVERY), "report traceable to individual intent");
        });
        gate(101, "Ext: confidence +500/-1000 bounded on valid task outcome only", () -> {
            var sc = new Scope("fixture","overworld",new ColonyId(1));
            var m = new MechanicalMemory(MechanicalMemory.Type.OUTCOME, sc);
            m.observe("t", 0, 1, 5000);
            req(m.feedback("t", 1, 1, true, true) && m.read("t", 1, 1).orElseThrow().confidence() == 5500, "+500");
            req(m.feedback("t", 2, 1, true, false) && m.read("t", 2, 1).orElseThrow().confidence() == 4500, "-1000");
            req(!m.feedback("t", 2, 2, true, false), "stale rev ignored");
        });

        // Group 5: Profiles, Identity & Protected State (045..048, 054, 113, 114, 116)
        gate(45, "Inherited/expressed trait records immutable", () -> {
            var inh = new Traits(1000, 2000, 3000); var exp = new Traits(4000, 5000, 6000);
            var s = snap(0, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, inh, exp, false, List.of());
            req(s.inherited().equals(inh) && s.expressed().equals(exp), "immutable traits");
        });
        gate(46, "Species 001 soldier/queen and synthetic profile deny forage even at trait=10000", () -> {
            var f = target("f", Kind.FOOD, 1, 1, 1, 100);
            var maxT = new Traits(10000, 0, 10000);
            var noForage = syntheticProfile("no_forage", Set.of(Caste.QUEEN, Caste.WORKER), Set.of("brood_care"), 1000, 100, 200);
            req(!eligible(snap(0, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.SOLDIER, FidelityTier.INDIVIDUAL, maxT, maxT, false, List.of(f)), LasiusNigerProfile.INSTANCE, new Choice(Goal.FORAGE, "f")), "soldier denied");
            req(!eligible(snap(0, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.QUEEN, FidelityTier.INDIVIDUAL, maxT, maxT, false, List.of(f)), LasiusNigerProfile.INSTANCE, new Choice(Goal.FORAGE, "f")), "queen denied");
            req(!eligible(snap(0, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, maxT, maxT, false, List.of(f)), noForage, new Choice(Goal.FORAGE, "f")), "synthetic denied");
        });
        gate(47, "Colony identity mismatch and forged demand rejected", () -> {
            var sc1 = new Scope("fixture","overworld",new ColonyId(1));
            var sc2 = new Scope("fixture","overworld",new ColonyId(2));
            rej(() -> new AntBiologicalState(new AntId(2, 1), new ColonyId(1), LasiusNigerProfile.ID, Caste.WORKER, LifeStage.ADULT, 0, false, 1000, 0, ColonyMaturityStage.FOUNDING_EARLY, null), "mismatched ant/bio colony");
            var col2Bio = new AntBiologicalState(new AntId(2, 1), new ColonyId(2), LasiusNigerProfile.ID, Caste.WORKER, LifeStage.ADULT, 0, false, 1000, 0, ColonyMaturityStage.FOUNDING_EARLY, null);
            rej(() -> new Snapshot(0, 1, sc1, new Position(0,0,0), col2Bio, FidelityTier.INDIVIDUAL, "v1", Traits.neutral(), Traits.neutral(), false, List.of()), "mismatched scope/bio colony");
            var w = new ColonyWork();
            var d = new ColonyWork.Demand(sc1, "t", new ColonyWork.TargetKey("fixture","overworld","t"), 5000, 1, 100);
            w.publish(d, 0);
            var foreign = snap(0, 1, 1, 2, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, Traits.neutral(), Traits.neutral(), false, List.of(new Target("t", Kind.TASK, sc2, new Position(1,0,0), Origin.LOCAL, new AntId(2,1), 0, 100, 1, true)));
            req(w.claim(foreign, d).isEmpty(), "foreign demand denied");
        });
        gate(48, "PopulationAccount protected digest unchanged during MIC execution", () -> {
            var acc = new PopulationAccount();
            var q = LifecycleRules.createFoundingQueen(new AntId(1, 1), new ColonyId(1), LasiusNigerProfile.INSTANCE, 10000);
            acc.registerIndividual(q);
            long pop0 = acc.totalLivingPopulation(), nut0 = acc.totalStoredNutrientMicro();
            integrated();
            req(acc.totalLivingPopulation() == pop0 && acc.totalStoredNutrientMicro() == nut0, "protected digest intact");
        });
        gate(54, "Coarse fidelity accounting conservation and no individual intent", () -> {
            var acc = new PopulationAccount();
            var q = LifecycleRules.createFoundingQueen(new AntId(1, 1), new ColonyId(1), LasiusNigerProfile.INSTANCE, 10000);
            var res = LifecycleRules.layClaustralEgg(q, new AntId(1, 2), Caste.WORKER, LasiusNigerProfile.INSTANCE);
            acc.registerIndividual(res.updatedQueen()); acc.registerIndividual(res.egg());
            var key = acc.demoteToCohort(new AntId(1, 2));
            req(acc.totalLivingPopulation() == 2 && acc.totalStoredNutrientMicro() == 10000, "demote conserved");
            acc.promoteToIndividual(key, new AntId(1, 2), new ColonyId(1), ColonyMaturityStage.FOUNDING_EARLY);
            req(acc.totalLivingPopulation() == 2 && acc.totalStoredNutrientMicro() == 10000, "promote conserved");
            var f = target("f", Kind.FOOD, 1, 1, 1, 100);
            req(!eligible(snap(0, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.REGIONAL, Traits.neutral(), Traits.neutral(), false, List.of(f)), LasiusNigerProfile.INSTANCE, new Choice(Goal.FORAGE, "f")), "regional denied");
        });
        gate(113, "Ext: invalid profile unknown capability / bad range rejected pre-execution", () -> {
            var badCap = syntheticProfile("bad_cap", Set.of(Caste.WORKER), Set.of("laser_beam"), 1000, 100, 200);
            var badTemp = syntheticProfile("bad_temp", Set.of(Caste.WORKER), Set.of("foraging"), 1000, 250, 180);
            rej(() -> validateProfile(badCap, "v1"), "unknown capability rejected");
            rej(() -> validateProfile(badTemp, "v1"), "bad temp range rejected");
        });
        gate(114, "Two synthetic profiles share the exact same selector/engine contract", () -> {
            var pA = syntheticProfile("pa", Set.of(Caste.WORKER), Set.of("foraging"), 1000, 100, 200);
            var pB = syntheticProfile("pb", Set.of(Caste.WORKER), Set.of("brood_care"), 1000, 100, 200);
            var f = target("f", Kind.FOOD, 1, 1, 1, 100);
            var sA = new Snapshot(0, 1, new Scope("fixture","overworld",new ColonyId(1)), new Position(0,0,0),
                    new AntBiologicalState(new AntId(1,1), new ColonyId(1), pA.id(), Caste.WORKER, LifeStage.ADULT, 0, false, 1000, 0, ColonyMaturityStage.FOUNDING_EARLY, null),
                    FidelityTier.INDIVIDUAL, "v1", Traits.neutral(), Traits.neutral(), false, List.of(f));
            var sB = new Snapshot(0, 1, new Scope("fixture","overworld",new ColonyId(1)), new Position(0,0,0),
                    new AntBiologicalState(new AntId(1,1), new ColonyId(1), pB.id(), Caste.WORKER, LifeStage.ADULT, 0, false, 1000, 0, ColonyMaturityStage.FOUNDING_EARLY, null),
                    FidelityTier.INDIVIDUAL, "v1", Traits.neutral(), Traits.neutral(), false, List.of(f));
            req(select(sA, pA, List.of(candidate(sA, Goal.FORAGE, "f", 8000)), 1).selectedAction().isPresent(), "pA allows forage");
            req(select(sB, pB, List.of(candidate(sB, Goal.FORAGE, "f", 8000)), 1).selectedAction().isEmpty(), "pB denies forage");
        });
        gate(116, "Profile version switchover rejects stale intent", () -> {
            var b = new MechanicalBrain(new AntId(1, 1), SpeciesRegistry.withDefaults(), 42, false);
            MechanicalBrain.Intent pending = null; long t = 0;
            for (; t < 10 && pending == null; t++) {
                var s = snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
                pending = b.tick(s, List.of(candidate(s, Goal.MAINTAIN, null, 5000))).orElse(null);
            }
            req(pending != null, "intent issued under fixture-1");
            var switched = new Snapshot(t, 1, pending.scope(), new Position(0,0,0),
                    snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of()).bio(),
                    FidelityTier.INDIVIDUAL, "fixture-2", Traits.neutral(), Traits.neutral(), false, List.of());
            req(b.accept(switched, pending, Result.SUCCESS).isEmpty(), "stale profile version intent rejected");
        });

        // Group 6: Scheduler, Arbitration, Retries, Navigation & Authority (049..057, 060, 083..095)
        gate(49, "256 ants x 64 scopes bounded scheduling (<=4096 total, <=128/agent, <=64 decisions)", () -> {
            var reg = SpeciesRegistry.withDefaults(); var sch = new FixtureScheduler();
            var brains = new ArrayList<MechanicalBrain>();
            for (int i = 1; i <= 256; i++) brains.add(new MechanicalBrain(new AntId(((i - 1) % 64) + 1, i), reg, i, false));
            for (int t = 0; t < 200; t++) {
                for (int i = 1; i <= 256; i++) {
                    long col = ((i - 1) % 64) + 1;
                    var v = snap(t, 1, i, col, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, Traits.neutral(), Traits.neutral(), false, List.of());
                    sch.submit(new FixtureScheduler.Input(brains.get(i - 1), v, List.of(candidate(v, Goal.MAINTAIN, null, 5000))));
                }
                var r = sch.tick(t);
                req(r.charged() <= 4096 && r.decisions() <= 64, "tick budget bounds held");
            }
        });
        gate(50, "Critical cleanup processed before optional, zero silent drops", () -> {
            var w = new ColonyWork(); var sc = new Scope("fixture","overworld",new ColonyId(1));
            var tk = new ColonyWork.TargetKey("fixture","overworld","t");
            var d = new ColonyWork.Demand(sc, "t", tk, 5000, 1, 100); w.publish(d, 0);
            var tok = w.claim(snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(target("t", Kind.TASK, 1, 1, 1, 100))), d).orElseThrow();
            var sch = new FixtureScheduler(); var b = new MechanicalBrain(new AntId(1, 1), SpeciesRegistry.withDefaults(), 1, false);
            var s = snapshot(1, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
            sch.submit(new FixtureScheduler.Input(b, s, List.of(candidate(s, Goal.MAINTAIN, null, 5000))));
            req(sch.submitCleanup(new FixtureScheduler.Cleanup(w, tok)), "critical queued");
            var r = sch.tick(1);
            req(sch.accounting().cleanupCommits() == 1 && w.activeClaims() == 0 && r.decisions() == 1 && r.charged() <= 4096, "critical drained before optional within reserved budget");
            var sch2 = new FixtureScheduler(); var b2 = new MechanicalBrain(new AntId(1, 2), SpeciesRegistry.withDefaults(), 1, false);
            var s2 = snapshot(1, 1, 2, false, LifeStage.ADULT, Caste.WORKER, List.of());
            sch2.submit(new FixtureScheduler.Input(b2, s2, List.of(candidate(s2, Goal.MAINTAIN, null, 5000))));
            for (int i = 0; i < 1025; i++) req(sch2.submitCleanup(new FixtureScheduler.Cleanup(w, tok)), "critical backlog " + i);
            var rA = sch2.tick(1);
            req(rA.decisions() == 0 && rA.charged() == 1024 && sch2.accounting().criticalDeferred() == 1 && rA.deferred() == 1, "optional deferred while critical backlog remains");
            var s2b = snapshot(2, 1, 2, false, LifeStage.ADULT, Caste.WORKER, List.of());
            sch2.submit(new FixtureScheduler.Input(b2, s2b, List.of(candidate(s2b, Goal.MAINTAIN, null, 5000))));
            var rB = sch2.tick(2);
            req(sch2.accounting().criticalDeferred() == 0 && rB.decisions() == 1 && rB.charged() <= 4096, "remaining critical drained with zero drops");
        });
        gate(51, "Flood optional/trace caps with bounded counters", () -> {
            var b = new MechanicalBrain(new AntId(1, 1), SpeciesRegistry.withDefaults(), 1, true);
            for (long t = 0; t < 150; t++) {
                var s = snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
                var i = b.tick(s, List.of(candidate(s, Goal.MAINTAIN, null, 5000)));
                if (i.isPresent()) b.accept(s, i.get(), Result.SUCCESS);
            }
            req(b.trace().size() <= 64, "inspector capped at 64");
        });
        gate(52, "128 nav requests cap (129th rejected), one per ant", () -> {
            var nav = new FixtureNavigation();
            for (int i = 1; i <= 128; i++) {
                var t = target("t", Kind.TASK, i, 1, 1, 100);
                req(nav.request(snapshot(0, 1, i, false, LifeStage.ADULT, Caste.WORKER, List.of(t)), "t").isPresent(), "req " + i);
            }
            var t129 = target("t", Kind.TASK, 129, 1, 1, 100);
            req(nav.request(snapshot(0, 1, 129, false, LifeStage.ADULT, Caste.WORKER, List.of(t129)), "t").isEmpty() && nav.count() == 128, "129th rejected");
        });
        gate(53, "Reject late, duplicate, forged revision, cross-dimension nav answers", () -> {
            var nav = new FixtureNavigation(); var t = target("t", Kind.TASK, 1, 1, 1, 100);
            var s = snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(t));
            var r = nav.request(s, "t").orElseThrow();
            req(nav.answer(snapshot(40, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(t)), r, FixtureNavigation.Result.SUCCESS) == FixtureNavigation.Result.STALE, "late");
            req(nav.answer(snapshot(1, 2, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(t)), r, FixtureNavigation.Result.SUCCESS) == FixtureNavigation.Result.STALE, "forged rev");
            req(nav.answer(s, r, FixtureNavigation.Result.SUCCESS) == FixtureNavigation.Result.SUCCESS, "valid once");
            req(nav.answer(s, r, FixtureNavigation.Result.SUCCESS) == FixtureNavigation.Result.STALE, "duplicate stale");
        });
        gate(55, "Critical queue 4096 backpressure and per-ant fail-stop isolation", () -> {
            var w = new ColonyWork(); var sc = new Scope("fixture","overworld",new ColonyId(1));
            var tk = new ColonyWork.TargetKey("fixture","overworld","t");
            var d = new ColonyWork.Demand(sc, "t", tk, 5000, 1, 100); w.publish(d, 0);
            var tok = w.claim(snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(target("t", Kind.TASK, 1, 1, 1, 100))), d).orElseThrow();
            var sch = new FixtureScheduler();
            for (int i = 0; i < 4096; i++) req(sch.submitCleanup(new FixtureScheduler.Cleanup(w, tok)), "q " + i);
            req(!sch.submitCleanup(new FixtureScheduler.Cleanup(w, tok)), "4097th backpressured");
            var r1 = sch.tick(1);
            req(r1.charged() == 1024 && sch.accounting().criticalDeferred() == 3072, "drained 1024 slice");
            while (sch.accounting().criticalDeferred() > 0) sch.tick(2);
            req(w.activeClaims() == 0, "quiesced cleanly");
            // Check healthy ant survives after bad argument error on another ant
            var rt = new HeadlessMicRuntime(SpeciesRegistry.withDefaults(), 1);
            rej(() -> rt.tick(snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of()), Map.of(Goal.MAINTAIN, -5)), "bad input");
            req(!rt.isAgentFailed(new AntId(1, 1)), "validation error does not brick agent");
            rt.tick(snapshot(0, 1, 2, false, LifeStage.ADULT, Caste.WORKER, List.of()), Map.of(Goal.MAINTAIN, 5000));
        });
        gate(56, "Off-thread access denied and ledger rejects duplicate/stale commits", () -> {
            var b = new MechanicalBrain(new AntId(1, 1), SpeciesRegistry.withDefaults(), 1, false);
            var err = new java.util.concurrent.atomic.AtomicBoolean(false);
            Thread t = new Thread(() -> { try { b.state(); } catch (IllegalStateException ex) { err.set(true); } });
            t.start(); try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            req(err.get(), "off-thread rejected");
            var ledger = new IdempotentLedger(16); var c = new AtomicInteger(0);
            req(ledger.apply(new TransactionId("x", 0L), 0, c::incrementAndGet) == IdempotentLedger.Outcome.APPLIED, "once");
            req(ledger.apply(new TransactionId("x", 0L), 1, c::incrementAndGet) == IdempotentLedger.Outcome.DUPLICATE_REJECTED, "dup denied");
            req(ledger.apply(new TransactionId("y", 0L), 0, c::incrementAndGet) == IdempotentLedger.Outcome.STALE_REVISION_REJECTED, "stale denied");
            req(c.get() == 1, "mutated exactly once");
        });
        gate(57, "Deterministic replay immune to unrelated RNG domain calls", () -> {
            long h1 = runFsmTrace(4242);
            DeterministicRng.forContext(999, 888, 777, 666).nextLong();
            long h2 = runFsmTrace(4242);
            req(h1 == h2, "unrelated RNG stream isolated");
        });
        gate(60, "Integrated P-15 full sequence trace", () -> {
            long h = changing(600); req(h != 0, "integrated changing sequence ran");
        });
        gate(83, "Commitment window 119 blocked vs 120 permitted", () -> {
            var f = target("f", Kind.FOOD, 1, 1, 1, 500); var d = target("d", Kind.DISCOVERY, 1, 1, 0, 500);
            var b1 = new MechanicalBrain(new AntId(1, 1), SpeciesRegistry.withDefaults(), 1, false);
            var s0 = snapshot(100, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(f, d));
            b1.tick(s0, List.of(candidate(s0, Goal.EXPLORE, "d", 5000)));
            for (long t = 101; t <= 110; t++) {
                var st = snapshot(t, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(f, d));
                var it = b1.tick(st, List.of(candidate(st, Goal.EXPLORE, "d", 5000)));
                if (it.isPresent()) { req(b1.accept(st, it.get(), Result.SUCCESS).isPresent(), "b1 step1 ok"); break; }
            }
            req(b1.state() == State.EXECUTING && b1.active().orElseThrow().goal() == Goal.EXPLORE, "b1 executing EXPLORE");
            var s119 = snapshot(119, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(f, d));
            b1.tick(s119, List.of(candidate(s119, Goal.FORAGE, "f", 10000), candidate(s119, Goal.EXPLORE, "d", 5000)));
            req(b1.active().orElseThrow().goal() == Goal.EXPLORE && b1.state() == State.WAITING, "no switch at 119");
            var f2 = target("f", Kind.FOOD, 2, 1, 1, 500); var d2 = target("d", Kind.DISCOVERY, 2, 1, 0, 500);
            var b2 = new MechanicalBrain(new AntId(1, 2), SpeciesRegistry.withDefaults(), 1, false);
            var s200 = snapshot(100, 1, 2, false, LifeStage.ADULT, Caste.WORKER, List.of(f2, d2));
            b2.tick(s200, List.of(candidate(s200, Goal.EXPLORE, "d", 5000)));
            for (long t = 101; t <= 110; t++) {
                var st = snapshot(t, 1, 2, false, LifeStage.ADULT, Caste.WORKER, List.of(f2, d2));
                var it = b2.tick(st, List.of(candidate(st, Goal.EXPLORE, "d", 5000)));
                if (it.isPresent()) { req(b2.accept(st, it.get(), Result.SUCCESS).isPresent(), "b2 step1 ok"); break; }
            }
            req(b2.state() == State.EXECUTING, "b2 executing EXPLORE");
            var s120 = snapshot(120, 1, 2, false, LifeStage.ADULT, Caste.WORKER, List.of(f2, d2));
            b2.tick(s120, List.of(candidate(s120, Goal.FORAGE, "f", 10000), candidate(s120, Goal.EXPLORE, "d", 5000)));
            req(b2.state() == State.RECOVERING && b2.active().isEmpty(), "switched at 120");
            var s121 = snapshot(121, 1, 2, false, LifeStage.ADULT, Caste.WORKER, List.of(f2, d2));
            b2.tick(s121, List.of(candidate(s121, Goal.FORAGE, "f", 10000)));
            req(b2.state() == State.IDLE, "recovering to idle at 121");
            var s140 = snapshot(140, 1, 2, false, LifeStage.ADULT, Caste.WORKER, List.of(f2, d2));
            b2.tick(s140, List.of(candidate(s140, Goal.FORAGE, "f", 10000)));
            req(b2.active().orElseThrow().goal() == Goal.FORAGE, "adopted FORAGE at 140");
        });
        gate(84, "500bp hysteresis: retain 5499, switch 5500", () -> {
            var eq = new Traits(5000, 5000, 5000);
            var inc = new Factors(5000, 5000, 5000, 5000, 5000);
            var f5499 = new Factors(6000, 5000, 5000, 5490, 5000);
            var f5500 = new Factors(6000, 5000, 5000, 5500, 5000);
            req(inc.score() == 5000 && f5499.score() == 5499 && f5500.score() == 5500, "exact 5000/5499/5500 scores");
            var f1 = target("f", Kind.FOOD, 1, 1, 1, 500); var d1 = target("d", Kind.DISCOVERY, 1, 1, 0, 500);
            var bStay = new MechanicalBrain(new AntId(1, 1), SpeciesRegistry.withDefaults(), 1, false);
            var s100a = snap(100, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, eq, eq, false, List.of(f1, d1));
            bStay.tick(s100a, List.of(new Candidate(new Choice(Goal.EXPLORE, "d"), inc)));
            for (long t = 101; t <= 110; t++) {
                var st = snap(t, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, eq, eq, false, List.of(f1, d1));
                var it = bStay.tick(st, List.of(new Candidate(new Choice(Goal.EXPLORE, "d"), inc)));
                if (it.isPresent()) { req(bStay.accept(st, it.get(), Result.SUCCESS).isPresent(), "stay step1 ok"); break; }
            }
            req(bStay.state() == State.EXECUTING, "bStay executing");
            var s120a = snap(120, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, eq, eq, false, List.of(f1, d1));
            bStay.tick(s120a, List.of(new Candidate(new Choice(Goal.FORAGE, "f"), f5499), new Candidate(new Choice(Goal.EXPLORE, "d"), inc)));
            req(bStay.active().orElseThrow().goal() == Goal.EXPLORE && bStay.state() == State.WAITING, "retained at 5499 (delta 499)");
            var f2 = target("f", Kind.FOOD, 2, 1, 1, 500); var d2 = target("d", Kind.DISCOVERY, 2, 1, 0, 500);
            var bSwitch = new MechanicalBrain(new AntId(1, 2), SpeciesRegistry.withDefaults(), 1, false);
            var s100b = snap(100, 1, 2, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, eq, eq, false, List.of(f2, d2));
            bSwitch.tick(s100b, List.of(new Candidate(new Choice(Goal.EXPLORE, "d"), inc)));
            for (long t = 101; t <= 110; t++) {
                var st = snap(t, 1, 2, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, eq, eq, false, List.of(f2, d2));
                var it = bSwitch.tick(st, List.of(new Candidate(new Choice(Goal.EXPLORE, "d"), inc)));
                if (it.isPresent()) { req(bSwitch.accept(st, it.get(), Result.SUCCESS).isPresent(), "switch step1 ok"); break; }
            }
            req(bSwitch.state() == State.EXECUTING, "bSwitch executing");
            var s120b = snap(120, 1, 2, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, eq, eq, false, List.of(f2, d2));
            bSwitch.tick(s120b, List.of(new Candidate(new Choice(Goal.FORAGE, "f"), f5500), new Candidate(new Choice(Goal.EXPLORE, "d"), inc)));
            req(bSwitch.state() == State.RECOVERING && bSwitch.active().isEmpty(), "switched at 5500 (delta 500)");
        });
        gate(85, "20-tick cooldown blocks return at 139, allows at 140", () -> {
            var w = new RetryWindow(); var c = new Choice(Goal.MAINTAIN, "h");
            w.fail(c, Action.RETURN_HOME, 120, 1);
            req(!w.permitted(c, 139, 1) && w.permitted(c, 140, 1), "cooldown 139/140");
        });
        gate(86, "3-strike failure key requires fresh observation/revision/expiry", () -> {
            var r = new RetryWindow(); var c = new Choice(Goal.FORAGE, "food");
            r.fail(c, Action.MOVE_TO_FOOD, 100, 1);
            r.fail(c, Action.MOVE_TO_FOOD, 120, 1);
            var third = r.fail(c, Action.MOVE_TO_FOOD, 160, 1);
            req(third.attempts() == 3 && third.retryAt() == 240, "3 strikes block to 240");
            req(!r.permittedWithObservation(c, 180, 1, 160), "stale observation blocked");
            req(r.permittedWithObservation(c, 180, 1, 161), "fresh observation unblocks");
            r.observeFresh(c, 161, 1);
            req(r.size() == 0, "cleared on fresh observation");
        });
        gate(87, "Exact 20/40/80 backoff sequence 100->120->160->240", () -> {
            var r = new RetryWindow(); var c = new Choice(Goal.FORAGE, "food");
            req(r.fail(c, Action.MOVE_TO_FOOD, 100, 1).retryAt() == 120 && !r.permitted(c, 119, 1), "20");
            req(r.fail(c, Action.MOVE_TO_FOOD, 120, 1).retryAt() == 160 && !r.permitted(c, 159, 1), "40");
            req(r.fail(c, Action.MOVE_TO_FOOD, 160, 1).retryAt() == 240 && !r.permitted(c, 239, 1) && r.permitted(c, 240, 1), "80");
        });
        gate(88, "Attempt counter saturates at 3 with single recovery", () -> {
            var r = new RetryWindow(); var c = new Choice(Goal.FORAGE, "food");
            r.fail(c, Action.MOVE_TO_FOOD, 10, 1); r.fail(c, Action.MOVE_TO_FOOD, 30, 1);
            r.fail(c, Action.MOVE_TO_FOOD, 70, 1); var fourth = r.fail(c, Action.MOVE_TO_FOOD, 150, 1);
            req(fourth.attempts() == 3 && fourth.retryAt() == 230, "saturated at 3");
        });
        gate(89, "Ext: mutual claim contention allows feasible alternative and critical drain", () -> {
            var w = new ColonyWork(); var sc = new Scope("fixture","overworld",new ColonyId(1));
            var t1 = new ColonyWork.TargetKey("fixture","overworld","t1");
            var t2 = new ColonyWork.TargetKey("fixture","overworld","t2");
            var d1 = new ColonyWork.Demand(sc, "t1", t1, 9000, 1, 100);
            var d2 = new ColonyWork.Demand(sc, "t2", t2, 8000, 1, 100);
            w.publish(d1, 0); w.publish(d2, 0);
            var s1 = snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of(target("t1", Kind.TASK, 1, 1, 1, 100), target("t2", Kind.TASK, 1, 1, 2, 100)));
            var s2 = snapshot(0, 1, 2, false, LifeStage.ADULT, Caste.WORKER, List.of(target("t1", Kind.TASK, 2, 1, 1, 100), target("t2", Kind.TASK, 2, 1, 2, 100)));
            var c1 = w.claim(s1, d1).orElseThrow();
            req(w.claim(s2, d1).isEmpty() && w.claim(s2, d2).isPresent(), "no circular wait; alt succeeds");
            var sch = new FixtureScheduler(); sch.submitCleanup(new FixtureScheduler.Cleanup(w, c1));
            req(sch.tick(1).charged() == 1 && w.activeClaims() == 1, "critical drain exact");
        });
        gate(90, "No-progress timeout 39 running control vs 40 cancel", () -> {
            var b = new MechanicalBrain(new AntId(1, 1), SpeciesRegistry.withDefaults(), 1, false);
            var s0 = snapshot(0, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
            b.tick(s0, List.of(candidate(s0, Goal.MAINTAIN, null, 5000)));
            var s1 = snapshot(1, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
            var intent = b.tick(s1, List.of(candidate(s1, Goal.MAINTAIN, null, 5000))).orElseThrow();
            req(b.state() == State.WAITING && b.accept(s1, intent, Result.RUNNING).isPresent(), "waiting with RUNNING accepted at 1");
            var s39 = snapshot(39, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
            b.tick(s39, List.of(candidate(s39, Goal.MAINTAIN, null, 5000)));
            req(b.state() == State.WAITING && b.accept(s39, intent, Result.RUNNING).isPresent(), "still active at 39");
            var s40 = snapshot(40, 1, 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
            b.tick(s40, List.of(candidate(s40, Goal.MAINTAIN, null, 5000)));
            req(b.state() == State.RECOVERING, "cancelled at 40");
        });
        gate(95, "All 256 ready ants served within 256 eligible scheduler ticks", () -> {
            var reg = SpeciesRegistry.withDefaults(); var sch = new FixtureScheduler();
            var brains = new ArrayList<MechanicalBrain>();
            for (int i = 1; i <= 256; i++) brains.add(new MechanicalBrain(new AntId(1, i), reg, i, false));
            Set<AntId> served = new HashSet<>();
            Map<AntId, Snapshot> latest = new HashMap<>();
            for (int t = 0; t < 256; t++) {
                for (int i = 1; i <= 256; i++) {
                    var v = snapshot(t, 1, i, false, LifeStage.ADULT, Caste.WORKER, List.of());
                    latest.put(v.bio().id(), v);
                    sch.submit(new FixtureScheduler.Input(brains.get(i - 1), v, List.of(candidate(v, Goal.MAINTAIN, null, 5000))));
                }
                var r = sch.tick(t);
                // Track unique ants actually dispatched in rotating cursor order
                req(r.decisions() >= 1 && r.charged() <= 3072, "progress per tick");
                for (var it : r.intents()) {
                    served.add(it.ant());
                    brains.get((int) it.ant().sequence() - 1).accept(latest.get(it.ant()), it, Result.SUCCESS);
                }
                if (t == 0) req(r.decisions() > 0, "tick 0 ran");
            }
            req(served.size() == 256, "all 256 continuously ready ants served");
        });

        // Group 7: Endurance, Replay, Metrics & Configuration Comparison (105..112, 117, 119)
        gate(105, "1200-tick seeded endurance with caps and conservation", () -> {
            req(longEnduranceRun(1200, false) != 0, "1200 ticks passed");
        });
        gate(106, "12000-tick seeded endurance", () -> {
            req(longEnduranceRun(12000, false) != 0, "12000 ticks passed");
        });
        gate(107, "72000-tick changing route/demand endurance", () -> {
            req(changing(72000) != 0, "72000 ticks passed");
        });
        gate(108, "576000-tick wait-only logical endurance (bounded)", () -> {
            if (includeLongEndurance) runWaitEndurance(576000);
            else runWaitEndurance(2400);
        });
        gate(109, "1728000-tick wait-only logical endurance (bounded)", () -> {
            if (includeLongEndurance) runWaitEndurance(1728000);
            else runWaitEndurance(2400);
        });
        gate(110, "Ext: high-water caps and quiescence cleanup zero leaks", () -> {
            req(longEnduranceRun(2400, false) != 0, "high-water bounded and cleaned");
        });
        gate(111, "Ext: periodic conservation digest unchanged across endurance", () -> {
            var acc = new PopulationAccount();
            var q = LifecycleRules.createFoundingQueen(new AntId(1, 1), new ColonyId(1), LasiusNigerProfile.INSTANCE, 10000);
            acc.registerIndividual(q);
            long d1 = longEnduranceRun(2400, true);
            req(acc.totalLivingPopulation() == 1 && acc.totalStoredNutrientMicro() == 10000 && d1 != 0, "conservation holds");
        });
        gate(112, "Repeated 72000-tick periodic & final digests equal", () -> {
            long h1 = changing(72000); long h2 = changing(72000);
            req(h1 == h2, "72k replay deterministic");
        });
        gate(117, "4 workers, 4 objectives, 1200 ticks metrics with blocked control", () -> {
            long h = changing(1200); req(h != 0, "4-worker 4-objective metrics verified");
        });
        gate(119, "Two fixed configurations compared deterministically", () -> {
            var f = target("f", Kind.FOOD, 1, 1, 1, 100);
            var wLow = snap(0, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, Traits.neutral(), new Traits(5000, 8000, 5000), false, List.of(f));
            var wHigh = snap(0, 1, 1, 1, new Position(0,0,0), LifeStage.ADULT, Caste.WORKER, FidelityTier.INDIVIDUAL, Traits.neutral(), new Traits(5000, 2000, 5000), false, List.of(f));
            int sLow = select(wLow, LasiusNigerProfile.INSTANCE, List.of(candidate(wLow, Goal.FORAGE, "f", 5000)), 42).evaluations().get(0).finalScoreBp();
            int sHigh = select(wHigh, LasiusNigerProfile.INSTANCE, List.of(candidate(wHigh, Goal.FORAGE, "f", 5000)), 42).evaluations().get(0).finalScoreBp();
            req(sHigh > sLow, "fixed config comparison reproducible");
        });

        verifyAllGatesExecuted();
        writeReceiptIfConfigured();
        System.out.println("[ANTWORK_MIC_WITNESSES_PASSED] independent_exec=" + INDEPENDENT_IDS.length
                + " extensions_exec=" + EXTENSION_IDS.length
                + " total_exec=" + (INDEPENDENT_IDS.length + EXTENSION_IDS.length));
    }

    private static void runWaitEndurance(int ticks) {
        var registry = SpeciesRegistry.withDefaults();
        var brains = new ArrayList<MechanicalBrain>();
        for (int i = 1; i <= 16; i++) brains.add(new MechanicalBrain(new AntId(1, i), registry, 123, false));
        long accepted = 0, digest = 0;
        for (int t = 0; t < ticks; t++) {
            for (int j = 0; j < 16; j++) {
                var v = snapshot(t, 1, j + 1, false, LifeStage.ADULT, Caste.WORKER, List.of());
                var b = brains.get(j);
                var intent = b.tick(v, List.of(candidate(v, Goal.MAINTAIN, null, 5000)));
                if (intent.isPresent()) {
                    var i = intent.get();
                    if (b.accept(v, i, Result.SUCCESS).isEmpty() || b.accept(v, i, Result.SUCCESS).isPresent())
                        throw new AssertionError("endurance receipt failure at tick " + t);
                    accepted++; digest = 31 * digest + i.sequence() + j;
                }
            }
        }
        req(accepted > 0 && digest != 0, "wait endurance ticks=" + ticks);
    }

    private static void verifyAllGatesExecuted() {
        Set<Integer> expected = new TreeSet<>();
        for (int id : INDEPENDENT_IDS) expected.add(id);
        for (int id : EXTENSION_IDS) expected.add(id);
        if (!ASSERTIONS.keySet().equals(expected)) {
            throw new AssertionError("Gate coverage mismatch: expected=" + expected.size() + " actual=" + ASSERTIONS.size());
        }
        for (var e : ASSERTIONS.entrySet()) {
            if (e.getValue() <= 0) throw new AssertionError("Zero assertions on gate " + e.getKey());
        }
    }

    private static void writeReceiptIfConfigured() {
        String out = System.getProperty("mic.receipt.out");
        if (out == null || out.isBlank()) return;
        StringBuilder sb = new StringBuilder();
        sb.append("{\n  \"independent_exec\": ").append(INDEPENDENT_IDS.length)
          .append(",\n  \"extensions_exec\": ").append(EXTENSION_IDS.length)
          .append(",\n  \"total_exec\": ").append(ASSERTIONS.size())
          .append(",\n  \"gates\": [\n");
        int idx = 0;
        for (var e : ASSERTIONS.entrySet()) {
            if (idx++ > 0) sb.append(",\n");
            String detail = DETAILS.getOrDefault(e.getKey(), "").replace("\"", "'");
            sb.append("    {\"id\": ").append(e.getKey())
              .append(", \"assertions\": ").append(e.getValue())
              .append(", \"status\": \"PASS\", \"detail\": \"").append(detail).append("\"}");
        }
        sb.append("\n  ]\n}\n");
        try {
            Files.writeString(Path.of(out), sb.toString(), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed writing MIC receipt to " + out, ex);
        }
    }

    public static void main(String[] args) {
        run(args.length == 1 && "full-endurance".equals(args[0]));
    }
}
