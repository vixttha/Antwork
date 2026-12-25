package org.antwork.core.simulation;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.antwork.core.biology.AntBiologicalState;
import org.antwork.core.biology.ColonyMaturityStage;
import org.antwork.core.biology.LifeStage;
import org.antwork.core.governance.ObligationTrace;
import org.antwork.core.identity.AntId;
import org.antwork.core.identity.ColonyId;
import org.antwork.core.species.Caste;
import org.antwork.core.species.SpeciesId;

/**
 * Tracks living ants across INDIVIDUAL and COHORT fidelity tiers (AM-010, FEAT-000016),
 * asserting strict population and stored-nutrient conservation on every transition.
 */
@ObligationTrace(
        architecture = "AM-010",
        workPackage = "WP-06",
        features = {"FEAT-000016"}
)
public final class PopulationAccount {
    public record CohortKey(SpeciesId speciesId, Caste caste, LifeStage stage) {
        public CohortKey {
            Objects.requireNonNull(speciesId, "speciesId");
            Objects.requireNonNull(caste, "caste");
            Objects.requireNonNull(stage, "stage");
            if (stage == LifeStage.DEAD) {
                throw new IllegalArgumentException("DEAD ants cannot belong to a living cohort");
            }
        }
    }

    public record CohortSummary(int count, long totalStoredNutrientMicro) {
        public CohortSummary {
            if (count <= 0) {
                throw new IllegalArgumentException("Cohort count must be positive: " + count);
            }
            if (totalStoredNutrientMicro < 0L) {
                throw new IllegalArgumentException("Cohort nutrients must be >= 0: " + totalStoredNutrientMicro);
            }
        }
    }

    private final Map<AntId, AntBiologicalState> individuals = new HashMap<>();
    private final Map<CohortKey, CohortSummary> cohorts = new HashMap<>();

    public void registerIndividual(AntBiologicalState ant) {
        Objects.requireNonNull(ant, "ant");
        if (ant.stage() == LifeStage.DEAD) {
            throw new IllegalArgumentException("DEAD ant cannot be registered in living PopulationAccount");
        }
        if (individuals.containsKey(ant.id())) {
            throw new IllegalArgumentException("Duplicate AntId in PopulationAccount: " + ant.id());
        }
        individuals.put(ant.id(), ant);
    }

    public CohortKey demoteToCohort(AntId antId) {
        Objects.requireNonNull(antId, "antId");
        AntBiologicalState ant = individuals.get(antId);
        if (ant == null) {
            throw new IllegalStateException("Individual not found for demotion: " + antId);
        }

        int popBefore = totalLivingPopulation();
        long nutrientBefore = totalStoredNutrientMicro();

        individuals.remove(antId);
        CohortKey key = new CohortKey(ant.speciesId(), ant.caste(), ant.stage());
        CohortSummary existing = cohorts.get(key);
        CohortSummary updated = (existing == null)
                ? new CohortSummary(1, ant.storedNutrientMicro())
                : new CohortSummary(Math.addExact(existing.count(), 1),
                        Math.addExact(existing.totalStoredNutrientMicro(), ant.storedNutrientMicro()));
        cohorts.put(key, updated);

        verifyConservation(popBefore, nutrientBefore);
        return key;
    }

    public AntBiologicalState promoteToIndividual(
            CohortKey key,
            AntId antId,
            ColonyId colonyId,
            ColonyMaturityStage originStage
    ) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(antId, "antId");
        Objects.requireNonNull(colonyId, "colonyId");
        Objects.requireNonNull(originStage, "originStage");
        if (individuals.containsKey(antId)) {
            throw new IllegalArgumentException("Duplicate AntId on promotion: " + antId);
        }
        CohortSummary existing = cohorts.get(key);
        if (existing == null) {
            throw new IllegalStateException("Cohort is empty: " + key);
        }

        int popBefore = totalLivingPopulation();
        long nutrientBefore = totalStoredNutrientMicro();

        long nutrientShare = existing.totalStoredNutrientMicro() / existing.count();
        int remainingCount = existing.count() - 1;
        long remainingNutrient = existing.totalStoredNutrientMicro() - nutrientShare;
        if (remainingCount == 0) {
            cohorts.remove(key);
        } else {
            cohorts.put(key, new CohortSummary(remainingCount, remainingNutrient));
        }

        AntBiologicalState promoted = new AntBiologicalState(
                antId,
                colonyId,
                key.speciesId(),
                key.caste(),
                key.stage(),
                0,
                false,
                nutrientShare,
                0L,
                originStage,
                null
        );
        individuals.put(antId, promoted);

        verifyConservation(popBefore, nutrientBefore);
        return promoted;
    }

    public int individualCount() {
        return individuals.size();
    }

    public int cohortPopulation() {
        int total = 0;
        for (CohortSummary summary : cohorts.values()) {
            total = Math.addExact(total, summary.count());
        }
        return total;
    }

    public int totalLivingPopulation() {
        return Math.addExact(individualCount(), cohortPopulation());
    }

    public long totalStoredNutrientMicro() {
        long total = 0L;
        for (AntBiologicalState ant : individuals.values()) {
            total = Math.addExact(total, ant.storedNutrientMicro());
        }
        for (CohortSummary summary : cohorts.values()) {
            total = Math.addExact(total, summary.totalStoredNutrientMicro());
        }
        return total;
    }

    private void verifyConservation(int popBefore, long nutrientBefore) {
        int popAfter = totalLivingPopulation();
        long nutrientAfter = totalStoredNutrientMicro();
        if (popAfter != popBefore) {
            throw new AssertionError("Population conservation violated: before=" + popBefore + " after=" + popAfter);
        }
        if (nutrientAfter != nutrientBefore) {
            throw new AssertionError("Nutrient conservation violated: before=" + nutrientBefore + " after=" + nutrientAfter);
        }
    }
}
