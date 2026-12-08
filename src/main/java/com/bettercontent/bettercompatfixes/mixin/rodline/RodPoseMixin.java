package com.bettercontent.bettercompatfixes.mixin.rodline;

import com.bettercontent.bettercompatfixes.client.rodline.RodTips;
import com.mojang.blaze3d.vertex.PoseStack;
import com.wdiscute.starcatcher.StarcatcherTags;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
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
    // After mulStack applied the actual hand joint, before the vanilla held-item draw.
    @Inject(method = "renderItemInHand", at = @At(value = "FIELD", target = "Lyesman/epicfight/client/renderer/patched/item/RenderItemBase;itemInHandRenderer:Lnet/minecraft/client/renderer/ItemInHandRenderer;"), require = 1)
    private void bettercompat$capture(ItemStack item, LivingEntityPatch<?> patch, InteractionHand hand,
            OpenMatrix4f[] joints, MultiBufferSource buffers, PoseStack pose, int light, float partial, CallbackInfo ci) {
        if (patch instanceof PlayerPatch<?> playerPatch && playerPatch.isEpicFightMode() && item.is(StarcatcherTags.RODS)) {
            Player p = playerPatch.getOriginal();
            if (hand == InteractionHand.MAIN_HAND || !p.getMainHandItem().is(StarcatcherTags.RODS))
                RodTips.capture(p, item, hand, pose);
        }
    }
}
