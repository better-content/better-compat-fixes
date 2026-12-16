package com.bettercontent.bettercompatfixes.mixin.oculus;

import com.llamalad7.mixinextras.sugar.Local;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** DH 3.4.1 marks submerged plants as WATER but can give their coarse boxes opaque cutout colors. */
@Mixin(targets = "com.seibel.distanthorizons.core.dataObjects.transformers.FullDataToRenderDataTransformer", remap = false)
public abstract class MellowAquaticPlantMixin {
    // After DH's model exemption, before its surface-only test. Use the native tinted-water
    // path for the whole plant, including kelp stems, in both color and top-face selection.
    @Inject(method = "isReplacedWithWater", at = @At(value = "INVOKE", target =
            "Lcom/seibel/distanthorizons/core/wrapperInterfaces/IWrapperFactory;getWaterSubsurfaceReplacementBlocks("
                    + "Lcom/seibel/distanthorizons/core/wrapperInterfaces/world/ILevelWrapper;)Lit/unimi/dsi/fastutil/objects/ObjectOpenHashSet;"),
            cancellable = true, remap = false, require = 1, allow = 1)
    private static void betterContent$submergedPlants(CallbackInfoReturnable<Boolean> result,
                                                       @Local IBlockStateWrapper block) {
        if (block.isLiquid() && block.getWrappedMcObject() instanceof BlockState state
                && (state.is(Blocks.KELP) || state.is(Blocks.KELP_PLANT)
                || state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS))) {
            result.setReturnValue(true);
        }
    }
}
