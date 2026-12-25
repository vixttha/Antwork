package org.antwork.gametest;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import org.antwork.core.biology.AntBiologicalState;
import org.antwork.core.biology.ColonyMaturityStage;
import org.antwork.core.biology.DeathCause;
import org.antwork.core.biology.LifeStage;
import org.antwork.core.biology.LifecycleRules;
import org.antwork.core.decision.DecisionCandidate;
import org.antwork.core.decision.DecisionTrace;
import org.antwork.core.decision.MechanicalDecisionEngine;
import org.antwork.core.identity.AntId;
import org.antwork.core.identity.ColonyId;
import org.antwork.core.identity.IdempotentLedger;
import org.antwork.core.identity.TransactionId;
import org.antwork.core.pheromone.CellPos;
import org.antwork.core.pheromone.PheromoneChannel;
import org.antwork.core.pheromone.SparsePheromoneField;
import org.antwork.core.simulation.DeterministicRng;
import org.antwork.core.simulation.PopulationAccount;
import org.antwork.core.species.Caste;
import org.antwork.core.species.LasiusNigerProfile;
import org.antwork.fabric.AntworkMod;
import org.antwork.fabric.AntworkServerRuntime;

/** In-world Minecraft 26.4.1 GameTests verifying the bounded v0.0.2 mechanical foundation. */
public final class AntworkFoundationGameTest {
    @GameTest
    public void verifyAuthoritativeServerRuntimeAndSpecies001(GameTestHelper helper) {
        AntworkServerRuntime runtime = AntworkMod.runtimeFor(helper.getLevel().getServer());
        LasiusNigerProfile species = (LasiusNigerProfile) runtime.speciesRegistry().getOrThrow(LasiusNigerProfile.ID);

        try {
            species.validateCaste(Caste.SOLDIER);
            throw new AssertionError("Lasius niger must reject unsupported SOLDIER caste");
        } catch (IllegalArgumentException expected) {
            // Expected per SC-05 / FEAT-000019.
        }

        AtomicInteger counter = new AtomicInteger(0);
        long revBefore = runtime.ledger().currentRevision();
        TransactionId tx = new TransactionId("gametest-runtime-init-tx", revBefore);
        if (runtime.ledger().apply(tx, revBefore, counter::incrementAndGet) != IdempotentLedger.Outcome.APPLIED) {
            throw new AssertionError("Initial transaction should apply");
        }
        if (runtime.ledger().apply(tx, runtime.ledger().currentRevision(), counter::incrementAndGet)
                != IdempotentLedger.Outcome.DUPLICATE_REJECTED) {
            throw new AssertionError("Duplicate transaction must be rejected");
        }
        if (counter.get() != 1) {
            throw new AssertionError("Duplicate transaction mutated state");
        }

        System.out.println("[ANTWORK_V002_GAMETEST_RUNTIME_OK]");
        helper.succeed();
    }

    @GameTest
    public void verifyEndToEndStarterColonyMechanicalCycle(GameTestHelper helper) {
        LasiusNigerProfile species = LasiusNigerProfile.INSTANCE;
        ColonyId colony = new ColonyId(1L);
        AntId queenId = new AntId(1L, 1L);
        AntId workerId = new AntId(1L, 2L);

        AntBiologicalState queen = LifecycleRules.createFoundingQueen(queenId, colony, species, 10_000L);
        LifecycleRules.BroodSpawnResult spawned = LifecycleRules.layClaustralEgg(queen, workerId, Caste.WORKER, species);
        if (spawned.updatedQueen().storedNutrientMicro() + spawned.egg().storedNutrientMicro() != 10_000L) {
            throw new AssertionError("Claustral egg nutrient conservation failed");
        }

        AntBiologicalState larva = LifecycleRules.stepDevelopment(spawned.egg(), species, 250, 10_000);
        if (larva.stage() != LifeStage.LARVA) {
            throw new AssertionError("Expected LARVA, got " + larva.stage());
        }
        AntBiologicalState diapauseLarva = LifecycleRules.stepDevelopment(larva, species, 165, 10_000);
        if (!diapauseLarva.inDiapause() || diapauseLarva.stage() != LifeStage.LARVA) {
            throw new AssertionError("Expected larval diapause at 16.5 C");
        }
        AntBiologicalState pupa = LifecycleRules.stepDevelopment(diapauseLarva, species, 250, 10_000);
        AntBiologicalState worker = LifecycleRules.stepDevelopment(pupa, species, 250, 10_000);
        if (worker.stage() != LifeStage.ADULT) {
            throw new AssertionError("Expected ADULT worker, got " + worker.stage());
        }

        PopulationAccount account = new PopulationAccount();
        account.registerIndividual(spawned.updatedQueen());
        account.registerIndividual(worker);
        PopulationAccount.CohortKey key = account.demoteToCohort(workerId);
        AntBiologicalState restored = account.promoteToIndividual(key, workerId, colony, ColonyMaturityStage.FOUNDING_EARLY);
        if (!worker.equals(restored)) throw new AssertionError("Fidelity identity changed");
        if (account.totalLivingPopulation() != 2 || account.totalStoredNutrientMicro() != 10_000L) {
            throw new AssertionError("Population or nutrient conservation failed");
        }

        MechanicalDecisionEngine engine = new MechanicalDecisionEngine();
        DecisionTrace<String> trace = engine.select(
                1L,
                restored,
                List.of(
                        new DecisionCandidate<>("REST", 1, a -> a.stage() == LifeStage.ADULT, a -> 2_000),
                        new DecisionCandidate<>("FORAGE", 2, a -> a.stage() == LifeStage.ADULT, a -> 8_000)
                ),
                DeterministicRng.forContext(1234L, 5L, workerId.sequence(), 1L),
                0
        );
        if (!Optional.of("FORAGE").equals(trace.selectedAction())) {
            throw new AssertionError("Expected FORAGE decision, got " + trace.selectedAction());
        }

        SparsePheromoneField field = new SparsePheromoneField(64, 8);
        CellPos pos = new CellPos(0, 64, 0);
        int added = field.depositRecruitment(PheromoneChannel.FORAGING_TRAIL, pos, 1_000, 8_000, 4_000, 0);
        if (added != 1_000 || field.sample(PheromoneChannel.FORAGING_TRAIL, pos) != 1_000) {
            throw new AssertionError("Unexpected pheromone deposit: " + added);
        }
        field.stepDecay(1_000);
        if (field.activeEntryCount() != 0) {
            throw new AssertionError("Expected pheromone trail to decay completely");
        }

        AntBiologicalState dead = LifecycleRules.killPermanently(restored, DeathCause.ENVIRONMENTAL_HAZARD);
        try {
            LifecycleRules.feedAdultOrLarva(dead, 500L);
            throw new AssertionError("Dead ant must not accept feeding");
        } catch (IllegalStateException expected) {
            // Expected per FEAT-000014.
        }

        System.out.println("[ANTWORK_V002_GAMETEST_LIFECYCLE_OK]");
        helper.succeed();
    }
}
