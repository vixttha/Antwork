package org.antwork.core.biology;

import java.util.Objects;
import org.antwork.core.governance.ObligationTrace;
import org.antwork.core.identity.AntId;
import org.antwork.core.identity.ColonyId;
import org.antwork.core.species.Caste;
import org.antwork.core.species.SpeciesProfile;

/**
 * Pure mechanical lifecycle transitions (AM-002, FEAT-000003, FEAT-000014).
 * Enforces temperature-dependent development (SC-03), larval diapause (SC-04),
 * claustral nutrient conservation, non-skipping developmental gates, and irreversible death.
 */
@ObligationTrace(
        architecture = "AM-002",
        workPackage = "WP-08",
        features = {"FEAT-000003", "FEAT-000014"}
)
public final class LifecycleRules {
    public record BroodSpawnResult(AntBiologicalState updatedQueen, AntBiologicalState egg) {}

    private LifecycleRules() {}

    public static AntBiologicalState createFoundingQueen(
            AntId id,
            ColonyId colonyId,
            SpeciesProfile profile,
            long initialReserveMicro
    ) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(colonyId, "colonyId");
        Objects.requireNonNull(profile, "profile");
        profile.validateCaste(Caste.QUEEN);
        if (initialReserveMicro < profile.claustralEggCostMicro()) {
            throw new IllegalArgumentException(
                    "Founding queen reserve must be >= claustralEggCostMicro (" + profile.claustralEggCostMicro() + "): "
                            + initialReserveMicro
            );
        }
        return new AntBiologicalState(
                id,
                colonyId,
                profile.id(),
                Caste.QUEEN,
                LifeStage.ADULT,
                0,
                false,
                initialReserveMicro,
                0L,
                ColonyMaturityStage.FOUNDING_EARLY,
                null
        );
    }

    public static BroodSpawnResult layClaustralEgg(
            AntBiologicalState queen,
            AntId eggId,
            Caste targetCaste,
            SpeciesProfile profile
    ) {
        Objects.requireNonNull(queen, "queen");
        Objects.requireNonNull(eggId, "eggId");
        Objects.requireNonNull(profile, "profile");
        if (queen.stage() != LifeStage.ADULT || queen.caste() != Caste.QUEEN) {
            throw new IllegalStateException("Only a living ADULT QUEEN may lay eggs");
        }
        if (!queen.speciesId().equals(profile.id())) {
            throw new IllegalArgumentException("Species mismatch: " + queen.speciesId() + " vs " + profile.id());
        }
        if (queen.id().equals(eggId)) throw new IllegalArgumentException("Egg ID must differ from queen ID");
        profile.validateCaste(targetCaste);

        long cost = profile.claustralEggCostMicro();
        if (queen.storedNutrientMicro() < cost) {
            throw new IllegalStateException("Insufficient queen stored reserve: " + queen.storedNutrientMicro() + " < " + cost);
        }

        AntBiologicalState updatedQueen = new AntBiologicalState(
                queen.id(),
                queen.colonyId(),
                queen.speciesId(),
                queen.caste(),
                queen.stage(),
                queen.stageProgressMicro(),
                false,
                queen.storedNutrientMicro() - cost,
                queen.ageTicks(),
                queen.originStage(),
                null
        );

        AntBiologicalState egg = new AntBiologicalState(
                eggId,
                queen.colonyId(),
                profile.id(),
                targetCaste,
                LifeStage.EGG,
                0,
                false,
                cost,
                0L,
                queen.originStage(),
                null
        );

        return new BroodSpawnResult(updatedQueen, egg);
    }

    public static AntBiologicalState stepDevelopment(
            AntBiologicalState ant,
            SpeciesProfile profile,
            int ambientTempTenthsC,
            int baseProgressMicro
    ) {
        Objects.requireNonNull(ant, "ant");
        Objects.requireNonNull(profile, "profile");
        if (ant.stage() == LifeStage.DEAD) {
            throw new IllegalStateException("Dead ant cannot develop or be revived");
        }
        if (!ant.speciesId().equals(profile.id())) {
            throw new IllegalArgumentException("Species mismatch: " + ant.speciesId() + " vs " + profile.id());
        }
        if (baseProgressMicro < 0) {
            throw new IllegalArgumentException("baseProgressMicro must be >= 0: " + baseProgressMicro);
        }
        profile.validateCaste(ant.caste());

        long nextAge = Math.addExact(ant.ageTicks(), 1L);
        if (ant.stage() == LifeStage.ADULT) {
            return new AntBiologicalState(
                    ant.id(), ant.colonyId(), ant.speciesId(), ant.caste(),
                    LifeStage.ADULT, ant.stageProgressMicro(), false,
                    ant.storedNutrientMicro(), nextAge, ant.originStage(), null
            );
        }

        // SC-04: Larval diapause suspends development below entry temperature.
        if (ant.stage() == LifeStage.LARVA
                && profile.supportsLarvalDiapause()
                && ambientTempTenthsC <= profile.diapauseEntryTempTenthsC()) {
            return new AntBiologicalState(
                    ant.id(), ant.colonyId(), ant.speciesId(), ant.caste(),
                    LifeStage.LARVA, ant.stageProgressMicro(), true,
                    ant.storedNutrientMicro(), nextAge, ant.originStage(), null
            );
        }

        // SC-03: No developmental progress below species minimum temperature.
        if (ambientTempTenthsC < profile.minDevelopmentTempTenthsC()) {
            return new AntBiologicalState(
                    ant.id(), ant.colonyId(), ant.speciesId(), ant.caste(),
                    ant.stage(), ant.stageProgressMicro(), ant.inDiapause(),
                    ant.storedNutrientMicro(), nextAge, ant.originStage(), null
            );
        }

        long tempBonus = ((long) ambientTempTenthsC - profile.minDevelopmentTempTenthsC()) * 10L;
        long nextProgress = (long) ant.stageProgressMicro() + baseProgressMicro + tempBonus;

        // Advance at most one stage per step (no stage skipping).
        if (nextProgress >= AntBiologicalState.STAGE_THRESHOLD_MICRO) {
            LifeStage nextStage = switch (ant.stage()) {
                case EGG -> LifeStage.LARVA;
                case LARVA -> LifeStage.PUPA;
                case PUPA -> LifeStage.ADULT;
                case ADULT, DEAD -> ant.stage();
            };
            return new AntBiologicalState(
                    ant.id(), ant.colonyId(), ant.speciesId(), ant.caste(),
                    nextStage, 0, false,
                    ant.storedNutrientMicro(), nextAge, ant.originStage(), null
            );
        }

        return new AntBiologicalState(
                ant.id(), ant.colonyId(), ant.speciesId(), ant.caste(),
                ant.stage(), Math.toIntExact(nextProgress), false,
                ant.storedNutrientMicro(), nextAge, ant.originStage(), null
        );
    }

    public static AntBiologicalState killPermanently(AntBiologicalState ant, DeathCause cause) {
        Objects.requireNonNull(ant, "ant");
        Objects.requireNonNull(cause, "cause");
        if (ant.stage() == LifeStage.DEAD) {
            return ant;
        }
        return new AntBiologicalState(
                ant.id(), ant.colonyId(), ant.speciesId(), ant.caste(),
                LifeStage.DEAD, ant.stageProgressMicro(), false,
                ant.storedNutrientMicro(), ant.ageTicks(), ant.originStage(), cause
        );
    }

    public static AntBiologicalState feedAdultOrLarva(AntBiologicalState ant, long nutrientMicro) {
        Objects.requireNonNull(ant, "ant");
        if (ant.stage() == LifeStage.DEAD) {
            throw new IllegalStateException("Dead ant cannot be fed or revived");
        }
        if (nutrientMicro < 0L) {
            throw new IllegalArgumentException("nutrientMicro must be >= 0: " + nutrientMicro);
        }
        if (ant.stage() == LifeStage.EGG || ant.stage() == LifeStage.PUPA) {
            throw new IllegalArgumentException("Cannot feed non-feeding stage: " + ant.stage());
        }
        return new AntBiologicalState(
                ant.id(), ant.colonyId(), ant.speciesId(), ant.caste(),
                ant.stage(), ant.stageProgressMicro(), ant.inDiapause(),
                Math.addExact(ant.storedNutrientMicro(), nutrientMicro),
                ant.ageTicks(), ant.originStage(), null
        );
    }
}
