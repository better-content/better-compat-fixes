package com.bettercontent.bettercompatfixes.compat;

import net.minecraft.core.BlockPos;

/** Fowl Play's air candidate and the one-block neighborhood checked by vanilla path malus. */
public final class FlightTargetChunks {
    private FlightTargetChunks() {}

    @FunctionalInterface
    public interface Resident {
        boolean test(int chunkX, int chunkZ);
    }

    public static boolean ready(BlockPos target, Resident resident) {
        int minX = (target.getX() - 1) >> 4, maxX = (target.getX() + 1) >> 4;
        int minZ = (target.getZ() - 1) >> 4, maxZ = (target.getZ() + 1) >> 4;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (!resident.test(x, z)) return false;
            }
        }
        return true;
    }
}
