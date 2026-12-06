package com.bettercontent.bettercompatfixes.mixin.minecraft;

import com.bettercontent.bettercompatfixes.compat.LadderRun;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Apply after Quark's one-way result modifier. Its vanilla placement, water and slide paths remain native.
@Mixin(value = LadderBlock.class, priority = 900, remap = false)
public abstract class AnchoredLadderMixin {
    @Inject(method = {"canSurvive", "m_7898_"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void bc$anchored(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> ci) {
        if (LadderRun.eligible(state)) ci.setReturnValue(LadderRun.anchored(level, pos, state));
    }

    @Inject(method = {"updateShape", "m_7417_"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void bc$lostVerticalSupport(BlockState state, Direction side, BlockState neighbor, LevelAccessor level,
                                        BlockPos pos, BlockPos neighborPos, CallbackInfoReturnable<BlockState> ci) {
        if (side.getAxis().isVertical() && LadderRun.eligible(state) && !LadderRun.anchored(level, pos, state))
            ci.setReturnValue(Blocks.AIR.defaultBlockState());
    }
}
