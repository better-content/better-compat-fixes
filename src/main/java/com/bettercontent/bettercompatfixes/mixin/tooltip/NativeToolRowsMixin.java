package com.bettercontent.bettercompatfixes.mixin.tooltip;

import com.bettercontent.bettercompatfixes.client.tooltip.ToolTooltipOwner;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.helper.TooltipUtil;
import slimeknights.tconstruct.library.tools.item.IModifiableDisplay;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

@Mixin(value = TooltipUtil.class, remap = false)
public abstract class NativeToolRowsMixin {
    @Inject(method = "getDefaultInfo", at = @At(value = "INVOKE", target = "Lslimeknights/tconstruct/library/tools/helper/TooltipUtil;addModifierNames(Lnet/minecraft/world/item/ItemStack;Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;Lnet/minecraft/world/entity/player/Player;Ljava/util/List;Lnet/minecraft/world/item/TooltipFlag;)V"))
    private static void bettercontent$statsBeforeModifiers(ItemStack stack, IToolStackView tool, Player player,
            List<Component> rows, TooltipFlag flag, CallbackInfo ci) {
        if (ToolTooltipOwner.isDetached(stack) && stack.getItem() instanceof IModifiableDisplay display) {
            try {
                rows.addAll(display.getStatInformation(tool, player, new ArrayList<>(), TooltipKey.SHIFT, flag));
            } catch (RuntimeException | LinkageError failure) {
                ToolTooltipOwner.warnOnce("native stats " + stack.getItem().getDescriptionId(), failure);
            }
        }
    }

    @WrapOperation(method = "addModifierNames", at = @At(value = "INVOKE", target = "Lslimeknights/tconstruct/library/modifiers/Modifier;getDisplayName(Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;Lslimeknights/tconstruct/library/modifiers/ModifierEntry;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/network/chat/Component;"))
    private static Component bettercontent$describeVisibleModifier(Modifier modifier, IToolStackView tool,
            ModifierEntry entry, RegistryAccess registries, Operation<Component> original, @Local(argsOnly = true) ItemStack stack) {
        Component name = original.call(modifier, tool, entry, registries);
        if (!ToolTooltipOwner.isDetached(stack) || TooltipUtil.isDisplay(stack)) return name;
        try {
            Component description = modifier.getDescription(tool, entry);
            return Component.empty().append(name).append("\n").append(description);
        } catch (RuntimeException | LinkageError failure) {
            ToolTooltipOwner.warnOnce("native description " + entry.getId(), failure);
            return name;
        }
    }
}
