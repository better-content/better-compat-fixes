package com.bettercontent.bettercompatfixes.mixin.chunksfadein;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Preserve native texture cleanup on dimension changes using Minecraft 1.20.1's LWJGL 3.3.1 ABI. */
@Pseudo
@Mixin(targets = "com.koteinik.chunksfadein.compat.dh.LodMaskTexture", remap = false)
abstract class LodMaskTextureMixin {
    @Redirect(method = "cleanup()V", at = @At(value = "INVOKE",
            target = "Lorg/lwjgl/system/MemoryUtil;memFree(Ljava/nio/ByteBuffer;)V"), require = 1)
    private void bettercompatfixes$freeMaskBuffer(ByteBuffer buffer) {
        MemoryUtil.memFree((Buffer) buffer);
    }
}
