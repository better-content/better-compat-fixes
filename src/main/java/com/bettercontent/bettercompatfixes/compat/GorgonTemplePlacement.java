package com.bettercontent.bettercompatfixes.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Ownership check for processor side effects that precede vanilla placement clipping. */
public final class GorgonTemplePlacement {
    private GorgonTemplePlacement() {}

    public static boolean ownsBlock(int chunkX, int chunkZ, BoundingBox bounds, BlockPos pos) {
        return (pos.getX() >> 4) == chunkX && (pos.getZ() >> 4) == chunkZ
                && (bounds == null || bounds.isInside(pos));
    }
}
