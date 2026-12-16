package com.bettercontent.bettercompatfixes.mixin.weather2;

import com.bettercontent.bettercompatfixes.compat.Weather2Cloud;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "weather2.weathersystem.storm.StormObject", remap = false)
public abstract class CloudParticleRangeMixin {
    // The first List.add in 2.8.3 is listParticlesCloud, before ground and funnel particles.
    @ModifyArg(method = "tickClient()V", index = 0, require = 1, remap = false,
            at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 0, remap = false))
    private Object better_compat_fixes$markCloudParticle(Object particle) {
        if (particle instanceof Weather2Cloud cloud) cloud.better_compat_fixes$markCloud();
        return particle;
    }

    // Weather2 2.8.3 shares its 512-block limit across clouds, ground and funnel particles.
    // Only the first distance comparison is for clouds. Scale its input, not the shared limit.
    @WrapOperation(method = "tickClient()V", remap = false, require = 1, allow = 1, at = {
            @At(value = "INVOKE", ordinal = 0, remap = false,
                    target = "Lnet/minecraft/world/phys/Vec3;distanceTo(Lnet/minecraft/world/phys/Vec3;)D"),
            @At(value = "INVOKE", ordinal = 0, remap = false,
                    target = "Lnet/minecraft/world/phys/Vec3;m_82554_(Lnet/minecraft/world/phys/Vec3;)D")
    })
    private double better_compat_fixes$cloudSpawnDistance(Vec3 particle, Vec3 viewer, Operation<Double> original) {
        return original.call(particle, viewer) * (512.0 / 4096.0);
    }
}
