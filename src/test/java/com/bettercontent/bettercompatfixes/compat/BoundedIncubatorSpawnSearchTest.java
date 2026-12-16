package com.bettercontent.bettercompatfixes.compat;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class BoundedIncubatorSpawnSearchTest {
    @Test void unloadedChunksAreNeverInspectedOrGeneratedAndBudgetIsFinite() {
        AtomicInteger checks = new AtomicInteger();
        BoundedIncubatorSpawnSearch.WorldProbe unloaded = new BoundedIncubatorSpawnSearch.WorldProbe() {
            @Override public boolean loaded(BlockPos pos) { checks.incrementAndGet(); return false; }
            @Override public boolean flesh(BlockPos pos) { fail("unloaded block state was read"); return false; }
            @Override public boolean clear(BlockPos pos) { fail("unloaded block state was read"); return false; }
        };
        assertNull(BoundedIncubatorSpawnSearch.find(BlockPos.ZERO, 125, new Random(1), unloaded));
        assertEquals(BoundedIncubatorSpawnSearch.MAX_PROBES, checks.get());
    }

    @Test void missingNeighborChunkPreventsEveryBlockStateReadAtBothSearchRadii() {
        for (int radius : new int[] {75, 125}) {
            AtomicInteger loadedChecks = new AtomicInteger();
            BoundedIncubatorSpawnSearch.WorldProbe missingEastChunk = new BoundedIncubatorSpawnSearch.WorldProbe() {
                @Override public boolean loaded(BlockPos pos) {
                    loadedChecks.incrementAndGet();
                    // Base x=15 is loaded, but east clearance x=16 enters an absent chunk.
                    return pos.getX() < 16;
                }
                @Override public boolean flesh(BlockPos pos) { fail("block state read before all neighbors loaded"); return false; }
                @Override public boolean clear(BlockPos pos) { fail("block state read before all neighbors loaded"); return false; }
            };
            Random center = new Random(0) {
                @Override public int nextInt(int bound) { return bound / 2; }
            };
            assertNull(BoundedIncubatorSpawnSearch.find(new BlockPos(15, 64, 0), radius, center, missingEastChunk));
            assertEquals(5 * BoundedIncubatorSpawnSearch.MAX_PROBES, loadedChecks.get());
        }
    }

    @Test void candidateRemainsOnFleshWithinOriginalEnvelopeWithClearSpawnSpace() {
        AtomicInteger fleshChecks = new AtomicInteger();
        BoundedIncubatorSpawnSearch.WorldProbe loaded = new BoundedIncubatorSpawnSearch.WorldProbe() {
            @Override public boolean loaded(BlockPos pos) { return Math.abs(pos.getX()) <= 126 && Math.abs(pos.getZ()) <= 126; }
            @Override public boolean flesh(BlockPos pos) {
                fleshChecks.incrementAndGet();
                return pos.getY() == 0 && pos.getX() % 2 == 0;
            }
            @Override public boolean clear(BlockPos pos) { return pos.getY() == 1; }
        };
        BlockPos candidate = BoundedIncubatorSpawnSearch.find(BlockPos.ZERO, 75, new Random(19), loaded);
        assertNotNull(candidate);
        assertEquals(0, candidate.getY());
        assertEquals(0, candidate.getX() % 2);
        assertTrue(Math.abs(candidate.getX()) <= 75 && Math.abs(candidate.getZ()) <= 75);
        assertTrue(fleshChecks.get() <= BoundedIncubatorSpawnSearch.MAX_PROBES);
        assertThrows(IllegalArgumentException.class, () ->
            BoundedIncubatorSpawnSearch.find(BlockPos.ZERO, 126, new Random(1), loaded));
    }
}
