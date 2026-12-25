package org.antwork.core.simulation;

import org.antwork.core.governance.ObligationTrace;

/** Deterministic SplitMix64 seeded PRNG enforcing reproducible simulation decisions (LAW-001). */
@ObligationTrace(
        architecture = "AM-010",
        workPackage = "WP-06",
        features = {"FEAT-000001", "FEAT-000016", "FEAT-000018"}
)
public final class DeterministicRng {
    private static final long GAMMA = 0x9e3779b97f4a7c15L;
    private long state;

    public DeterministicRng(long seed) {
        this.state = seed;
    }

    public static DeterministicRng forContext(long worldSeed, long domainSalt, long entitySeed, long tick) {
        long s = mix64(worldSeed ^ 0x243f6a8885a308d3L);
        s = mix64(s + domainSalt + GAMMA);
        s = mix64(s + entitySeed + (GAMMA * 2L));
        s = mix64(s + tick + (GAMMA * 3L));
        return new DeterministicRng(s);
    }

    public long nextLong() {
        state += GAMMA;
        return mix64(state);
    }

    public int nextInt(int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("bound must be positive: " + bound);
        }
        long r = nextLong() >>> 1;
        long m = bound - 1L;
        if ((bound & m) == 0L) {
            return (int) ((bound * (r >>> 31)) >>> 32);
        }
        long u = r;
        long candidate = u % bound;
        while (u - candidate + m < 0L) {
            u = nextLong() >>> 1;
            candidate = u % bound;
        }
        return (int) candidate;
    }

    /** Returns an integer in [0, 10_000] inclusive. */
    public int nextBasisPoints() {
        return nextInt(10_001);
    }

    private static long mix64(long z) {
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return z ^ (z >>> 31);
    }
}
