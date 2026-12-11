package com.bettercontent.bettercompatfixes.client;

import com.bettercontent.bettercompatfixes.compat.DeepVoidFallBoundary;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL11;

@Mod.EventBusSubscriber(modid = "better_compat_fixes", value = Dist.CLIENT)
public final class VoidBackdropRenderer {
    private VoidBackdropRenderer() {}

    @SubscribeEvent
    public static void afterSky(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.level.dimension() != Level.OVERWORLD) return;
        double planeY = DeepVoidFallBoundary.threshold(mc.level.getMinBuildHeight()) - 1;
        float y = (float) (planeY - event.getCamera().getPosition().y);
        if (y >= 0) return;

        // Camera-relative X/Z keeps the backdrop local without scanning or tracking chunks.
        float r = mc.options.getEffectiveRenderDistance() * 16f;
        var pose = event.getPoseStack().last().pose();
        var previousShader = RenderSystem.getShader();
        boolean depthWrite = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        try {
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            var buffer = Tesselator.getInstance().getBuilder();
            buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            buffer.vertex(pose, -r, y, -r).color(0, 0, 0, 255).endVertex();
            buffer.vertex(pose, -r, y,  r).color(0, 0, 0, 255).endVertex();
            buffer.vertex(pose,  r, y,  r).color(0, 0, 0, 255).endVertex();
            buffer.vertex(pose,  r, y, -r).color(0, 0, 0, 255).endVertex();
            BufferUploader.drawWithShader(buffer.end());
        } finally {
            RenderSystem.depthMask(depthWrite);
            RenderSystem.setShader(() -> previousShader);
        }
    }
}
