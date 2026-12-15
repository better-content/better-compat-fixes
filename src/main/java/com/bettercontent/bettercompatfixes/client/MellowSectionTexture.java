package com.bettercontent.bettercompatfixes.client;

import com.bettercontent.bettercompatfixes.mixin.oculus.MellowChunkRendererAccess;
import com.bettercontent.bettercompatfixes.mixin.oculus.MellowWorldRendererAccess;
import com.mojang.blaze3d.platform.TextureUtil;
import me.jellysquid.mods.sodium.client.SodiumClientMod;
import me.jellysquid.mods.sodium.client.render.SodiumWorldRenderer;
import me.jellysquid.mods.sodium.client.render.chunk.RenderSectionManager;
import me.jellysquid.mods.sodium.client.render.chunk.data.SectionRenderDataStorage;
import me.jellysquid.mods.sodium.client.render.chunk.data.SectionRenderDataUnsafe;
import me.jellysquid.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import me.jellysquid.mods.sodium.client.render.viewport.CameraTransform;
import net.irisshaders.iris.shadows.ShadowRenderingState;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL33C;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.function.IntSupplier;

/** Per DH program, render thread only. No world references or previous-frame visibility decisions. */
public final class MellowSectionTexture implements IntSupplier, AutoCloseable {
    private final MellowSections sections = new MellowSections();
    private byte[] uploaded;
    private ByteBuffer pixels;
    private int texture;

    @Override
    public int getAsInt() {
        if (ShadowRenderingState.areShadowsCurrentlyBeingRendered()) return 0;
        var client = Minecraft.getInstance();
        var renderer = SodiumWorldRenderer.instanceNullable();
        if (renderer == null || client.level == null) return 0;
        var manager = ((MellowWorldRendererAccess) (Object) renderer).betterContent$sectionManager();
        if (manager == null) return 0;
        var pos = client.gameRenderer.getMainCamera().getPosition();
        sections.reset(client.options.getEffectiveRenderDistance(), Mth.floor(pos.x), Mth.floor(pos.y), Mth.floor(pos.z));
        collect(manager, new CameraTransform(pos.x, pos.y, pos.z));
        if (!Arrays.equals(uploaded, sections.cells)) upload();
        return texture;
    }

    private void collect(RenderSectionManager manager, CameraTransform camera) {
        // Mirror DefaultChunkRenderer.fillCommandBuffer, including its sorted-pass exception.
        boolean cull = SodiumClientMod.options().performance.useBlockFaceCulling;
        boolean cullTranslucent = cull && !DefaultTerrainRenderPasses.TRANSLUCENT.isSorted();
        var lists = manager.getRenderLists().iterator();
        while (lists.hasNext()) {
            var list = lists.next();
            var indices = list.sectionsWithGeometryIterator(false);
            if (indices == null) continue;
            var region = list.getRegion();
            var solid = region.getStorage(DefaultTerrainRenderPasses.SOLID);
            var cutout = region.getStorage(DefaultTerrainRenderPasses.CUTOUT);
            var translucent = region.getStorage(DefaultTerrainRenderPasses.TRANSLUCENT);
            while (indices.hasNext()) {
                int i = indices.nextByteAsInt();
                var section = region.getSection(i);
                if (section == null || !section.isBuilt()) continue;
                int x = section.getChunkX(), y = section.getChunkY(), z = section.getChunkZ();
                int faces = cull ? MellowChunkRendererAccess.betterContent$visibleFaces(
                        camera.intX, camera.intY, camera.intZ, x, y, z) : -1;
                sections.record(x, y, z, slices(solid, i), slices(cutout, i),
                        slices(translucent, i) & (cullTranslucent ? faces : -1), faces);
            }
        }
    }

    private static int slices(SectionRenderDataStorage storage, int index) {
        return storage == null ? 0 : SectionRenderDataUnsafe.getSliceMask(storage.getDataPointer(index));
    }

    private void upload() {
        boolean resize = uploaded == null || uploaded.length != sections.cells.length;
        if (resize) {
            uploaded = new byte[sections.cells.length];
            pixels = BufferUtils.createByteBuffer(uploaded.length);
        }
        pixels.clear().put(sections.cells).flip();
        if (texture == 0) texture = TextureUtil.generateTextureId();
        // The supplier runs while Oculus is binding other samplers. Leave that binding intact.
        int previous = GL33C.glGetInteger(GL33C.GL_TEXTURE_BINDING_2D);
        int rowLength = GL33C.glGetInteger(GL33C.GL_UNPACK_ROW_LENGTH);
        int skipRows = GL33C.glGetInteger(GL33C.GL_UNPACK_SKIP_ROWS);
        int skipPixels = GL33C.glGetInteger(GL33C.GL_UNPACK_SKIP_PIXELS);
        try {
            GL33C.glBindTexture(GL33C.GL_TEXTURE_2D, texture);
            GL33C.glPixelStorei(GL33C.GL_UNPACK_ROW_LENGTH, 0);
            GL33C.glPixelStorei(GL33C.GL_UNPACK_SKIP_ROWS, 0);
            GL33C.glPixelStorei(GL33C.GL_UNPACK_SKIP_PIXELS, 0);
            int side = sections.side;
            if (resize) {
                GL33C.glTexParameteri(GL33C.GL_TEXTURE_2D, GL33C.GL_TEXTURE_MIN_FILTER, GL33C.GL_NEAREST);
                GL33C.glTexParameteri(GL33C.GL_TEXTURE_2D, GL33C.GL_TEXTURE_MAG_FILTER, GL33C.GL_NEAREST);
                GL33C.glTexImage2D(GL33C.GL_TEXTURE_2D, 0, GL33C.GL_R8, side, side * side, 0,
                        GL33C.GL_RED, GL33C.GL_UNSIGNED_BYTE, pixels);
            } else {
                GL33C.glTexSubImage2D(GL33C.GL_TEXTURE_2D, 0, 0, 0, side, side * side,
                        GL33C.GL_RED, GL33C.GL_UNSIGNED_BYTE, pixels);
            }
            System.arraycopy(sections.cells, 0, uploaded, 0, uploaded.length);
        } finally {
            GL33C.glPixelStorei(GL33C.GL_UNPACK_ROW_LENGTH, rowLength);
            GL33C.glPixelStorei(GL33C.GL_UNPACK_SKIP_ROWS, skipRows);
            GL33C.glPixelStorei(GL33C.GL_UNPACK_SKIP_PIXELS, skipPixels);
            GL33C.glBindTexture(GL33C.GL_TEXTURE_2D, previous);
        }
    }

    @Override
    public void close() {
        if (texture != 0) TextureUtil.releaseTextureId(texture);
        texture = 0;
        uploaded = null;
        pixels = null;
    }
}
