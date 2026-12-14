package com.bettercontent.bettercompatfixes.mixin.thirst;

import dev.ghen.thirst.content.purity.WaterPurity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.momosoftworks.coldsweat.compat.CompatManager$Thirst", remap = false)
public abstract class ColdSweatPurityMixin {
    @Inject(method = "hasPurity", at = @At("HEAD"), cancellable = true, require = 1, allow = 1)
    private static void bc$has(ItemStack stack, CallbackInfoReturnable<Boolean> callback) {
        callback.setReturnValue(WaterPurity.hasPurity(stack));
    }

    @Inject(method = "getPurity", at = @At("HEAD"), cancellable = true, require = 1, allow = 1)
    private static void bc$get(ItemStack stack, CallbackInfoReturnable<Integer> callback) {
        callback.setReturnValue(WaterPurity.getPurity(stack));
    }

    @Inject(method = "setPurity", at = @At("HEAD"), cancellable = true, require = 1, allow = 1)
    private static void bc$set(ItemStack stack, int value, CallbackInfoReturnable<ItemStack> callback) {
        callback.setReturnValue(WaterPurity.addPurity(stack, value));
    }

    @Inject(method = "setPurityFromBlock", at = @At("HEAD"), cancellable = true, require = 1, allow = 1)
    private static void bc$fill(ItemStack stack, BlockPos pos, Level level, CallbackInfoReturnable<ItemStack> callback) {
        callback.setReturnValue(WaterPurity.addPurity(stack, pos, level));
    }
}
