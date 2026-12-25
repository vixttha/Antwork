package org.antwork.core.species;

/** Canonical namespaced species identifier. */
public record SpeciesId(String namespace, String path) {
    public SpeciesId {
        if (namespace == null || namespace.isBlank() || !namespace.matches("[a-z0-9_.-]+")) {
            throw new IllegalArgumentException("Invalid SpeciesId namespace: " + namespace);
        }
        if (path == null || path.isBlank() || !path.matches("[a-z0-9_./-]+")) {
            throw new IllegalArgumentException("Invalid SpeciesId path: " + path);
        }
    }

    public static SpeciesId of(String namespace, String path) {
        return new SpeciesId(namespace, path);
    }

    @Override
    public String toString() {
        return namespace + ":" + path;
    }
}
