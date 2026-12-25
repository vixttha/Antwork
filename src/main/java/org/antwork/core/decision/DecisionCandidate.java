package org.antwork.core.decision;

import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/** Candidate action with a hard precondition gate and bounded utility scorer. */
public record DecisionCandidate<A, C>(
        A action,
        int priorityRank,
        Predicate<C> gate,
        ToIntFunction<C> utilityScorer
) {
    public DecisionCandidate {
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(gate, "gate");
        Objects.requireNonNull(utilityScorer, "utilityScorer");
    }
}
