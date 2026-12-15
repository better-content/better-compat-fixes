package com.bettercontent.bettercompatfixes.client;

import java.util.Arrays;

/** R8: bit 0 = solid/cutout, bit 1 = translucent. X across, then Z rows, then Y slabs. */
final class MellowSections {
    private int originX, originY, originZ;
    int side;
    byte[] cells;

    void reset(int viewChunks, int cameraX, int cameraY, int cameraZ) {
        // One cell of margin at each end, padded for any GL unpack alignment.
        int size = ((Math.min(32, Math.max(2, viewChunks)) + 2) * 2 + 7) & ~7;
        if (size != side) {
            side = size;
            cells = new byte[side * side * side];
        } else {
            Arrays.fill(cells, (byte) 0);
        }
        originX = (cameraX >> 4) - side / 2;
        originY = (cameraY >> 4) - side / 2;
        originZ = (cameraZ >> 4) - side / 2;
    }

    void record(int sectionX, int sectionY, int sectionZ, int solid, int cutout, int translucent, int visibleFaces) {
        int x = sectionX - originX, y = sectionY - originY, z = sectionZ - originZ;
        if (x < 0 || x >= side || y < 0 || y >= side || z < 0 || z >= side) return;
        int terrain = ((solid | cutout) & visibleFaces) == 0 ? 0 : 1;
        cells[x + side * (z + side * y)] = (byte) (terrain | (translucent == 0 ? 0 : 2));
    }
}
