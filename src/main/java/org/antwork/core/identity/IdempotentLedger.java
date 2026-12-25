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
    private boolean applying;
    private boolean failed;

    public IdempotentLedger(int maxRetainedTransactions) {
        if (maxRetainedTransactions < 16) {
            throw new IllegalArgumentException("maxRetainedTransactions must be >= 16: " + maxRetainedTransactions);
        }
        this.maxRetainedTransactions = maxRetainedTransactions;
    }

    public synchronized Outcome apply(TransactionId txId, long expectedRevision, Runnable stateMutation) {
        Objects.requireNonNull(txId, "txId");
        Objects.requireNonNull(stateMutation, "stateMutation");

        if (failed || applying) throw new IllegalStateException("Ledger unavailable: failed or reentrant mutation");
        if (appliedIds.contains(txId)) {
            return Outcome.DUPLICATE_REJECTED;
        }
        if (expectedRevision != currentRevision || txId.issuedRevision() != currentRevision) {
            return Outcome.STALE_REVISION_REJECTED;
        }

        long next = Math.incrementExact(currentRevision);
        applying = true;
        try {
            stateMutation.run();
        } catch (RuntimeException | Error failure) {
            // Arbitrary callbacks cannot be rolled back. Stop rather than replay partially applied state.
            failed = true;
            throw failure;
        } finally {
            applying = false;
        }
        currentRevision = next;
        appliedIds.add(txId);
        if (appliedIds.size() > maxRetainedTransactions) {
            Iterator<TransactionId> it = appliedIds.iterator();
            it.next();
            it.remove();
        }
        return Outcome.APPLIED;
    }

    public synchronized long currentRevision() {
        return currentRevision;
    }

    public synchronized int retainedTransactionCount() {
        return appliedIds.size();
    }

    public synchronized boolean isFailed() { return failed; }

    public int maxRetainedTransactions() {
        return maxRetainedTransactions;
    }
}
