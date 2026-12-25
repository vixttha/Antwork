package org.antwork.verification;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

/** Non-gameplay Phase 0 compatibility and dedicated-server startup probe. */
public final class Probe implements ModInitializer {
    @Override
    public void onInitialize() {
        System.out.println("[ANTWORK_PHASE0_MOD_INITIALIZED]");
        ServerLifecycleEvents.SERVER_STARTED.register(Probe::verifyServerType);
    }

    private static void verifyServerType(MinecraftServer server) {
        java.util.Objects.requireNonNull(server);
        System.out.println("[ANTWORK_PHASE0_SERVER_STARTED]");
    }
}
