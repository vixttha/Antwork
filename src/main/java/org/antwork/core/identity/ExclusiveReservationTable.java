package org.antwork.core.identity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.antwork.core.governance.ObligationTrace;

/** Exclusive task/resource reservation table with deterministic tick-based lease expiry. */
@ObligationTrace(
        architecture = "AM-016",
        workPackage = "WP-07",
        features = {"FEAT-000005", "FEAT-000006", "FEAT-000017"}
)
public final class ExclusiveReservationTable<K> {
    public record Claim<K>(K target, AntId holder, long expiresAtTick) {
        public Claim {
            Objects.requireNonNull(target, "target");
            Objects.requireNonNull(holder, "holder");
        }
    }

    private final Map<K, Claim<K>> claims = new HashMap<>();

    public boolean tryClaim(K target, AntId holder, long currentTick, long leaseTicks) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(holder, "holder");
        if (leaseTicks <= 0L) {
            throw new IllegalArgumentException("leaseTicks must be positive: " + leaseTicks);
        }

        Claim<K> existing = claims.get(target);
        if (existing != null && existing.expiresAtTick() <= currentTick) {
            claims.remove(target);
            existing = null;
        }
        if (existing != null && !existing.holder().equals(holder)) {
            return false;
        }
        long expiresAt = Math.addExact(currentTick, leaseTicks);
        claims.put(target, new Claim<>(target, holder, expiresAt));
        return true;
    }

    public boolean release(K target, AntId holder) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(holder, "holder");
        Claim<K> existing = claims.get(target);
        if (existing == null || !existing.holder().equals(holder)) {
            return false;
        }
        claims.remove(target);
        return true;
    }

    public Optional<AntId> currentHolder(K target, long currentTick) {
        Objects.requireNonNull(target, "target");
        Claim<K> existing = claims.get(target);
        if (existing == null) {
            return Optional.empty();
        }
        if (existing.expiresAtTick() <= currentTick) {
            claims.remove(target);
            return Optional.empty();
        }
        return Optional.of(existing.holder());
    }

    public int purgeExpired(long currentTick) {
        int removed = 0;
        Iterator<Map.Entry<K, Claim<K>>> it = claims.entrySet().iterator();
        while (it.hasNext()) {
            if (it.next().getValue().expiresAtTick() <= currentTick) {
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public int activeClaimCount() {
        return claims.size();
    }
}
