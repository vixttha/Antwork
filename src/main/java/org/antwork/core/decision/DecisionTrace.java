package org.antwork.core.decision;

import java.util.List;
import java.util.Optional;

/** Immutable diagnostic trace for a single mechanical decision selection step. */
public record DecisionTrace<A>(
        long tick,
        List<CandidateEvaluation<A>> evaluations,
        Optional<A> selectedAction
) {
    public record CandidateEvaluation<A>(
            A action,
            boolean gatePassed,
            int baseScoreBp,
            int jitterBp,
            int finalScoreBp
    ) {}

    public DecisionTrace {
        evaluations = List.copyOf(evaluations);
    }
}
