package com.bettercontent.bettercompatfixes.mixin.iceandfire;

import com.bettercontent.bettercompatfixes.compat.GorgonTemplePlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Vanilla clips template blocks AFTER processing. Ice and Fire clears water directly during processing. */
@Pseudo
@Mixin(targets = "com.github.alexthe666.iceandfire.world.gen.processor.GorgonTempleProcessor", remap = false)
public abstract class GorgonTempleProcessorMixin {
    @Inject(method = "process", at = @At("HEAD"), cancellable = true, require = 1, allow = 1)
    private void betterContentFixes$clipWaterRemoval(LevelReader level, BlockPos origin, BlockPos pivot,
            StructureBlockInfo original, StructureBlockInfo current, StructurePlaceSettings settings,
            StructureTemplate template, CallbackInfoReturnable<StructureBlockInfo> callback) {
        if (!(level instanceof WorldGenRegion region)) return;
        var center = region.getCenter();
        if (!GorgonTemplePlacement.ownsBlock(center.x, center.z, settings.getBoundingBox(), current.pos())) {
            // The owner chunk runs its own pass. Preserve the entry for later processors and vanilla clipping.
            callback.setReturnValue(current);
        }
    }
}
