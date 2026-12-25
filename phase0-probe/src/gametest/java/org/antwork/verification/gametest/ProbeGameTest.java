package org.antwork.verification.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** Non-gameplay Phase 0 GameTest integration probe. */
public final class ProbeGameTest {
    @GameTest
    public void verifyServerWorldTick(GameTestHelper helper) {
        if (helper.getLevel() == null || helper.getLevel().getServer() == null) {
            throw new AssertionError("GameTest level or server was null");
        }
        System.out.println("[ANTWORK_PHASE0_GAMETEST_EXECUTED]");
        helper.succeed();
    }
}
