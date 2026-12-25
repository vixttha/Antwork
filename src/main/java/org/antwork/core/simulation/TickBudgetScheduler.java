package org.antwork.core.simulation;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import org.antwork.core.governance.ObligationTrace;

/**
 * Bounded tick scheduler separating authoritative critical work (never dropped)
 * from advisory optional work (bounded queue; drops excess cleanly under overload).
 */
@ObligationTrace(
        architecture = "AM-010",
        workPackage = "WP-06",
        features = {"FEAT-000016", "FEAT-000018"}
)
public final class TickBudgetScheduler {
    public record ScheduledTask(String label, Runnable work) {
        public ScheduledTask {
            if (label == null || label.isBlank()) {
                throw new IllegalArgumentException("label must be non-blank");
            }
            Objects.requireNonNull(work, "work");
        }
    }

    public record TickReceipt(
            long tick,
            int criticalExecuted,
            int optionalExecuted,
            int optionalDeferred,
            int optionalDropped
    ) {}

    public static final int MAX_CRITICAL_QUEUE = 4096;
    public static final int MAX_OPTIONAL_QUEUE = 4096;
    private boolean running;
    private boolean failed;
    private final int maxOptionalQueueSize;
    private final Deque<ScheduledTask> criticalQueue = new ArrayDeque<>();
    private final Deque<ScheduledTask> optionalQueue = new ArrayDeque<>();
    private int droppedOptionalSinceLastTick = 0;
    private long droppedOptionalTotal = 0L;

    public TickBudgetScheduler(int maxOptionalQueueSize) {
        if (maxOptionalQueueSize < 0 || maxOptionalQueueSize > MAX_OPTIONAL_QUEUE) {
            throw new IllegalArgumentException("maxOptionalQueueSize must be in [0, 4096]: " + maxOptionalQueueSize);
        }
        this.maxOptionalQueueSize = maxOptionalQueueSize;
    }

    public synchronized void enqueueCritical(String label, Runnable task) {
        if (failed) throw new IllegalStateException("Scheduler requires recovery");
        if (criticalQueue.size() >= MAX_CRITICAL_QUEUE) throw new IllegalStateException("Critical queue full; producer must retry");
        criticalQueue.addLast(new ScheduledTask(label, task));
    }

    public synchronized boolean enqueueOptional(String label, Runnable task) {
        if (failed) throw new IllegalStateException("Scheduler requires recovery");
        Objects.requireNonNull(task, "task");
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label must be non-blank");
        }
        if (optionalQueue.size() >= maxOptionalQueueSize) {
            droppedOptionalSinceLastTick++;
            droppedOptionalTotal++;
            return false;
        }
        optionalQueue.addLast(new ScheduledTask(label, task));
        return true;
    }

    public synchronized TickReceipt runTick(long tick, int maxOperationsThisTick) {
        if (maxOperationsThisTick < 1) {
            throw new IllegalArgumentException("maxOperationsThisTick must be >= 1: " + maxOperationsThisTick);
        }

        if (failed || running) throw new IllegalStateException("Scheduler unavailable: failed or reentrant tick");
        running = true;
        try {
            int budget = maxOperationsThisTick;
            int criticalExecuted = 0;
            int optionalExecuted = 0;
            while (budget > 0 && (!criticalQueue.isEmpty() || !optionalQueue.isEmpty())) {
                if (!criticalQueue.isEmpty()) {
                    ScheduledTask task = criticalQueue.getFirst();
                    task.work().run();
                    criticalQueue.removeFirst();
                    criticalExecuted++;
                } else {
                    ScheduledTask task = optionalQueue.removeFirst();
                    task.work().run();
                    optionalExecuted++;
                }
                budget--;
            }
            int dropped = droppedOptionalSinceLastTick;
            droppedOptionalSinceLastTick = 0;
            return new TickReceipt(tick, criticalExecuted, optionalExecuted, optionalQueue.size(), dropped);
        } catch (RuntimeException | Error failure) {
            // Retain a failed critical task and stop; retrying partial side effects is unsafe.
            failed = true;
            throw failure;
        } finally {
            running = false;
        }
    }

    public synchronized boolean isFailed() { return failed; }

    public synchronized int pendingCriticalCount() {
        return criticalQueue.size();
    }

    public synchronized int pendingOptionalCount() {
        return optionalQueue.size();
    }

    public synchronized long droppedOptionalTotal() {
        return droppedOptionalTotal;
    }
}
