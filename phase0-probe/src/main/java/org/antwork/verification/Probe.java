package org.antwork.verification;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

/** Compile-only compatibility probe; not gameplay code. */
public final class Probe implements ModInitializer {
    @Override public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(Probe::verifyServerType);
    }
    private static void verifyServerType(MinecraftServer server) {
        java.util.Objects.requireNonNull(server);
    }
}
