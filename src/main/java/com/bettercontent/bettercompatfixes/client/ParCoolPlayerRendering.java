package com.bettercontent.bettercompatfixes.client;

import com.alrex.parcool.client.animation.system.IPlayerAnimatorHolder;
import com.alrex.parcool.client.animation.system.ModelTransform;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.api.client.forgeevent.RenderEpicFightPlayerEvent;

/** Let ParCool pose the vanilla player model without leaving Epic Fight battle mode. */
public final class ParCoolPlayerRendering {
    private ParCoolPlayerRendering() {}

    @SubscribeEvent
    public static void onRender(final RenderEpicFightPlayerEvent event) {
        if (!event.getShouldRender()) return;
        final var patch = event.getPlayerPatch();
        final var player = patch.getOriginal();
        if (!(player instanceof IPlayerAnimatorHolder holder) || !patch.isEpicFightMode()) return;

        // ParCool computes this per player at render tick start, including remote players and fade-out.
        final var parkour = holder.getParCoolPlayerAnimator();
        final var pose = parkour.getCurrentTransformation();
        if (pose == null || pose.blendFactor() <= 0 || pose.transformation() == ModelTransform.NO_TRANSFORMATION
                || parkour.isFirstPersonViewPlayer()) return;
        // ParCool skips riders and elytra, and also has a passive creative flight animation.
        if (!player.isAlive() || player.isPassenger() || player.isFallFlying() || player.getAbilities().flying
                || player.isUsingItem()) return;

        // Keep independent upper-body motions (guard, aim, etc.) and attacks on any visible layer.
        final var animator = patch.getClientAnimator();
        final var overlay = animator.currentCompositeMotion();
        if (overlay != animator.currentMotion() && overlay != LivingMotions.NONE) return;
        if (animator.iterVisibleLayersUntilFalse(layer -> layer.isOff()
                || !layer.animationPlayer.getAnimation().get().isMainFrameAnimation())) {
            event.setShouldRender(false);
        }
    }
}
