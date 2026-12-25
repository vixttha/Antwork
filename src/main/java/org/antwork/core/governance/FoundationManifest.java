package org.antwork.core.governance;

import java.util.List;

/** Canonical identity and active work-package manifest for the bounded v0.0.1 foundation. */
@ObligationTrace(
        architecture = "AM-022",
        workPackage = "WP-01",
        features = {"FEAT-000017", "FEAT-000018"}
)
public final class FoundationManifest {
    public static final String MOD_ID = "antwork";
    public static final String FOUNDATION_VERSION = "0.0.1";
    public static final LawId GOVERNING_LAW = LawId.LAW_001_EVERYTHING_IS_MECHANICAL;
    public static final List<String> ACTIVE_WORK_PACKAGES = List.of(
            "WP-01", "WP-02", "WP-03", "WP-04", "WP-05",
            "WP-06", "WP-07", "WP-08", "WP-09", "WP-10"
    );

    private FoundationManifest() {}
}
