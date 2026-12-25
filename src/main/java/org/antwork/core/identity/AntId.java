package org.antwork.core.identity;

/** Unique deterministic identity scoped to a colony and monotonically allocated sequence. */
public record AntId(long colonyValue, long sequence) {
    public AntId {
        if (colonyValue <= 0L) {
            throw new IllegalArgumentException("AntId colonyValue must be positive: " + colonyValue);
        }
        if (sequence <= 0L) {
            throw new IllegalArgumentException("AntId sequence must be positive: " + sequence);
        }
    }
}
