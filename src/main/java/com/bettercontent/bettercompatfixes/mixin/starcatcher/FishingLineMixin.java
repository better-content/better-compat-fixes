package com.bettercontent.bettercompatfixes.mixin.starcatcher;

import com.bettercontent.bettercompatfixes.client.starcatcher.RodTips;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.bobentity.FishingBobRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FishingBobRenderer.class, remap = false)
public abstract class FishingLineMixin {
    @Inject(method = "getPlayerHandPos", at = @At("HEAD"), cancellable = true, require = 1, allow = 1)
    private void bettercompat$attachLine(Player player, float swing, float partial, CallbackInfoReturnable<Vec3> cir) {
        ItemStack rod = player.getMainHandItem();
        if (!rod.is(SCTags.RODS)) {
            rod = player.getOffhandItem();
            if (!rod.is(SCTags.RODS)) return;
        }
        Vec3 tip = RodTips.lookup(player, rod);
        if (tip != null) cir.setReturnValue(tip);
    }
}
