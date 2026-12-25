package org.antwork.fabric;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import org.antwork.core.governance.FoundationManifest;
import org.antwork.core.governance.ObligationTrace;
import org.antwork.core.species.LasiusNigerProfile;
import org.antwork.core.species.SpeciesRegistry;

/** Fabric entrypoint wiring the pure mechanical foundation to authoritative server lifecycle and ticks. */
@ObligationTrace(
        architecture = "AM-020",
        workPackage = "WP-02",
        features = {"FEAT-000017", "FEAT-000018", "FEAT-000019"}
)
public final class AntworkMod implements ModInitializer {
    public static final int DEFAULT_TICK_BUDGET = 64;
    public static final SpeciesRegistry DEFAULT_SPECIES_REGISTRY = SpeciesRegistry.withDefaults();

    private static final Map<MinecraftServer, AntworkServerRuntime> RUNTIMES =
            Collections.synchronizedMap(new IdentityHashMap<>());

    @Override
    public void onInitialize() {
        // Fail fast if Species 001 is missing from the frozen default registry.
        Objects.requireNonNull(DEFAULT_SPECIES_REGISTRY.getOrThrow(LasiusNigerProfile.ID));

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            RUNTIMES.put(server, new AntworkServerRuntime(DEFAULT_SPECIES_REGISTRY));
            System.out.println("[ANTWORK_V002_SERVER_RUNTIME_READY] version="
                    + FoundationManifest.FOUNDATION_VERSION
                    + " law=" + FoundationManifest.GOVERNING_LAW.code());
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            AntworkServerRuntime runtime = RUNTIMES.get(server);
            if (runtime != null) {
                runtime.onServerTick(DEFAULT_TICK_BUDGET);
            }
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(RUNTIMES::remove);

        System.out.println("[ANTWORK_V002_FOUNDATION_INITIALIZED] mod="
                + FoundationManifest.MOD_ID
                + " version=" + FoundationManifest.FOUNDATION_VERSION);
    }

    public static AntworkServerRuntime runtimeFor(MinecraftServer server) {
        Objects.requireNonNull(server, "server");
        AntworkServerRuntime runtime = RUNTIMES.get(server);
        if (runtime == null) {
            throw new IllegalStateException("No AntworkServerRuntime bound to server");
        }
        return runtime;
    }
}
