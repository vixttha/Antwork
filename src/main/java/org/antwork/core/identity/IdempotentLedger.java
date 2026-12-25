package org.antwork.core.identity;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Objects;
import org.antwork.core.governance.ObligationTrace;

/**
 * Authoritative mutation guard enforcing monotonic revisions and bounded idempotency tracking.
 * Duplicate transaction IDs and stale expected revisions are rejected before mutation execution.
 */
@ObligationTrace(
        architecture = "AM-016",
        workPackage = "WP-07",
        features = {"FEAT-000005", "FEAT-000006", "FEAT-000017"}
)
public final class IdempotentLedger {
    public enum Outcome {
        APPLIED,
        DUPLICATE_REJECTED,
        STALE_REVISION_REJECTED
    }

    private final int maxRetainedTransactions;
    private final LinkedHashSet<TransactionId> appliedIds = new LinkedHashSet<>();
    private long currentRevision = 0L;

    public IdempotentLedger(int maxRetainedTransactions) {
        if (maxRetainedTransactions < 16) {
            throw new IllegalArgumentException("maxRetainedTransactions must be >= 16: " + maxRetainedTransactions);
        }
        this.maxRetainedTransactions = maxRetainedTransactions;
    }

    public Outcome apply(TransactionId txId, long expectedRevision, Runnable stateMutation) {
        Objects.requireNonNull(txId, "txId");
        Objects.requireNonNull(stateMutation, "stateMutation");

        if (appliedIds.contains(txId)) {
            return Outcome.DUPLICATE_REJECTED;
        }
        if (expectedRevision != currentRevision) {
            return Outcome.STALE_REVISION_REJECTED;
        }

        stateMutation.run();
        currentRevision++;
        appliedIds.add(txId);
        if (appliedIds.size() > maxRetainedTransactions) {
            Iterator<TransactionId> it = appliedIds.iterator();
            it.next();
            it.remove();
        }
        return Outcome.APPLIED;
    }

    public long currentRevision() {
        return currentRevision;
    }

    public int retainedTransactionCount() {
        return appliedIds.size();
    }

    public int maxRetainedTransactions() {
        return maxRetainedTransactions;
    }
}
