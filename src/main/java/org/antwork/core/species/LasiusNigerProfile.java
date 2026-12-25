package org.antwork.core.species;

import java.util.Set;
import org.antwork.core.biology.ColonyMaturityStage;
import org.antwork.core.governance.ObligationTrace;

/**
 * Species 001: Lasius niger (Linnaeus, 1758) — Black garden ant (AM-011, FEAT-000019).
 * Evidence-bounded provisional profile reflecting SC-03, SC-04, SC-05, SC-10, and SC-12.
 * Explicitly rejects unsupported SOLDIER caste.
 */
@ObligationTrace(
        architecture = "AM-011",
        workPackage = "WP-10",
        features = {"FEAT-000004", "FEAT-000019"}
)
public final class LasiusNigerProfile implements SpeciesProfile {
    public static final SpeciesId ID = SpeciesId.of("antwork", "lasius_niger");
    public static final LasiusNigerProfile INSTANCE = new LasiusNigerProfile();

    private static final Set<Caste> SUPPORTED_CASTES = Set.of(Caste.QUEEN, Caste.WORKER, Caste.MALE);
    private static final Set<String> SUPPORTED_BEHAVIORS = Set.of(
            "claustral_founding",
            "egg_laying",
            "brood_care",
            "foraging",
            "trail_recruitment",
            "stigmergic_excavation",
            "nest_defense"
    );

    private LasiusNigerProfile() {}

    @Override
    public SpeciesId id() {
        return ID;
    }

    @Override
    public String scientificName() {
        return "Lasius niger (Linnaeus, 1758)";
    }

    @Override
    public BiogeographicRegion nativeRegion() {
        return BiogeographicRegion.PALEARCTIC;
    }

    @Override
    public FoundingMode primaryFoundingMode() {
        return FoundingMode.CLAUSTRAL_SINGLE_QUEEN;
    }

    @Override
    public CalibrationStatus calibrationStatus() {
        return CalibrationStatus.PROVISIONAL_EVIDENCE_BOUNDED;
    }

    @Override
    public Set<Caste> supportedCastes() {
        return SUPPORTED_CASTES;
    }

    @Override
    public Set<String> supportedBehaviors() {
        return SUPPORTED_BEHAVIORS;
    }

    @Override
    public boolean supportsLarvalDiapause() {
        return true;
    }

    @Override
    public int minDevelopmentTempTenthsC() {
        // Kipyatkov et al. (2004): 17.0 C yielded 0% first-worker rearing; 20.5 C succeeded.
        return 180;
    }

    @Override
    public int diapauseEntryTempTenthsC() {
        return 170;
    }

    @Override
    public long claustralEggCostMicro() {
        return 2_500L;
    }

    /**
     * Laboratory worker life expectancy reference (Kramer, Schaible & Scheuerlein, 2016; SC-12).
     * Not an average wild lifespan.
     */
    public int expectedLabWorkerLongevityDays(ColonyMaturityStage stage) {
        return switch (stage) {
            case FOUNDING_EARLY -> 430;
            case ESTABLISHED_LATER -> 310;
        };
    }
}
