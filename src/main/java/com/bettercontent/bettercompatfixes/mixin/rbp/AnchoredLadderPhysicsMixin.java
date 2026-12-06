package com.bettercontent.bettercompatfixes.mixin.rbp;

import com.bettercontent.bettercompatfixes.compat.LadderRun;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.LadderBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xbigellx.rbp.internal.level.RBPLevel;
import xbigellx.rbp.internal.physics.*;
import xbigellx.rbp.internal.physics.engine.RuleBasedPhysicsEngine;
import xbigellx.realisticphysics.internal.level.block.RPBlockContext;
import xbigellx.realisticphysics.internal.util.ExtendedDirection;

/** Repair only a rung's own FALL verdict; never make a rung a support pillar for other loads. */
@Mixin(value = RuleBasedPhysicsEngine.class, remap = false)
public abstract class AnchoredLadderPhysicsMixin {
    // Immutable NORMAL options; this private identity requests the unmodified verdict at a candidate root.
    @Unique private static final BlockProcessingOptions bc$anchorProbe = new BlockProcessingOptions(BlockProcessingDetail.NORMAL);

    @Inject(method = "processBlock", at = @At("RETURN"), cancellable = true, require = 1)
    private void bc$checkVerticalRun(RBPLevel level, RPBlockContext rung, BlockProcessingOptions options,
                                     Consumer<ProcessedBlock> processed, CallbackInfoReturnable<ProcessedBlockOperation> ci) {
        if (options == bc$anchorProbe || ci.getReturnValue() != ProcessedBlockOperation.FALL || !LadderRun.eligible(rung.blockState())) return;
        var engine = (RuleBasedPhysicsEngine)(Object)this;
        var facing = rung.blockState().getValue(LadderBlock.FACING);
        var back = facing.getOpposite();
        if (!level.chunkExists(new ChunkPos(rung.pos().relative(back)))) return;
        Predicate<BlockPos> hasBacking = p -> {
            var wall = level.getBlockContext(p.relative(back)).blockDefinition();
            return wall != null && wall.physics().supportStrength() > 0
                    && engine.isBlockConnectableToNeighbour(level, level.getBlockContext(p.immutable()), ExtendedDirection.of(back));
        };
        // Every potential anchor gets the ordinary RBP verdict. Two falling rungs cannot vouch for one another.
        if (LadderRun.hasOtherAnchor(rung.pos(), level.getMinSection()*16, level.getMaxSection()*16,
                p -> LadderRun.aligned(level.getBlockState(p), facing), p -> hasBacking.test(p)
                        && engine.processBlock(level, level.getBlockContext(p.immutable()), bc$anchorProbe, ignored -> {}) == ProcessedBlockOperation.NONE)) {
            ci.setReturnValue(ProcessedBlockOperation.NONE);
        }
    }
}
