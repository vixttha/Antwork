package org.antwork.core.identity;

/** Immutable revision-bound mutation identity. A new revision means a new transaction, not a retry. */
public record TransactionId(String key, long issuedRevision) {
    public TransactionId {
        if (key == null || key.isBlank() || key.length() > 256 || issuedRevision < 0) {
            throw new IllegalArgumentException("Invalid transaction identity");
        }
    }
}
