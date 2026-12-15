package com.bettercontent.bettercompatfixes.mixin.oculus;

import me.jellysquid.mods.sodium.client.render.SodiumWorldRenderer;
import me.jellysquid.mods.sodium.client.render.chunk.RenderSectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = SodiumWorldRenderer.class, remap = false)
public interface MellowWorldRendererAccess {
    @Accessor("renderSectionManager")
    RenderSectionManager betterContent$sectionManager();
}
