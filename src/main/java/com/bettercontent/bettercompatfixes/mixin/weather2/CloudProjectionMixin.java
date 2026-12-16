package com.bettercontent.bettercompatfixes.mixin.weather2;

import com.bettercontent.bettercompatfixes.compat.Weather2Cloud;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "extendedrenderer.particle.entity.EntityRotFX", remap = false)
public abstract class CloudProjectionMixin implements Weather2Cloud {
    @Unique private boolean better_compat_fixes$cloud;

    @Override
    public void better_compat_fixes$markCloud() {
        better_compat_fixes$cloud = true;
    }

    // Weather2 tests visibility before drawing. Project only the returned render bounds,
    // leaving the particle's world position, motion and collision box untouched.
    @Inject(method = "getBoundingBoxForRender(F)Lnet/minecraft/world/phys/AABB;", at = @At("RETURN"),
            cancellable = true, remap = false, require = 1)
    private void better_compat_fixes$cloudBounds(float partialTick, CallbackInfoReturnable<AABB> result) {
        if (!better_compat_fixes$cloud) return;
        var renderer = Minecraft.getInstance().gameRenderer;
        Vec3 eye = renderer.getMainCamera().getPosition();
        AABB box = result.getReturnValue();
        float scale = Weather2Cloud.scale(box.getCenter().distanceTo(eye), renderer.getDepthFar());
        if (scale < 1.0F) {
            result.setReturnValue(new AABB(
                    eye.x + (box.minX - eye.x) * scale, eye.y + (box.minY - eye.y) * scale, eye.z + (box.minZ - eye.z) * scale,
                    eye.x + (box.maxX - eye.x) * scale, eye.y + (box.maxY - eye.y) * scale, eye.z + (box.maxZ - eye.z) * scale));
        }
    }

    // Scale all four camera-relative vertices about the eye by the same factor. This
    // keeps angular size and bearing constant as the camera turns, even past vanilla depth.
    @WrapOperation(method = {"render", "m_5744_"}, remap = false, require = 1, allow = 1,
            at = @At(value = "INVOKE", target = "Lorg/joml/Vector3f;add(FFF)Lorg/joml/Vector3f;", remap = false))
    private Vector3f better_compat_fixes$cloudVertex(Vector3f corner, float x, float y, float z, Operation<Vector3f> original) {
        Vector3f vertex = original.call(corner, x, y, z);
        if (!better_compat_fixes$cloud) return vertex;
        float scale = Weather2Cloud.scale(Vector3f.length(x, y, z), Minecraft.getInstance().gameRenderer.getDepthFar());
        return scale == 1.0F ? vertex : vertex.mul(scale);
    }
}
