package org.antwork.core.species;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import org.antwork.core.governance.ObligationTrace;

/** Freezable registry of validated species profiles (AM-003, WP-09). */
@ObligationTrace(
        architecture = "AM-003",
        workPackage = "WP-09",
        features = {"FEAT-000004"}
)
public final class SpeciesRegistry {
    private final Map<SpeciesId, SpeciesProfile> profiles = new LinkedHashMap<>();
    private boolean frozen = false;

    public SpeciesRegistry register(SpeciesProfile profile) {
        Objects.requireNonNull(profile, "profile");
        if (frozen) {
            throw new IllegalStateException("SpeciesRegistry is frozen");
        }
        SpeciesId id = Objects.requireNonNull(profile.id(), "profile.id()");
        if (profiles.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate species registration: " + id);
        }
        profiles.put(id, profile);
        return this;
    }

    public SpeciesRegistry freeze() {
        this.frozen = true;
        return this;
    }

    public boolean isFrozen() {
        return frozen;
    }

    public SpeciesProfile getOrThrow(SpeciesId id) {
        Objects.requireNonNull(id, "id");
        SpeciesProfile profile = profiles.get(id);
        if (profile == null) {
            throw new NoSuchElementException("Unknown species: " + id);
        }
        return profile;
    }

    public Collection<SpeciesProfile> all() {
        return Collections.unmodifiableCollection(profiles.values());
    }

    public static SpeciesRegistry withDefaults() {
        return new SpeciesRegistry()
                .register(LasiusNigerProfile.INSTANCE)
                .freeze();
    }
}
