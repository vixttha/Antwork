package org.antwork.core.decision;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.antwork.core.governance.ObligationTrace;
import org.antwork.core.simulation.DeterministicRng;

/**
 * Gated utility selector using deterministic seeded jitter and priority tie-breaking.
 * Zero runtime AI/LLM calls (LAW-001).
 */
@ObligationTrace(
        architecture = "AM-MBA-001",
        workPackage = "WP-04",
        features = {"FEAT-000001", "FEAT-000018"}
)
public final class MechanicalDecisionEngine {
    public static final int MAX_CANDIDATES = 256;
    public static final int MAX_JITTER_BP = 1_000;

    public <A, C> DecisionTrace<A> select(
            long tick,
            C context,
            List<DecisionCandidate<A, C>> candidates,
            DeterministicRng rng,
            int maxJitterBp
    ) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(candidates, "candidates");
        Objects.requireNonNull(rng, "rng");
        if (maxJitterBp < 0 || maxJitterBp > MAX_JITTER_BP) {
            throw new IllegalArgumentException("maxJitterBp must be in [0, 1000]: " + maxJitterBp);
        }

        if (candidates.size() > MAX_CANDIDATES) throw new IllegalArgumentException("Candidate limit exceeded");
        candidates = List.copyOf(candidates);
        List<DecisionTrace.CandidateEvaluation<A>> evaluations = new ArrayList<>(candidates.size());
        A bestAction = null;
        int bestScore = Integer.MIN_VALUE;
        int bestPriority = Integer.MAX_VALUE;

        for (DecisionCandidate<A, C> candidate : candidates) {
            Objects.requireNonNull(candidate, "candidate");
            if (!candidate.gate().test(context)) {
                evaluations.add(new DecisionTrace.CandidateEvaluation<>(candidate.action(), false, 0, 0, 0));
                continue;
            }
            int baseScore = BasisPoints.clamp(candidate.utilityScorer().applyAsInt(context));
            int jitter = (maxJitterBp == 0) ? 0 : rng.nextInt(maxJitterBp + 1);
            int finalScore = baseScore + jitter;
            evaluations.add(new DecisionTrace.CandidateEvaluation<>(candidate.action(), true, baseScore, jitter, finalScore));

            if (bestAction == null
                    || finalScore > bestScore
                    || (finalScore == bestScore && candidate.priorityRank() < bestPriority)) {
                bestAction = candidate.action();
                bestScore = finalScore;
                bestPriority = candidate.priorityRank();
            }
        }

        return new DecisionTrace<>(tick, evaluations, Optional.ofNullable(bestAction));
    }
}
