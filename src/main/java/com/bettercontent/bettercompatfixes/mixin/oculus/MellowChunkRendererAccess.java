package com.bettercontent.bettercompatfixes.mixin.oculus;

import me.jellysquid.mods.sodium.client.render.chunk.DefaultChunkRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = DefaultChunkRenderer.class, remap = false)
public interface MellowChunkRendererAccess {
    @Invoker("getVisibleFaces")
    static int betterContent$visibleFaces(int x, int y, int z, int sectionX, int sectionY, int sectionZ) {
        throw new AssertionError();
    }
}
