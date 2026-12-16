package com.bettercontent.bettercompatfixes.client.starcatcher;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RodTipsTest {
    @Test void removesTheViewButKeepsTheAnimatedHandAndModelTransforms() {
        var tips = new RodTips.Frames<Object, Object>();
        var player = new Object();
        var rod = new Object();
        var camera = new Vec3(10_000_000, 64, -500);
        var view = new Matrix4f().rotateY(0.7f).rotateX(-0.3f);
        tips.begin(view, camera);
        // The level renderer mutates this same matrix while drawing the player.
        view.translate(1, 2, 3).rotateZ((float) (Math.PI / 2)).scale(0.5f);
        tips.capture(player, rod, view);
        var offset = tips.lookup(player, rod).subtract(camera);
        assertEquals(1 - 7.5 / 32, offset.x, 1e-5);
        assertEquals(2 + 6.5 / 32, offset.y, 1e-5);
        assertEquals(3, offset.z, 1e-5);
    }

    @Test void bobberDrawnFirstCanOnlyReuseTheSamePlayersSameRodForOneFrame() {
        var tips = new RodTips.Frames<String, String>();
        var identity = new Matrix4f();
        tips.begin(identity, Vec3.ZERO);
        assertNull(tips.lookup("player", "rod"));
        tips.capture("player", "rod", identity);
        var first = tips.lookup("player", "rod");
        assertNotNull(first);
        tips.begin(identity, new Vec3(1, 0, 0));
        assertSame(first, tips.lookup("player", "rod"));
        assertNull(tips.lookup(new String("player"), "rod"));
        assertNull(tips.lookup("player", new String("rod")));
        tips.capture("player", "rod", identity);
        assertEquals(first.add(1, 0, 0), tips.lookup("player", "rod"));
        tips.begin(identity, Vec3.ZERO);
        tips.begin(identity, Vec3.ZERO);
        assertNull(tips.lookup("player", "rod"));
    }

    @Test void changingRodsAndLoggingOutInvalidateOldPositions() {
        var tips = new RodTips.Frames<String, String>();
        var identity = new Matrix4f();
        tips.begin(identity, Vec3.ZERO);
        tips.capture("player", "main", identity);
        tips.capture("peer", "other", identity);
        tips.begin(identity, Vec3.ZERO);
        tips.capture("player", "off", identity);
        assertNull(tips.lookup("player", "main"));
        assertNotNull(tips.lookup("player", "off"));
        assertNotNull(tips.lookup("peer", "other"));
        tips.clear();
        assertNull(tips.lookup("player", "off"));
        assertNull(tips.lookup("peer", "other"));
    }
}
