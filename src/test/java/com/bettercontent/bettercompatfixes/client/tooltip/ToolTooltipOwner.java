package com.bettercontent.bettercompatfixes.client.tooltip;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.fml.ModList;

/** Run the ordinary item/Forge tooltip chain on a detached stack, including other providers. */
public final class ToolTooltipOwner {
    private static final java.util.Set<String> WARNED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final ThreadLocal<ItemStack> ACTIVE = new ThreadLocal<>();
    private ToolTooltipOwner() {}
    public static boolean owns(ItemStack stack) {
        return stack != null && !stack.isEmpty() && supported("tconstruct", "3.11.2.166")
                && NativeTypes.assembled(stack);
    }
    private static final class NativeTypes {
        static boolean assembled(ItemStack stack) {
            return stack.getItem() instanceof slimeknights.tconstruct.library.tools.item.IModifiable;
        }
    }
    public static void warnOnce(String key, Throwable failure) {
        if (WARNED.size() < 512 && WARNED.add(key)) com.mojang.logging.LogUtils.getLogger().warn("Native tooltip unavailable for {}", key, failure);
    }
    static boolean supported(String mod, String version) {
        var mods = ModList.get();
        return mods != null && mods.getModContainerById(mod)
                .map(container -> version.equals(container.getModInfo().getVersion().toString())).orElse(false);
    }
    public static boolean isDetached(ItemStack stack) { return ACTIVE.get() == stack; }
    public static List<Component> render(ItemStack original, Player player, TooltipFlag flag) {
        ItemStack previous = ACTIVE.get();
        ItemStack detached = original.copy();
        ACTIVE.set(detached);
        try {
            return detached.getTooltipLines(player, flag);
        } finally {
            if (previous == null) ACTIVE.remove(); else ACTIVE.set(previous);
        }
    }
}
