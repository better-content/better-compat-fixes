package com.bettercontent.bettercompatfixes.mixin.thirst;

import com.momosoftworks.coldsweat.util.registries.ModItems;
import dev.ghen.thirst.content.purity.ContainerWithPurity;
import dev.ghen.thirst.foundation.common.event.RegisterThirstValueEvent;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Exact 2.4.5 / 1.4.0 pair only. Leave THIRST_LOADED false: its listener links cn.mlus, not dev.ghen. */
@Mixin(targets = "com.momosoftworks.coldsweat.compat.CompatManager", remap = false)
public abstract class ColdSweatWaterMixin {
    // The plugin already identified dev.ghen 1.4.0. Select our adapter rather
    // than probing that installation as if it were the unrelated cn.mlus API.
    @Redirect(method = "<clinit>", require = 1, allow = 1,
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=thirst"),
                    to = @At(value = "FIELD", target = "Lcom/momosoftworks/coldsweat/compat/CompatManager;THIRST_LOADED:Z")),
            at = @At(value = "INVOKE", target = "Lcom/momosoftworks/coldsweat/compat/CompatManager;modLoaded(Ljava/lang/String;Ljava/lang/String;)Z"))
    private static boolean bc$usePinnedWaterAdapter(String mod, String minimum) {
        if (!"thirst".equals(mod) || !"1.20.1-3.0.0".equals(minimum)) {
            throw new IllegalStateException("Unexpected Cold Sweat Thirst adapter contract");
        }
        com.mojang.logging.LogUtils.getLogger().info("Cold Sweat: using dev.ghen Thirst 1.4.0 adapter instead of cn.mlus 3.0.0");
        return false;
    }

    @Inject(method = "registerEventHandlers", at = @At("TAIL"), require = 1, allow = 1)
    private static void bc$registerWaterskins(CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.addListener((RegisterThirstValueEvent event) -> {
            event.addDrink(ModItems.FILLED_WATERSKIN, 6, 3);
            event.addContainer(new ContainerWithPurity(ModItems.WATERSKIN.getDefaultInstance(),
                    ModItems.FILLED_WATERSKIN.getDefaultInstance()));
        });
    }

    // The boiler and waterskin query this accessor, not the native listener's private field.
    @Inject(method = "isThirstLoaded", at = @At("RETURN"), cancellable = true, require = 1, allow = 1)
    private static void bc$hasWaterAdapter(CallbackInfoReturnable<Boolean> callback) {
        callback.setReturnValue(true);
    }
}
