package com.bettercontent.bettercompatfixes.compat;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

public final class ButcherKnifeDurability {
    private static final ResourceLocation BUTCHER_KNIFE =
            ResourceLocation.fromNamespaceAndPath("additionalweaponry", "butcher_knife");

    private static final TagKey<Block> CUT_TARGETS = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("kubejs", "butcher_knife_cuts"));

    private ButcherKnifeDurability() {
    }

    /** Called only at TCon's native damageAnimated invocation after a successful removal.
     *  Instant breaks can have zero base damage; modifiers and break signaling remain owned by TCon. */
    public static int nativeCutDamage(int nativeDamage, ItemStack tool, BlockState cut, ServerPlayer player) {
        if ((nativeDamage != 0 && nativeDamage != 1) || player == null || player.isCreative() || player.getMainHandItem() != tool
                || !BUTCHER_KNIFE.equals(ForgeRegistries.ITEMS.getKey(tool.getItem()))) return nativeDamage;
        return cut.is(CUT_TARGETS) ? 3 : nativeDamage;
    }
}
