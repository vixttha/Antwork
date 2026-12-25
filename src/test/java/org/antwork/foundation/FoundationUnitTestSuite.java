package org.antwork.foundation;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import org.antwork.core.biology.AntBiologicalState;
import org.antwork.core.biology.ColonyMaturityStage;
import org.antwork.core.biology.DeathCause;
import org.antwork.core.biology.LifeStage;
import org.antwork.core.biology.LifecycleRules;
import org.antwork.core.decision.DecisionCandidate;
import org.antwork.core.decision.DecisionTrace;
import org.antwork.core.decision.MechanicalDecisionEngine;
import org.antwork.core.governance.FoundationManifest;
import org.antwork.core.governance.LawId;
import org.antwork.core.governance.ObligationTrace;
import org.antwork.core.identity.AntId;
import org.antwork.core.identity.ColonyId;
import org.antwork.core.identity.ExclusiveReservationTable;
import org.antwork.core.identity.IdempotentLedger;
import org.antwork.core.identity.TransactionId;
import org.antwork.core.pheromone.CellPos;
import org.antwork.core.pheromone.PheromoneChannel;
import org.antwork.core.pheromone.SparsePheromoneField;
import org.antwork.core.simulation.DeterministicRng;
import org.antwork.core.simulation.FidelityTier;
import org.antwork.core.simulation.PopulationAccount;
import org.antwork.core.simulation.TickBudgetScheduler;
import org.antwork.core.species.BiogeographicRegion;
import org.antwork.core.species.Caste;
import org.antwork.core.species.FoundingMode;
import org.antwork.core.species.LasiusNigerProfile;
import org.antwork.core.species.SpeciesRegistry;

/** Zero-dependency deterministic unit test suite for AntWork v0.0.2 foundation. */
public final class FoundationUnitTestSuite {
    private static int passed = 0;

    private FoundationUnitTestSuite() {}

    public static void main(String[] args) {
        run("testGovernanceManifestAndTraceabilityAnnotations", FoundationUnitTestSuite::testGovernanceManifestAndTraceabilityAnnotations);
        run("testDeterministicRngReproducibilityAndSensitivity", FoundationUnitTestSuite::testDeterministicRngReproducibilityAndSensitivity);
        run("testIdempotentLedgerRejectsDuplicatesAndStaleRevisions", FoundationUnitTestSuite::testIdempotentLedgerRejectsDuplicatesAndStaleRevisions);
        run("testExclusiveReservationPreventsDoubleClaimAndExpiresLeases", FoundationUnitTestSuite::testExclusiveReservationPreventsDoubleClaimAndExpiresLeases);
        run("testTickBudgetSchedulerPreservesCriticalAndDegradesOptional", FoundationUnitTestSuite::testTickBudgetSchedulerPreservesCriticalAndDegradesOptional);
        run("testPopulationAccountConservesPopulationAndNutrientsAcrossFidelity", FoundationUnitTestSuite::testPopulationAccountConservesPopulationAndNutrientsAcrossFidelity);
        run("testMechanicalDecisionEngineGatesUtilityAndDeterministicTieBreak", FoundationUnitTestSuite::testMechanicalDecisionEngineGatesUtilityAndDeterministicTieBreak);
        run("testSparsePheromoneThresholdCrowdingDecayAndCapacityBound", FoundationUnitTestSuite::testSparsePheromoneThresholdCrowdingDecayAndCapacityBound);
        run("testSpeciesRegistryAndLasiusNigerRejectsSoldierAndUnknownBehavior", FoundationUnitTestSuite::testSpeciesRegistryAndLasiusNigerRejectsSoldierAndUnknownBehavior);
        run("testClaustralFoundingConservesNutrientsAndRequiresNoExternalFood", FoundationUnitTestSuite::testClaustralFoundingConservesNutrientsAndRequiresNoExternalFood);
        run("testTemperatureDependentDevelopmentAndLarvalDiapause", FoundationUnitTestSuite::testTemperatureDependentDevelopmentAndLarvalDiapause);
        run("testPermanentDeathIsIrreversible", FoundationUnitTestSuite::testPermanentDeathIsIrreversible);
        run("testPheromoneExtremeArithmetic", FoundationUnitTestSuite::testPheromoneExtremeArithmetic);
        run("testWorkloadBounds", FoundationUnitTestSuite::testWorkloadBounds);
        run("testLedgerFailureAndReentry", FoundationUnitTestSuite::testLedgerFailureAndReentry);
        run("testCriticalFailureAndReentry", FoundationUnitTestSuite::testCriticalFailureAndReentry);
        run("testPopulationRejectsOverflow", FoundationUnitTestSuite::testPopulationRejectsOverflow);
        run("testLifecycleExtremeAndDuplicateIdentity", FoundationUnitTestSuite::testLifecycleExtremeAndDuplicateIdentity);
        run("testFidelityWrongIdentity", FoundationUnitTestSuite::testFidelityWrongIdentity);
        run("testOptionalQueueLimit", () -> assertThrows(IllegalArgumentException.class,
                () -> new TickBudgetScheduler(TickBudgetScheduler.MAX_OPTIONAL_QUEUE + 1), "optional queue bound"));
        run("testColonyIdentityDirectRejection", FoundationUnitTestSuite::testColonyIdentityDirectRejection);
        run("testColonyIdentityFoundingRejection", FoundationUnitTestSuite::testColonyIdentityFoundingRejection);
        run("testColonyIdentityBroodRejection", FoundationUnitTestSuite::testColonyIdentityBroodRejection);
        run("testColonyIdentityRegistrationRejection", FoundationUnitTestSuite::testColonyIdentityRegistrationRejection);
        run("testColonyIdentityFidelityIsolation", FoundationUnitTestSuite::testColonyIdentityFidelityIsolation);
        runHardeningMatrix();
        if (passed != 185) throw new AssertionError("Expected 185 unit scenarios, got " + passed);
        System.out.println("[ANTWORK_V002_UNIT_TESTS_PASSED] total=" + passed);
    }

    private static void testPheromoneExtremeArithmetic() {
        SparsePheromoneField field = new SparsePheromoneField(1, Integer.MAX_VALUE);
        CellPos pos = new CellPos(0, 64, 0);
        assertEquals(10_000, field.depositRecruitment(PheromoneChannel.FORAGING_TRAIL, pos, Integer.MAX_VALUE, 10_000, 0, 0), "large deposit saturates without overflow");
        assertEquals(10_000, field.sample(PheromoneChannel.FORAGING_TRAIL, pos), "bounded intensity");
    }

    private static void testWorkloadBounds() {
        TickBudgetScheduler scheduler = new TickBudgetScheduler(0);
        for (int i = 0; i < TickBudgetScheduler.MAX_CRITICAL_QUEUE; i++) scheduler.enqueueCritical("task", () -> {});
        assertThrows(IllegalStateException.class, () -> scheduler.enqueueCritical("overflow", () -> {}), "critical admission bounded");
        assertEquals(TickBudgetScheduler.MAX_CRITICAL_QUEUE, scheduler.pendingCriticalCount(), "accepted tasks retained");
        MechanicalDecisionEngine engine = new MechanicalDecisionEngine();
        DecisionCandidate<String, Integer> candidate = new DecisionCandidate<>("A", 0, x -> true, x -> 1);
        assertThrows(IllegalArgumentException.class, () -> engine.select(1L, 1, java.util.Collections.nCopies(MechanicalDecisionEngine.MAX_CANDIDATES + 1, candidate), DeterministicRng.forContext(1L, 1L, 1L, 1L), 0), "candidate bound");
    }

    private static void testLedgerFailureAndReentry() {
        IdempotentLedger ledger = new IdempotentLedger(16);
        AtomicInteger effect = new AtomicInteger();
        assertThrows(IllegalStateException.class, () -> ledger.apply(new TransactionId("bad", 0), 0, () -> {
            effect.incrementAndGet();
            ledger.apply(new TransactionId("nested", 0), 0, effect::incrementAndGet);
        }), "reentry rejected");
        assertTrue(ledger.isFailed(), "failed mutation poisons ledger");
        assertEquals(0L, ledger.currentRevision(), "no revision committed");
        assertThrows(IllegalStateException.class, () -> ledger.apply(new TransactionId("next", 0), 0, effect::incrementAndGet), "failed ledger blocks retry");
        assertEquals(1, effect.get(), "partial effect not repeated");
    }

    private static void testCriticalFailureAndReentry() {
        TickBudgetScheduler scheduler = new TickBudgetScheduler(2);
        AtomicInteger calls = new AtomicInteger();
        scheduler.enqueueCritical("failed", () -> {
            calls.incrementAndGet();
            scheduler.runTick(1L, 1);
        });
        scheduler.enqueueCritical("later", calls::incrementAndGet);
        assertThrows(IllegalStateException.class, () -> scheduler.runTick(1L, 2), "reentrant task fails");
        assertTrue(scheduler.isFailed(), "scheduler fail-stops");
        assertEquals(2, scheduler.pendingCriticalCount(), "failed and later tasks retained");
        assertThrows(IllegalStateException.class, () -> scheduler.runTick(2L, 2), "no unsafe retry");
        assertEquals(1, calls.get(), "no duplicated or later effects");
    }

    private static AntBiologicalState matrixAnt(long id, long colony, long nutrient, int progress, boolean diapause) {
        return new AntBiologicalState(new AntId(colony, id), new ColonyId(colony), LasiusNigerProfile.ID,
                Caste.WORKER, LifeStage.LARVA, progress, diapause, nutrient, 123,
                ColonyMaturityStage.ESTABLISHED_LATER, null);
    }

    private static void testPopulationRejectsOverflow() {
        PopulationAccount account = new PopulationAccount();
        account.registerIndividual(matrixAnt(1, 1, Long.MAX_VALUE, 1, false));
        assertThrows(ArithmeticException.class, () -> account.registerIndividual(matrixAnt(2, 1, 1, 1, false)), "overflow rejected");
        assertEquals(1, account.totalLivingPopulation(), "no partial insertion");
        assertEquals(Long.MAX_VALUE, account.totalStoredNutrientMicro(), "total intact");
    }

    private static void testLifecycleExtremeAndDuplicateIdentity() {
        AntBiologicalState queen = LifecycleRules.createFoundingQueen(new AntId(1, 1), new ColonyId(1), LasiusNigerProfile.INSTANCE, 10_000);
        assertThrows(IllegalArgumentException.class, () -> LifecycleRules.layClaustralEgg(queen, queen.id(), Caste.WORKER, LasiusNigerProfile.INSTANCE), "duplicate egg id");
        AntBiologicalState larva = matrixAnt(2, 1, 1, 9_999, false);
        assertEquals(LifeStage.PUPA, LifecycleRules.stepDevelopment(larva, LasiusNigerProfile.INSTANCE, Integer.MAX_VALUE, Integer.MAX_VALUE).stage(), "no arithmetic wrap or stage skip");
    }

    private static void testFidelityWrongIdentity() {
        PopulationAccount account = new PopulationAccount();
        AntBiologicalState ant = matrixAnt(1, 1, 9, 1234, true);
        account.registerIndividual(ant);
        var key = account.demoteToCohort(ant.id());
        assertThrows(IllegalArgumentException.class, () -> account.registerIndividual(ant), "dormant duplicate");
        assertThrows(IllegalArgumentException.class, () -> account.promoteToIndividual(key, new AntId(1, 2), ant.colonyId(), ant.originStage()), "fabricated identity");
        assertThrows(IllegalArgumentException.class, () -> account.promoteToIndividual(key, ant.id(), new ColonyId(2), ant.originStage()), "wrong colony");
        assertThrows(IllegalArgumentException.class, () -> account.promoteToIndividual(key, ant.id(), ant.colonyId(), ColonyMaturityStage.FOUNDING_EARLY), "wrong origin");
        assertEquals(ant, account.promoteToIndividual(key, ant.id(), ant.colonyId(), ant.originStage()), "exact state restored after rejections");
    }

    private static AntBiologicalState crossColonyAnt() {
        return new AntBiologicalState(new AntId(1, 2), new ColonyId(2),
                LasiusNigerProfile.ID, Caste.WORKER, LifeStage.LARVA, 0, false, 5, 0,
                ColonyMaturityStage.FOUNDING_EARLY, null);
    }

    private static void testColonyIdentityDirectRejection() {
        assertThrows(IllegalArgumentException.class, FoundationUnitTestSuite::crossColonyAnt,
                "direct mismatched colony identity");
        assertEquals(1L, matrixAnt(2, 1, 5, 0, false).id().colonyValue(), "matching identity accepted");
    }

    private static void testColonyIdentityFoundingRejection() {
        assertThrows(IllegalArgumentException.class,
                () -> LifecycleRules.createFoundingQueen(new AntId(1, 1), new ColonyId(2),
                        LasiusNigerProfile.INSTANCE, 10_000), "foreign founding queen identity");
        var queen = LifecycleRules.createFoundingQueen(new AntId(2, 1), new ColonyId(2),
                LasiusNigerProfile.INSTANCE, 10_000);
        assertEquals(queen.colonyId().value(), queen.id().colonyValue(), "valid founding identity");
    }

    private static void testColonyIdentityBroodRejection() {
        var queen = LifecycleRules.createFoundingQueen(new AntId(1, 1), new ColonyId(1),
                LasiusNigerProfile.INSTANCE, 10_000);
        assertThrows(IllegalArgumentException.class,
                () -> LifecycleRules.layClaustralEgg(queen, new AntId(2, 2), Caste.WORKER,
                        LasiusNigerProfile.INSTANCE), "foreign egg identity");
        assertEquals(10_000L, queen.storedNutrientMicro(), "rejected spawn leaves reserve unchanged");
        var spawn = LifecycleRules.layClaustralEgg(queen, new AntId(1, 2), Caste.WORKER, LasiusNigerProfile.INSTANCE);
        assertEquals(1L, spawn.egg().id().colonyValue(), "valid egg identity");
        assertEquals(10_000L, spawn.updatedQueen().storedNutrientMicro() + spawn.egg().storedNutrientMicro(),
                "valid spawn conserves nutrients");
    }

    private static void testColonyIdentityRegistrationRejection() {
        var account = new PopulationAccount();
        var valid = matrixAnt(2, 1, 7, 0, false);
        account.registerIndividual(valid);
        assertThrows(IllegalArgumentException.class, () -> account.registerIndividual(crossColonyAnt()),
                "mismatch cannot enter account");
        assertEquals(1, account.totalLivingPopulation(), "population unchanged");
        assertEquals(7L, account.totalStoredNutrientMicro(), "nutrients unchanged");
    }

    private static void testColonyIdentityFidelityIsolation() {
        var account = new PopulationAccount();
        var first = matrixAnt(2, 1, 7, 0, false);
        var second = matrixAnt(2, 2, 11, 0, false);
        account.registerIndividual(first);
        account.registerIndividual(second);
        var firstKey = account.demoteToCohort(first.id());
        var secondKey = account.demoteToCohort(second.id());
        assertTrue(!firstKey.equals(secondKey), "same local sequence remains scoped");
        assertThrows(IllegalArgumentException.class, () -> account.promoteToIndividual(firstKey,
                second.id(), second.colonyId(), second.originStage()), "cross-cohort identity rejected");
        assertThrows(IllegalArgumentException.class, () -> account.promoteToIndividual(firstKey,
                first.id(), second.colonyId(), first.originStage()), "cross-colony promotion rejected");
        assertEquals(2, account.cohortPopulation(), "rejections retain both dormant ants");
        assertEquals(18L, account.totalStoredNutrientMicro(), "rejections conserve resources");
        assertEquals(first, account.promoteToIndividual(firstKey, first.id(), first.colonyId(), first.originStage()),
                "first exact state restored");
        assertEquals(second, account.promoteToIndividual(secondKey, second.id(), second.colonyId(), second.originStage()),
                "second exact state restored");
    }

    // Four independent 5 x 8 boundary matrices (160 distinct named scenarios).
    private static void runHardeningMatrix() {
        for (int a = 0; a < 5; a++) for (int b = 0; b < 8; b++) {
            final int x = a, y = b;
            run("ledger-eviction-" + x + "-" + y, () -> {
                int capacity = 16 + x;
                IdempotentLedger ledger = new IdempotentLedger(capacity);
                TransactionId first = new TransactionId("original", 0);
                AtomicInteger effects = new AtomicInteger();
                assertEquals(IdempotentLedger.Outcome.APPLIED, ledger.apply(first, 0, effects::incrementAndGet), "initial");
                for (int i = 1; i <= capacity + y; i++) {
                    assertEquals(IdempotentLedger.Outcome.APPLIED, ledger.apply(new TransactionId("next", i), i, effects::incrementAndGet), "advance");
                }
                long rev = ledger.currentRevision();
                assertEquals(IdempotentLedger.Outcome.STALE_REVISION_REJECTED, ledger.apply(first, rev, effects::incrementAndGet), "evicted replay with current revision");
                assertEquals((int) rev, effects.get(), "no effect");
                assertEquals(capacity, ledger.retainedTransactionCount(), "bounded retention");
            });
            run("fidelity-roundtrip-" + x + "-" + y, () -> {
                PopulationAccount account = new PopulationAccount();
                AntBiologicalState a1 = matrixAnt(1, 1, x * 100L, y * 1000, y % 2 == 0);
                AntBiologicalState a2 = matrixAnt(2, 2, y * 123L, x * 1000, false);
                account.registerIndividual(a1); account.registerIndividual(a2);
                var key = account.demoteToCohort(a1.id()); var key2 = account.demoteToCohort(a2.id());
                assertTrue(!key.equals(key2), "cohorts scoped to colony");
                assertEquals(a2, account.promoteToIndividual(key2, a2.id(), a2.colonyId(), a2.originStage()), "exact second record");
                assertEquals(a1, account.promoteToIndividual(key, a1.id(), a1.colonyId(), a1.originStage()), "exact first record");
                assertEquals(2, account.totalLivingPopulation(), "population");
                assertEquals(a1.storedNutrientMicro() + a2.storedNutrientMicro(), account.totalStoredNutrientMicro(), "nutrients");
            });
            run("pheromone-boundary-" + x + "-" + y, () -> {
                int[] amounts = {1, 9999, 10000, Integer.MAX_VALUE - 1, Integer.MAX_VALUE};
                SparsePheromoneField field = new SparsePheromoneField(1, 8);
                CellPos p = new CellPos(1, 2, 3);
                int expected = (int)Math.min(10000L, (long)amounts[x] * (8-y) / 8);
                assertEquals(expected, field.depositRecruitment(PheromoneChannel.FORAGING_TRAIL, p, amounts[x], 10000, 0, y), "reference crowding");
                assertEquals(expected, field.sample(PheromoneChannel.FORAGING_TRAIL, p), "sample");
                field.stepDecay(Integer.MAX_VALUE);
                assertEquals(0, field.activeEntryCount(), "extreme decay");
            });
            run("scheduler-budget-" + x + "-" + y, () -> {
                TickBudgetScheduler scheduler = new TickBudgetScheduler(y);
                AtomicInteger critical = new AtomicInteger(), optional = new AtomicInteger();
                for (int i = 0; i < x; i++) scheduler.enqueueCritical("c", critical::incrementAndGet);
                for (int i = 0; i < y + 1; i++) scheduler.enqueueOptional("o", optional::incrementAndGet);
                int budget = y + 1;
                var receipt = scheduler.runTick(1, budget);
                int criticalExpected = Math.min(x, budget);
                int optionalExpected = Math.min(y, budget - criticalExpected);
                assertEquals(criticalExpected, critical.get(), "critical priority");
                assertEquals(optionalExpected, optional.get(), "remaining budget");
                assertEquals(x - criticalExpected, scheduler.pendingCriticalCount(), "critical retained");
                assertEquals(y - optionalExpected, receipt.optionalDeferred(), "optional deferred");
                assertEquals(1, receipt.optionalDropped(), "overflow counted");
            });
        }
    }

    private static void run(String name, Runnable test) {
        test.run();
        passed++;
        System.out.println("[UNIT_PASS] " + name);
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(message + " | expected=" + expected + " actual=" + actual);
        }
    }

    private static void assertThrows(Class<? extends Throwable> type, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                return;
            }
            throw new AssertionError(message + " | wrong exception: " + t, t);
        }
        throw new AssertionError(message + " | expected " + type.getSimpleName() + " to be thrown");
    }

    private static void testGovernanceManifestAndTraceabilityAnnotations() {
        assertEquals("antwork", FoundationManifest.MOD_ID, "mod id");
        assertEquals("0.0.2", FoundationManifest.FOUNDATION_VERSION, "foundation version");
        assertEquals(LawId.LAW_001_EVERYTHING_IS_MECHANICAL, FoundationManifest.GOVERNING_LAW, "law");
        assertEquals(10, FoundationManifest.ACTIVE_WORK_PACKAGES.size(), "active work package count");

        ObligationTrace manifestTrace = FoundationManifest.class.getAnnotation(ObligationTrace.class);
        assertTrue(manifestTrace != null && "WP-01".equals(manifestTrace.workPackage()), "manifest WP-01 trace");
        ObligationTrace decisionTrace = MechanicalDecisionEngine.class.getAnnotation(ObligationTrace.class);
        assertTrue(decisionTrace != null && "AM-MBA-001".equals(decisionTrace.architecture()), "decision AM-MBA-001 trace");
        ObligationTrace pheromoneTrace = SparsePheromoneField.class.getAnnotation(ObligationTrace.class);
        assertTrue(pheromoneTrace != null && "WP-05".equals(pheromoneTrace.workPackage()), "pheromone WP-05 trace");
        ObligationTrace speciesTrace = LasiusNigerProfile.class.getAnnotation(ObligationTrace.class);
        assertTrue(speciesTrace != null && "WP-10".equals(speciesTrace.workPackage()), "species WP-10 trace");
    }

    private static void testDeterministicRngReproducibilityAndSensitivity() {
        DeterministicRng a = DeterministicRng.forContext(42L, 1L, 9L, 100L);
        DeterministicRng b = DeterministicRng.forContext(42L, 1L, 9L, 100L);
        DeterministicRng c = DeterministicRng.forContext(42L, 1L, 9L, 101L);

        boolean anyDiff = false;
        for (int i = 0; i < 32; i++) {
            long va = a.nextLong();
            long vb = b.nextLong();
            long vc = c.nextLong();
            assertEquals(va, vb, "identical context must reproduce sequence at step " + i);
            if (va != vc) {
                anyDiff = true;
            }
            int bp = a.nextBasisPoints();
            assertTrue(bp >= 0 && bp <= 10_000, "basis points out of bounds: " + bp);
            assertEquals(bp, b.nextBasisPoints(), "basis points must reproduce");
        }
        assertTrue(anyDiff, "different tick must produce distinct sequence");
    }

    private static void testIdempotentLedgerRejectsDuplicatesAndStaleRevisions() {
        IdempotentLedger ledger = new IdempotentLedger(16);
        AtomicInteger counter = new AtomicInteger(0);

        TransactionId tx1 = new TransactionId("tx-001", 0L);
        assertEquals(IdempotentLedger.Outcome.APPLIED, ledger.apply(tx1, 0L, counter::incrementAndGet), "first apply");
        assertEquals(1, counter.get(), "mutation ran once");
        assertEquals(1L, ledger.currentRevision(), "revision incremented");

        assertEquals(IdempotentLedger.Outcome.DUPLICATE_REJECTED, ledger.apply(tx1, 1L, counter::incrementAndGet), "duplicate rejected");
        assertEquals(1, counter.get(), "duplicate must not mutate");

        TransactionId tx2 = new TransactionId("tx-002", 1L);
        assertEquals(IdempotentLedger.Outcome.STALE_REVISION_REJECTED, ledger.apply(tx2, 0L, counter::incrementAndGet), "stale rejected");
        assertEquals(1, counter.get(), "stale must not mutate");

        assertEquals(IdempotentLedger.Outcome.APPLIED, ledger.apply(tx2, 1L, counter::incrementAndGet), "valid tx2");
        assertEquals(2, counter.get(), "tx2 mutated");
        assertEquals(2L, ledger.currentRevision(), "revision 2");

        // Eviction bound check: retain at most 16 entries
        for (int i = 3; i <= 25; i++) {
            long rev = ledger.currentRevision();
            assertEquals(IdempotentLedger.Outcome.APPLIED, ledger.apply(new TransactionId("tx-" + i, rev), rev, counter::incrementAndGet), "bounded tx " + i);
        }
        assertTrue(ledger.retainedTransactionCount() <= 16, "retained transactions bounded");
    }

    private static void testExclusiveReservationPreventsDoubleClaimAndExpiresLeases() {
        ExclusiveReservationTable<String> table = new ExclusiveReservationTable<>();
        AntId ant1 = new AntId(1L, 1L);
        AntId ant2 = new AntId(1L, 2L);

        assertTrue(table.tryClaim("food-node-A", ant1, 10L, 5L), "ant1 initial claim");
        assertTrue(!table.tryClaim("food-node-A", ant2, 12L, 5L), "ant2 blocked while lease active");
        assertTrue(table.tryClaim("food-node-A", ant1, 12L, 5L), "ant1 can renew own lease");
        assertTrue(!table.release("food-node-A", ant2), "ant2 cannot release ant1 claim");
        assertEquals(Optional.of(ant1), table.currentHolder("food-node-A", 16L), "ant1 holds at tick 16");

        // Lease renewed at tick 12 with lease 5 -> expires at tick 17
        assertEquals(Optional.empty(), table.currentHolder("food-node-A", 17L), "expired at tick 17");
        assertTrue(table.tryClaim("food-node-A", ant2, 17L, 4L), "ant2 claims after expiry");
        assertEquals(1, table.purgeExpired(25L), "purge expired claims");
        assertEquals(0, table.activeClaimCount(), "no active claims remain");
    }

    private static void testTickBudgetSchedulerPreservesCriticalAndDegradesOptional() {
        TickBudgetScheduler scheduler = new TickBudgetScheduler(2);
        AtomicInteger criticalDone = new AtomicInteger(0);
        AtomicInteger optionalDone = new AtomicInteger(0);

        scheduler.enqueueCritical("crit-1", criticalDone::incrementAndGet);
        scheduler.enqueueCritical("crit-2", criticalDone::incrementAndGet);
        scheduler.enqueueCritical("crit-3", criticalDone::incrementAndGet);
        assertTrue(scheduler.enqueueOptional("opt-1", optionalDone::incrementAndGet), "opt-1 accepted");
        assertTrue(scheduler.enqueueOptional("opt-2", optionalDone::incrementAndGet), "opt-2 accepted");
        assertTrue(!scheduler.enqueueOptional("opt-3", optionalDone::incrementAndGet), "opt-3 dropped at bound");

        TickBudgetScheduler.TickReceipt r1 = scheduler.runTick(1L, 2);
        assertEquals(2, r1.criticalExecuted(), "critical runs first");
        assertEquals(0, r1.optionalExecuted(), "no budget for optional on tick 1");
        assertEquals(2, r1.optionalDeferred(), "optional deferred");
        assertEquals(1, r1.optionalDropped(), "dropped count reported");
        assertEquals(1, scheduler.pendingCriticalCount(), "remaining critical preserved");

        TickBudgetScheduler.TickReceipt r2 = scheduler.runTick(2L, 2);
        assertEquals(1, r2.criticalExecuted(), "final critical finishes");
        assertEquals(1, r2.optionalExecuted(), "remaining budget runs 1 optional");
        assertEquals(1, r2.optionalDeferred(), "1 optional still deferred");
        assertEquals(3, criticalDone.get(), "all critical tasks executed");
        assertEquals(1, optionalDone.get(), "1 optional executed");
        assertEquals(1L, scheduler.droppedOptionalTotal(), "total dropped tracked");
    }

    private static void testPopulationAccountConservesPopulationAndNutrientsAcrossFidelity() {
        assertEquals(4, FidelityTier.values().length, "four fidelity tiers defined");
        PopulationAccount account = new PopulationAccount();
        ColonyId colony = new ColonyId(1L);
        AntId qId = new AntId(1L, 1L);
        AntId w1 = new AntId(1L, 2L);
        AntId w2 = new AntId(1L, 3L);

        AntBiologicalState queen = LifecycleRules.createFoundingQueen(qId, colony, LasiusNigerProfile.INSTANCE, 10_000L);
        LifecycleRules.BroodSpawnResult s1 = LifecycleRules.layClaustralEgg(queen, w1, Caste.WORKER, LasiusNigerProfile.INSTANCE);
        LifecycleRules.BroodSpawnResult s2 = LifecycleRules.layClaustralEgg(s1.updatedQueen(), w2, Caste.WORKER, LasiusNigerProfile.INSTANCE);

        account.registerIndividual(s2.updatedQueen());
        account.registerIndividual(s1.egg());
        account.registerIndividual(s2.egg());

        assertEquals(3, account.totalLivingPopulation(), "initial pop");
        assertEquals(10_000L, account.totalStoredNutrientMicro(), "initial nutrients");

        PopulationAccount.CohortKey key1 = account.demoteToCohort(w1);
        PopulationAccount.CohortKey key2 = account.demoteToCohort(w2);
        assertEquals(key1, key2, "same cohort key");
        assertEquals(1, account.individualCount(), "1 individual remaining");
        assertEquals(2, account.cohortPopulation(), "2 in cohort");
        assertEquals(3, account.totalLivingPopulation(), "pop conserved after demotion");
        assertEquals(10_000L, account.totalStoredNutrientMicro(), "nutrients conserved after demotion");

        AntBiologicalState p1 = account.promoteToIndividual(key1, w1, colony, ColonyMaturityStage.FOUNDING_EARLY);
        assertEquals(2, account.individualCount(), "2 individuals after promotion");
        assertEquals(1, account.cohortPopulation(), "1 left in cohort");
        assertEquals(3, account.totalLivingPopulation(), "pop conserved after promotion");
        assertEquals(10_000L, account.totalStoredNutrientMicro(), "nutrients conserved after promotion");
        assertEquals(2_500L, p1.storedNutrientMicro(), "promoted share matches");

        AntBiologicalState dead = LifecycleRules.killPermanently(p1, DeathCause.STARVATION);
        assertThrows(IllegalArgumentException.class, () -> account.registerIndividual(dead), "dead cannot join account");
    }

    private static void testMechanicalDecisionEngineGatesUtilityAndDeterministicTieBreak() {
        MechanicalDecisionEngine engine = new MechanicalDecisionEngine();
        List<DecisionCandidate<String, Integer>> candidates = List.of(
                new DecisionCandidate<>("FORBIDDEN_HIGH", 0, ctx -> false, ctx -> 10_000),
                new DecisionCandidate<>("FORAGE", 2, ctx -> ctx > 0, ctx -> 7_500),
                new DecisionCandidate<>("BROOD_CARE", 1, ctx -> ctx > 0, ctx -> 7_500)
        );

        DecisionTrace<String> t1 = engine.select(5L, 10, candidates, DeterministicRng.forContext(7L, 2L, 1L, 5L), 0);
        DecisionTrace<String> t2 = engine.select(5L, 10, candidates, DeterministicRng.forContext(7L, 2L, 1L, 5L), 0);
        assertEquals(Optional.of("BROOD_CARE"), t1.selectedAction(), "lower priorityRank wins tie when gate passes");
        assertEquals(t1, t2, "identical seeded inputs produce identical traces");
        assertEquals(3, t1.evaluations().size(), "all candidates traced");
        assertTrue(!t1.evaluations().get(0).gatePassed(), "gated candidate marked false");

        DecisionTrace<String> none = engine.select(6L, 0, candidates, DeterministicRng.forContext(7L, 2L, 1L, 6L), 100);
        assertEquals(Optional.empty(), none.selectedAction(), "no action selected when all gates fail");
    }

    private static void testSparsePheromoneThresholdCrowdingDecayAndCapacityBound() {
        SparsePheromoneField field = new SparsePheromoneField(2, 10);
        CellPos p1 = new CellPos(1, 64, 1);
        CellPos p2 = new CellPos(2, 64, 1);
        CellPos p3 = new CellPos(3, 64, 1);

        // SC-01: below individual threshold deposits 0
        assertEquals(0, field.depositRecruitment(PheromoneChannel.FORAGING_TRAIL, p1, 2_000, 4_000, 5_000, 0), "below threshold");
        // Above threshold, uncrowded
        int d1 = field.depositRecruitment(PheromoneChannel.FORAGING_TRAIL, p1, 2_000, 6_000, 5_000, 0);
        assertEquals(2_000, d1, "full base deposit on empty cell");
        // SC-02: crowding at or above cap suppresses deposit
        assertEquals(0, field.depositRecruitment(PheromoneChannel.FORAGING_TRAIL, p1, 2_000, 9_000, 5_000, 10), "crowding suppresses");
        // SC-02: partial crowding + concentration saturation reduces deposit
        int d2 = field.depositRecruitment(PheromoneChannel.FORAGING_TRAIL, p1, 2_000, 9_000, 5_000, 5);
        assertTrue(d2 > 0 && d2 < 1_000, "saturation and crowding dampen reinforcement: " + d2);

        // Capacity bound = 2
        field.depositRecruitment(PheromoneChannel.FORAGING_TRAIL, p2, 500, 9_000, 1_000, 0);
        assertEquals(2, field.activeEntryCount(), "at maxActiveCells");
        // Weaker deposit dropped
        assertEquals(0, field.depositRecruitment(PheromoneChannel.FORAGING_TRAIL, p3, 200, 9_000, 1_000, 0), "weak new cell dropped");
        assertEquals(2, field.activeEntryCount(), "bound preserved");
        // Stronger deposit evicts weakest (p2)
        int d3 = field.depositRecruitment(PheromoneChannel.FORAGING_TRAIL, p3, 1_500, 9_000, 1_000, 0);
        assertEquals(1_500, d3, "strong deposit replaces weakest");
        assertEquals(0, field.sample(PheromoneChannel.FORAGING_TRAIL, p2), "weakest evicted");
        assertEquals(2, field.activeEntryCount(), "bound still 2");

        // Decay removes entries reaching 0
        int remaining = field.stepDecay(1_600);
        assertEquals(1, remaining, "p3 decayed out, p1 remains");
        assertEquals(0, field.sample(PheromoneChannel.FORAGING_TRAIL, p3), "p3 removed after decay");
        assertEquals(0, field.stepDecay(10_000), "all cleared after heavy decay");
    }

    private static void testSpeciesRegistryAndLasiusNigerRejectsSoldierAndUnknownBehavior() {
        SpeciesRegistry registry = SpeciesRegistry.withDefaults();
        assertTrue(registry.isFrozen(), "default registry is frozen");
        assertThrows(IllegalStateException.class, () -> registry.register(LasiusNigerProfile.INSTANCE), "frozen rejects registration");

        LasiusNigerProfile species = (LasiusNigerProfile) registry.getOrThrow(LasiusNigerProfile.ID);
        assertEquals(BiogeographicRegion.PALEARCTIC, species.nativeRegion(), "SC-10 Palearctic native");
        assertEquals(FoundingMode.CLAUSTRAL_SINGLE_QUEEN, species.primaryFoundingMode(), "claustral founding");
        assertEquals(430, species.expectedLabWorkerLongevityDays(ColonyMaturityStage.FOUNDING_EARLY), "SC-12 early longevity");
        assertEquals(310, species.expectedLabWorkerLongevityDays(ColonyMaturityStage.ESTABLISHED_LATER), "SC-12 later longevity");

        species.validateCaste(Caste.QUEEN);
        species.validateCaste(Caste.WORKER);
        species.validateCaste(Caste.MALE);
        assertThrows(IllegalArgumentException.class, () -> species.validateCaste(Caste.SOLDIER), "SC-05 no natural soldier caste");
        species.validateBehavior("claustral_founding");
        assertThrows(IllegalArgumentException.class, () -> species.validateBehavior("fungus_farming"), "unknown behavior rejected");
    }

    private static void testClaustralFoundingConservesNutrientsAndRequiresNoExternalFood() {
        LasiusNigerProfile species = LasiusNigerProfile.INSTANCE;
        ColonyId colony = new ColonyId(1L);
        AntBiologicalState queen = LifecycleRules.createFoundingQueen(new AntId(1L, 1L), colony, species, 10_000L);

        assertThrows(IllegalArgumentException.class,
                () -> LifecycleRules.layClaustralEgg(queen, new AntId(1L, 2L), Caste.SOLDIER, species),
                "cannot lay unsupported SOLDIER egg");

        LifecycleRules.BroodSpawnResult spawned = LifecycleRules.layClaustralEgg(queen, new AntId(1L, 2L), Caste.WORKER, species);
        long total = spawned.updatedQueen().storedNutrientMicro() + spawned.egg().storedNutrientMicro();
        assertEquals(10_000L, total, "total nutrients conserved on egg laying");
        assertEquals(LifeStage.EGG, spawned.egg().stage(), "spawned egg stage");
        assertEquals(7_500L, spawned.updatedQueen().storedNutrientMicro(), "queen reserve deducted");
    }

    private static void testTemperatureDependentDevelopmentAndLarvalDiapause() {
        LasiusNigerProfile species = LasiusNigerProfile.INSTANCE;
        AntBiologicalState queen = LifecycleRules.createFoundingQueen(new AntId(1L, 1L), new ColonyId(1L), species, 10_000L);
        AntBiologicalState ant = LifecycleRules.layClaustralEgg(queen, new AntId(1L, 2L), Caste.WORKER, species).egg();

        // SC-03: 17.0 C stops egg progress
        ant = LifecycleRules.stepDevelopment(ant, species, 170, 5_000);
        assertEquals(LifeStage.EGG, ant.stage(), "cold egg stays EGG");
        assertEquals(0, ant.stageProgressMicro(), "no progress below min dev temp");

        // Warm egg advances to LARVA (single step threshold crossing; no stage skipping even with huge base progress)
        ant = LifecycleRules.stepDevelopment(ant, species, 250, 25_000);
        assertEquals(LifeStage.LARVA, ant.stage(), "advances exactly one stage to LARVA");
        assertEquals(0, ant.stageProgressMicro(), "progress reset on transition");

        // SC-04: 17.0 C puts LARVA into diapause
        ant = LifecycleRules.stepDevelopment(ant, species, 170, 10_000);
        assertEquals(LifeStage.LARVA, ant.stage(), "diapause larva stays LARVA");
        assertTrue(ant.inDiapause(), "diapause flag set");

        // Warming resumes and completes LARVA -> PUPA -> ADULT
        ant = LifecycleRules.stepDevelopment(ant, species, 250, 10_000);
        assertEquals(LifeStage.PUPA, ant.stage(), "exits diapause to PUPA");
        assertTrue(!ant.inDiapause(), "diapause cleared");

        ant = LifecycleRules.stepDevelopment(ant, species, 250, 10_000);
        assertEquals(LifeStage.ADULT, ant.stage(), "matures to ADULT");
    }

    private static void testPermanentDeathIsIrreversible() {
        LasiusNigerProfile species = LasiusNigerProfile.INSTANCE;
        AntBiologicalState queen = LifecycleRules.createFoundingQueen(new AntId(1L, 1L), new ColonyId(1L), species, 5_000L);
        AntBiologicalState dead = LifecycleRules.killPermanently(queen, DeathCause.INJURY);

        assertEquals(LifeStage.DEAD, dead.stage(), "dead stage");
        assertEquals(DeathCause.INJURY, dead.deathCause(), "original death cause");
        assertEquals(DeathCause.INJURY, LifecycleRules.killPermanently(dead, DeathCause.STARVATION).deathCause(), "cause immutable");
        assertThrows(IllegalStateException.class, () -> LifecycleRules.stepDevelopment(dead, species, 250, 1_000), "dead cannot develop");
        assertThrows(IllegalStateException.class, () -> LifecycleRules.feedAdultOrLarva(dead, 1_000L), "dead cannot be fed");
    }
}
