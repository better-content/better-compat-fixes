package com.bettercontent.bettercompatfixes.compat.interfacefix;

import static com.bettercontent.bettercompatfixes.compat.interfacefix.UpstreamMixinCanceller.decision;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

final class UpstreamMixinCancellerTest {
    private static final String VS_SHA = "5d625e4bbcd32da1791dee967786226a217eec8b9f18e2c850547c70067d8fa3";
    private static final String CHAIN = "org.valkyrienskies.mod.mixin.mod_compat.create.blockentity.MixinChainConveyorInteractionHandler";
    private static final String VIBRATION = "org.valkyrienskies.mod.mixin.feature.sculk.MixinVibrationSystemTicker";
    private static final List<String> CHAIN_TARGET = List.of("com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorInteractionHandler");
    private static final List<String> VIBRATION_TARGET = List.of("net.minecraft.world.level.gameevent.vibrations.VibrationSystem$Ticker");

    @Test
    void cancelsOnlyReviewedVsCasesAndNeverTheRetiredAnimationAccessor() {
        for (boolean server : new boolean[]{false, true}) {
            assertEquals(server, decision(CHAIN, CHAIN_TARGET, server, "2.4.11", VS_SHA));
            assertTrue(decision(VIBRATION, VIBRATION_TARGET, server, "2.4.11", VS_SHA));
            assertFalse(decision("com.yesman.epicparcool.mixin.ParCoolMixinAnimation",
                    List.of("com.alrex.parcool.common.capability.Animation"), server, "20.12.0.1",
                    "c1980770b15805903e422f21688d41a3eef755c93832995568d7fbf036d845d7"));
        }
    }

    @Test
    void changedVsTargetsVersionOrConfigurationRemainFailClosed() {
        assertThrows(IllegalStateException.class, () -> decision(CHAIN, VIBRATION_TARGET, true, "2.4.11", VS_SHA));
        assertThrows(IllegalStateException.class, () -> decision(VIBRATION, VIBRATION_TARGET, false, "2.4.12", VS_SHA));
        assertThrows(IllegalStateException.class, () -> decision(CHAIN, CHAIN_TARGET, false, "2.4.11", "unreviewed"));
    }
}
