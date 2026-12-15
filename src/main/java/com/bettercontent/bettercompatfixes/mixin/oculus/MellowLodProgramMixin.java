package com.bettercontent.bettercompatfixes.mixin.oculus;

import com.bettercontent.bettercompatfixes.client.MellowSectionTexture;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.irisshaders.iris.gl.program.ProgramSamplers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.irisshaders.iris.compat.dh.IrisLodRenderProgram", remap = false)
public abstract class MellowLodProgramMixin {
    @Unique private MellowSectionTexture betterContent$sections;

    // Let Oculus allocate the texture unit and update it at fillUniformData, not per LOD tile.
    @WrapOperation(method = "<init>", require = 1, allow = 1, remap = false,
            at = @At(value = "INVOKE", target = "Lnet/irisshaders/iris/gl/program/ProgramSamplers$Builder;build()Lnet/irisshaders/iris/gl/program/ProgramSamplers;"))
    private ProgramSamplers betterContent$registerSections(ProgramSamplers.Builder builder,
                                                          Operation<ProgramSamplers> original) {
        if (builder.hasSampler("bcVanillaSections")) {
            betterContent$sections = new MellowSectionTexture();
            builder.addDynamicSampler(betterContent$sections, "bcVanillaSections");
        }
        return original.call(builder);
    }

    @Inject(method = "free()V", at = @At("HEAD"), require = 1, allow = 1, remap = false)
    private void betterContent$releaseSections(CallbackInfo ci) {
        if (betterContent$sections != null) {
            betterContent$sections.close();
            betterContent$sections = null;
        }
    }
}
