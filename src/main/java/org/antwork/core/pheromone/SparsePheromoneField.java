package org.antwork.core.pheromone;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import org.antwork.core.decision.BasisPoints;
import org.antwork.core.governance.ObligationTrace;

/**
 * Bounded sparse pheromone field implementing individual recruitment thresholds (SC-01),
 * crowding and concentration-saturation negative feedback (SC-02), and decay pruning.
 */
@ObligationTrace(
        architecture = "AM-MBA-001",
        workPackage = "WP-05",
        features = {"FEAT-000002"}
)
public final class SparsePheromoneField {
    public static final int MAX_INTENSITY = BasisPoints.MAX;

    private record Key(PheromoneChannel channel, CellPos pos) {
        Key {
            Objects.requireNonNull(channel, "channel");
            Objects.requireNonNull(pos, "pos");
        }
    }

    private final int maxActiveCells;
    private final int crowdingSuppressionCap;
    private final Map<Key, Integer> entries = new HashMap<>();

    public SparsePheromoneField(int maxActiveCells, int crowdingSuppressionCap) {
        if (maxActiveCells < 1) {
            throw new IllegalArgumentException("maxActiveCells must be >= 1: " + maxActiveCells);
        }
        if (crowdingSuppressionCap < 1) {
            throw new IllegalArgumentException("crowdingSuppressionCap must be >= 1: " + crowdingSuppressionCap);
        }
        this.maxActiveCells = maxActiveCells;
        this.crowdingSuppressionCap = crowdingSuppressionCap;
    }

    public int depositRecruitment(
            PheromoneChannel channel,
            CellPos pos,
            int baseAmount,
            int perceivedQualityBp,
            int antRecruitmentThresholdBp,
            int localCrowdingCount
    ) {
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(pos, "pos");
        BasisPoints.requireInRange(perceivedQualityBp, "perceivedQualityBp");
        BasisPoints.requireInRange(antRecruitmentThresholdBp, "antRecruitmentThresholdBp");
        if (localCrowdingCount < 0) {
            throw new IllegalArgumentException("localCrowdingCount must be >= 0: " + localCrowdingCount);
        }
        if (baseAmount <= 0 || perceivedQualityBp < antRecruitmentThresholdBp) {
            return 0;
        }
        if (localCrowdingCount >= crowdingSuppressionCap) {
            return 0;
        }

        long crowdingAdjusted = ((long) baseAmount * (crowdingSuppressionCap - localCrowdingCount)) / crowdingSuppressionCap;
        if (crowdingAdjusted <= 0) {
            return 0;
        }

        Key key = new Key(channel, pos);
        int current = entries.getOrDefault(key, 0);
        int headroom = MAX_INTENSITY - current;
        if (headroom <= 0) {
            return 0;
        }

        int effectiveAdd = (int) Math.min(headroom, (crowdingAdjusted * headroom) / MAX_INTENSITY);
        if (effectiveAdd <= 0) {
            return 0;
        }

        if (!entries.containsKey(key) && entries.size() >= maxActiveCells) {
            Key weakestKey = findWeakestKey();
            int weakestIntensity = entries.get(weakestKey);
            if (effectiveAdd <= weakestIntensity) {
                return 0;
            }
            entries.remove(weakestKey);
        }

        entries.put(key, current + effectiveAdd);
        return effectiveAdd;
    }

    public int sample(PheromoneChannel channel, CellPos pos) {
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(pos, "pos");
        return entries.getOrDefault(new Key(channel, pos), 0);
    }

    public int stepDecay(int decayAmount) {
        if (decayAmount < 1) {
            throw new IllegalArgumentException("decayAmount must be >= 1: " + decayAmount);
        }
        Iterator<Map.Entry<Key, Integer>> it = entries.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Key, Integer> entry = it.next();
            int next = entry.getValue() - decayAmount;
            if (next <= 0) {
                it.remove();
            } else {
                entry.setValue(next);
            }
        }
        return entries.size();
    }

    public int activeEntryCount() {
        return entries.size();
    }

    public int maxActiveCells() {
        return maxActiveCells;
    }

    private Key findWeakestKey() {
        return entries.entrySet().stream()
                .min(Comparator.<Map.Entry<Key, Integer>>comparingInt(Map.Entry::getValue)
                        .thenComparingInt(e -> e.getKey().channel().ordinal())
                        .thenComparingInt(e -> e.getKey().pos().x())
                        .thenComparingInt(e -> e.getKey().pos().y())
                        .thenComparingInt(e -> e.getKey().pos().z()))
                .orElseThrow()
                .getKey();
    }
}
