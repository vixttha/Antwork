package org.antwork.core.decision;

/** Bounded integer basis-point helpers in [0, 10_000]. */
public final class BasisPoints {
    public static final int MIN = 0;
    public static final int MAX = 10_000;

    private BasisPoints() {}

    public static int clamp(int value) {
        if (value < MIN) {
            return MIN;
        }
        if (value > MAX) {
            return MAX;
        }
        return value;
    }

    public static int requireInRange(int value, String name) {
        if (value < MIN || value > MAX) {
            throw new IllegalArgumentException(name + " must be in [0, 10000]: " + value);
        }
        return value;
    }
}
