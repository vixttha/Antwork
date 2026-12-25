package org.antwork.core.identity;

/** Positive unique identifier for a colony. */
public record ColonyId(long value) {
    public ColonyId {
        if (value <= 0L) {
            throw new IllegalArgumentException("ColonyId must be positive: " + value);
        }
    }
}
