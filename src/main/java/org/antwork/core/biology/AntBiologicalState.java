package org.antwork.core.biology;

import java.util.Objects;
import org.antwork.core.identity.AntId;
import org.antwork.core.identity.ColonyId;
import org.antwork.core.species.Caste;
import org.antwork.core.species.SpeciesId;

/** Immutable authoritative biological state record for an individual ant (AM-002). */
public record AntBiologicalState(
        AntId id,
        ColonyId colonyId,
        SpeciesId speciesId,
        Caste caste,
        LifeStage stage,
        int stageProgressMicro,
        boolean inDiapause,
        long storedNutrientMicro,
        long ageTicks,
        ColonyMaturityStage originStage,
        DeathCause deathCause
) {
    public static final int STAGE_THRESHOLD_MICRO = 10_000;

    public AntBiologicalState {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(colonyId, "colonyId");
        if (id.colonyValue() != colonyId.value()) {
            throw new IllegalArgumentException("Ant identity and colony mismatch");
        }
        Objects.requireNonNull(speciesId, "speciesId");
        Objects.requireNonNull(caste, "caste");
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(originStage, "originStage");
        if (stageProgressMicro < 0) {
            throw new IllegalArgumentException("stageProgressMicro must be >= 0: " + stageProgressMicro);
        }
        if (storedNutrientMicro < 0L) {
            throw new IllegalArgumentException("storedNutrientMicro must be >= 0: " + storedNutrientMicro);
        }
        if (ageTicks < 0L) {
            throw new IllegalArgumentException("ageTicks must be >= 0: " + ageTicks);
        }
        if (inDiapause && stage != LifeStage.LARVA) {
            throw new IllegalArgumentException("Only LARVA may be in diapause, got: " + stage);
        }
        if (stage == LifeStage.DEAD) {
            if (deathCause == null) {
                throw new IllegalArgumentException("DEAD ant must have a non-null deathCause");
            }
            if (inDiapause) {
                throw new IllegalArgumentException("DEAD ant cannot be in diapause");
            }
        } else if (deathCause != null) {
            throw new IllegalArgumentException("Living ant cannot have a deathCause: " + deathCause);
        }
    }
}
