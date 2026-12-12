package com.bettercontent.bettercompatfixes.client;

import com.bettercontent.bettercompatfixes.BetterContentFixes;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.api.client.camera.EpicFightCameraAPI;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;

@Mod.EventBusSubscriber(modid = BetterContentFixes.MOD_ID, value = Dist.CLIENT)
public final class MeleeRangeCrosshair {
    private static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/icons.png");
    private static Entity lastTarget;
    private static ItemStack lastStack;
    private static int lastTick;
    private static boolean lastResult, warned;
    private MeleeRangeCrosshair() {}

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        lastTarget = null;
        lastStack = null;
        warned = false;
    }

    @SubscribeEvent public static void draw(RenderGuiOverlayEvent.Post event) {
        if (!VanillaGuiOverlay.CROSSHAIR.id().equals(event.getOverlay().id())) return;
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || player != mc.getCameraEntity() || mc.screen != null || mc.options.hideGui
                || mc.options.renderDebug || player.isSpectator() || !player.isAlive() || player.isUsingItem()) return;
        boolean epic = ModList.get().isLoaded("epicfight") && Epic.battle();
        if (!mc.options.getCameraType().isFirstPerson() && !(epic && Epic.tps())) return;
        HitResult pick = epic ? Epic.pick() : mc.hitResult;
        if (!(pick instanceof EntityHitResult hit)) {
            lastTarget = null;
            lastStack = null;
            return;
        }
        var target = hit.getEntity();
        var owner = target instanceof PartEntity<?> part ? part.getParent() : target;
        if (!(owner instanceof LivingEntity living) || living == player || !living.isAlive() || !living.isAttackable()
                || living.isSpectator() || player.isAlliedTo(living) || living.isInvisibleTo(player)
                || (living instanceof Player other && !player.canHarmPlayer(other))) return;
        if (epic) {
            if (lastTarget != target || lastTick != player.tickCount || lastStack != player.getMainHandItem()) {
                lastTarget = target;
                lastTick = player.tickCount;
                lastStack = player.getMainHandItem();
                lastResult = false;
                // TPS camera may be around a corner even when the player's attack is obstructed.
                if (mc.level.clip(new ClipContext(player.getEyePosition(), hit.getLocation(), ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS) {
                    try { lastResult = Epic.reaches(target); }
                    catch (RuntimeException ex) { // unknown addon pose: no false positive, no broken HUD
                        if (!warned) com.mojang.logging.LogUtils.getLogger().warn("Cannot preview melee collision", ex);
                        warned = true;
                    }
                }
            }
            if (!lastResult) return;
        } else if (!player.canReach(target, 0)) return;

        // Only overpaint the native crosshair glyph. Leave attack cooldown and other overlays alone.
        var g = event.getGuiGraphics();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.setColor(1, 0, 0, 1);
        try { g.blit(ICONS, (g.guiWidth() - 15) / 2, (g.guiHeight() - 15) / 2, 0, 0, 15, 15); }
        finally { g.setColor(1, 1, 1, 1); RenderSystem.disableBlend(); }
    }

    /** Keep the optional EF dependency out of the Forge subscriber's class signature. */
    private static final class Epic {
        static boolean battle() {
            var patch = EpicFightCapabilities.getLocalPlayerPatch(Minecraft.getInstance().player);
            return patch != null && patch.isEpicFightMode();
        }
        static boolean tps() { return EpicFightCameraAPI.getInstance().isTPSMode(); }
        static HitResult pick() { return EpicFightCameraAPI.getInstance().getCrosshairHitResult(); }
        static boolean reaches(Entity target) {
            return EpicMeleePreview.reaches(EpicFightCapabilities.getLocalPlayerPatch(Minecraft.getInstance().player), target);
        }
    }
}
