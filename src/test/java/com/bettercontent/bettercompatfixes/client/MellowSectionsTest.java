package com.bettercontent.bettercompatfixes.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MellowSectionsTest {
    @Test
    void mixedPassesAndMissingSectionsAreLocalInAllThreeAxes() {
        var grid = new MellowSections();
        grid.reset(12, -1, 64, -17);
        grid.record(-1, 4, -2, 0, 4, 0, 4);  // cutout
        grid.record(0, 4, -2, 0, 0, 1, 0);   // sorted translucent, no opaque faces
        grid.record(-1, 3, -2, 1, 0, 2, 1);  // solid and translucent
        grid.record(-1, 4, -1, 1, 2, 0, 4);  // both face culled
        int n = grid.side;
        int center = (n / 2) * (1 + n + n * n);
        assertEquals(1, grid.cells[center]);
        assertEquals(2, grid.cells[center + 1]);
        assertEquals(3, grid.cells[center - n * n]);
        assertEquals(0, grid.cells[center + n]);
        assertEquals(0, grid.cells[center - 1]);
        grid.reset(12, -1, 64, -17);
        assertArrayEquals(new byte[n * n * n], grid.cells, "unload cannot leave stale coverage");
    }

    @Test
    void paddedCubeCoversFadeBandWithoutWrappingOutsideCells() {
        var grid = new MellowSections();
        for (int distance = 2; distance <= 32; distance++) {
            grid.reset(distance, -16, -1, 31);
            int n = grid.side;
            assertTrue(n >= 2 * (distance + 2) && n <= 72);
            assertEquals(0, n % 8);
            grid.record(-1 + n / 2, -1, 1, 1, 0, 0, -1);
            grid.record(-1, -2 - n / 2, 1, 0, 1, 0, -1);
            grid.record(-1, -1, 1 + n / 2, 0, 0, 1, -1);
            assertArrayEquals(new byte[n * n * n], grid.cells);
        }
    }
}
