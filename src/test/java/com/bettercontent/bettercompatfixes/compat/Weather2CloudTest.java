package com.bettercontent.bettercompatfixes.compat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Weather2CloudTest {
    @Test
    void nearbyCloudsKeepTheirDepth() {
        assertEquals(1.0F, Weather2Cloud.scale(0, 768));
        assertEquals(1.0F, Weather2Cloud.scale(512, 768));
    }

    @Test
    void stormVisibleAtTheEdgeAlsoFitsWhenFacingItDirectly() {
        // At 12 chunks a 950-block storm clears the far plane only at an angle without the fix.
        double far = 768;
        assertTrue(950 * Math.cos(Math.toRadians(42)) < far);
        for (double distance : new double[]{950, 3700, 4096}) {
            float scale = Weather2Cloud.scale(distance, (float) far);
            assertTrue(scale > 0 && distance * scale < far);
            assertEquals(64 / distance, (64 * scale) / (distance * scale), 1e-7);
        }
    }
}
