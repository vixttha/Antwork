package org.antwork.fabric;

import java.util.Objects;
import org.antwork.core.governance.ObligationTrace;
import org.antwork.core.identity.IdempotentLedger;
import org.antwork.core.pheromone.SparsePheromoneField;
import org.antwork.core.simulation.TickBudgetScheduler;
import org.antwork.core.species.SpeciesRegistry;

/** Server-authoritative runtime state bound to a single MinecraftServer instance. */
@ObligationTrace(
        architecture = "AM-016",
        workPackage = "WP-06",
        features = {"FEAT-000017", "FEAT-000018"}
)
public final class AntworkServerRuntime {
    private final SpeciesRegistry speciesRegistry;
    private final IdempotentLedger ledger;
    private final TickBudgetScheduler scheduler;
    private final SparsePheromoneField pheromoneField;
    private long tickCount = 0L;

    public AntworkServerRuntime(SpeciesRegistry speciesRegistry) {
        this.speciesRegistry = Objects.requireNonNull(speciesRegistry, "speciesRegistry");
        this.ledger = new IdempotentLedger(4_096);
        this.scheduler = new TickBudgetScheduler(256);
        this.pheromoneField = new SparsePheromoneField(4_096, 16);
    }

    public TickBudgetScheduler.TickReceipt onServerTick(int perTickBudget) {
        tickCount++;
        return scheduler.runTick(tickCount, perTickBudget);
    }

    public SpeciesRegistry speciesRegistry() {
        return speciesRegistry;
    }

    public IdempotentLedger ledger() {
        return ledger;
    }

    public TickBudgetScheduler scheduler() {
        return scheduler;
    }

    public SparsePheromoneField pheromoneField() {
        return pheromoneField;
    }

    public long tickCount() {
        return tickCount;
    }
}
