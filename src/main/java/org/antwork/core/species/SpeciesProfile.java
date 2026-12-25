package org.antwork.core.species;

import java.util.Set;
import org.antwork.core.governance.ObligationTrace;

/**
 * Shared contract for species profiles (AM-003, FEAT-000004).
 * Unsupported castes and behaviors must be rejected mechanically.
 */
@ObligationTrace(
        architecture = "AM-003",
        workPackage = "WP-09",
        features = {"FEAT-000004"}
)
public interface SpeciesProfile {
    SpeciesId id();

    String scientificName();

    BiogeographicRegion nativeRegion();

    FoundingMode primaryFoundingMode();

    CalibrationStatus calibrationStatus();

    Set<Caste> supportedCastes();

    Set<String> supportedBehaviors();

    boolean supportsLarvalDiapause();

    int minDevelopmentTempTenthsC();

    int diapauseEntryTempTenthsC();

    long claustralEggCostMicro();

    default void validateCaste(Caste caste) {
        if (caste == null || !supportedCastes().contains(caste)) {
            throw new IllegalArgumentException("Unsupported caste " + caste + " for species " + id());
        }
    }

    default void validateBehavior(String behaviorId) {
        if (behaviorId == null || !supportedBehaviors().contains(behaviorId)) {
            throw new IllegalArgumentException("Unsupported behavior '" + behaviorId + "' for species " + id());
        }
    }
}
