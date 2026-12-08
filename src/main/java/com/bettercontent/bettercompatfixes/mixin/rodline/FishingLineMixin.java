package com.bettercontent.bettercompatfixes.mixin.rodline;

import com.bettercontent.bettercompatfixes.client.rodline.RodTips;
import com.wdiscute.starcatcher.StarcatcherTags;
import com.wdiscute.starcatcher.bob.FishingBobRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FishingBobRenderer.class, remap = false)
public abstract class FishingLineMixin {
    @Inject(method = "getPlayerHandPos", at = @At("HEAD"), cancellable = true, require = 1)
    private void bettercompat$attach(Player player, float swing, float partial, CallbackInfoReturnable<Vec3> cir) {
        ItemStack rod = player.getMainHandItem();
        if (!rod.is(StarcatcherTags.RODS)) rod = player.getOffhandItem();
        Vec3 tip = RodTips.lookup(player, rod);
        if (tip != null) cir.setReturnValue(tip);
    }
}
