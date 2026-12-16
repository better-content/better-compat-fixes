package com.bettercontent.bettercompatfixes.mixin.fowlplay;

import com.bettercontent.bettercompatfixes.compat.FlightTargetChunks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Pseudo
@Mixin(targets = "aqario.fowlplay.common.util.TargetingUtils", remap = false)
public abstract class TargetingUtilsMixin {
    // The argument is only an offset. Check the adjusted world position before the first
    // height/block read; null is Fowl Play's ordinary rejected-candidate result.
    @Inject(method = "tryFindAir", remap = false, require = 1, allow = 1, cancellable = true,
            locals = LocalCapture.CAPTURE_FAILHARD,
            at = @At(value = "INVOKE_ASSIGN", target = "Laqario/fowlplay/common/util/TargetingUtils;shiftPosTowardsFlyHeightRange(Laqario/fowlplay/common/entity/bird/FlyingBirdEntity;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;"))
    private static void betterContent$skipUnloadedFlightTarget(@Coerce Entity bird, @Coerce Object range,
            BlockPos offset, CallbackInfoReturnable<BlockPos> cir, BlockPos adjustedPos) {
        if (bird.level() instanceof ServerLevel level && !FlightTargetChunks.ready(adjustedPos,
                (x, z) -> level.getChunkSource().getChunkNow(x, z) != null)) {
            cir.setReturnValue(null);
        }
    }
}
