package com.bettercontent.bettercompatfixes.learning;

import com.alrex.parcool.api.action.ParCoolActionEvent;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Emits learning evidence only after ParCool has accepted and started a configured custom action. */
public final class ParCoolControlLearning {
    private static final Set<String> QUALIFYING_ACTIONS = Set.of(
            "parcool:dodge", "parcool:fast_run", "parcool:hang_on", "parcool:vault",
            "parcool:ride_zipline", "parcool:hang_down", "parcool:slide_down");

    private ParCoolControlLearning() {
    }

    @SubscribeEvent
    public static void onActionStarted(final ParCoolActionEvent.Start.Post event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        final String actionId = event.getAction().getEntry().id().toString();
        if (QUALIFYING_ACTIONS.contains(actionId)) {
            CustomControlEpisodes.record(player, actionId);
        }
    }
}
