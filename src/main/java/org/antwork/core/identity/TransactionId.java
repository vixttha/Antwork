package org.antwork.core.identity;

/** Non-blank idempotency key for authoritative state mutations. */
public record TransactionId(String key) {
    public TransactionId {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("TransactionId key must be non-blank");
        }
    }
}
