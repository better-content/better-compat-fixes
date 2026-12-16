package com.bettercontent.bettercompatfixes.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FlightTargetChunksTest {
    @Test void interiorProbesOnlyTheDestinationAndRejectsAnAbsentChunk() {
        var target = new BlockPos(-18, 90, 54);
        var visited = new HashSet<ChunkPos>();
        assertTrue(FlightTargetChunks.ready(target, (x, z) -> visited.add(new ChunkPos(x, z))));
        assertEquals(Set.of(new ChunkPos(-2, 3)), visited);
        assertFalse(FlightTargetChunks.ready(target, (x, z) -> false));
    }

    @Test void malusChecksCanCrossBothEdgesIncludingNegativeCoordinates() {
        var target = new BlockPos(15, 70, -16);
        var touching = Set.of(new ChunkPos(0, -1), new ChunkPos(1, -1),
                new ChunkPos(0, -2), new ChunkPos(1, -2));
        for (var missing : touching) {
            assertFalse(FlightTargetChunks.ready(target, (x, z) -> !missing.equals(new ChunkPos(x, z))));
        }
        assertTrue(FlightTargetChunks.ready(target, (x, z) -> touching.contains(new ChunkPos(x, z))));
    }
}
