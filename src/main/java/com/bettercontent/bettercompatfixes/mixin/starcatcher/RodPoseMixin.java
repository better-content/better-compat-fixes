package com.bettercontent.bettercompatfixes.mixin.starcatcher;

import com.bettercontent.bettercompatfixes.client.starcatcher.RodTips;
import com.mojang.blaze3d.vertex.PoseStack;
import com.wdiscute.starcatcher.SCTags;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.item.RenderItemBase;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

@Mixin(value = RenderItemBase.class, remap = false)
public abstract class RodPoseMixin {
    // Epic Fight has applied the hand joint, but hasn't drawn or popped the item yet.
    @Inject(method = "renderItemInHand", at = @At(value = "FIELD",
            target = "Lyesman/epicfight/client/renderer/patched/item/RenderItemBase;itemInHandRenderer:Lnet/minecraft/client/renderer/ItemInHandRenderer;"),
            require = 1, allow = 1)
    private void bettercompat$captureRod(ItemStack item, LivingEntityPatch<?> patch, InteractionHand hand,
            OpenMatrix4f[] joints, MultiBufferSource buffers, PoseStack pose, int light, float partial, CallbackInfo ci) {
        if (!(patch instanceof PlayerPatch<?> playerPatch) || !playerPatch.isEpicFightMode() || !item.is(SCTags.RODS)) return;
        var player = playerPatch.getOriginal();
        // Starcatcher prefers the main hand when both hold rods.
        if (hand == InteractionHand.OFF_HAND && player.getMainHandItem().is(SCTags.RODS)) return;
        RodTips.capture(player, item, hand, pose);
    }
}
