package com.bettercontent.bettercompatfixes.gametest;

import com.bettercontent.bettercompatfixes.BetterContentFixes;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxContainer;
import com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxMenu;
import com.wdiscute.starcatcher.registry.tackleskin.BaseTackleSkin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/** Actual optional provider/common-setup native fixture; not full-pack acceptance. */
@PrefixGameTestTemplate(false)
public final class SpoilageReuseGameTests {
    @GameTest(templateNamespace = BetterContentFixes.MOD_ID, template = "empty")
    public static void produceBridgeConsumesAndProducesNativeFertilizer(GameTestHelper helper) {
        var id = new ResourceLocation("better_industrial_heat", "spoiled_produce");
        if (assertHeatProfile(helper)) { helper.succeed(); return; }
        var item = ForgeRegistries.ITEMS.getValue(id);
        var map = net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES;
        helper.assertTrue(map.containsKey(item) && map.getFloat(item) == .65f,
                "Production common setup must register actual spoiled produce at 65% compost chance");
        {
            var pos = helper.absolutePos(new BlockPos(2, 1, 2));
            var state = Blocks.COMPOSTER.defaultBlockState();
            helper.getLevel().setBlockAndUpdate(pos, state);
            var stack = new ItemStack(item, 2);
            var filled = net.minecraft.world.level.block.ComposterBlock.insertItem(null, state, helper.getLevel(), stack, pos);
            helper.assertTrue(stack.getCount() == 1 && filled.getValue(net.minecraft.world.level.block.ComposterBlock.LEVEL) == 1,
                    "Native first compost layer must consume produce and advance the composter");
            var ready = state.setValue(net.minecraft.world.level.block.ComposterBlock.LEVEL, 8);
            helper.getLevel().setBlockAndUpdate(pos, ready);
            net.minecraft.world.level.block.ComposterBlock.extractProduce(null, ready, helper.getLevel(), pos);
            var drops = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(1));
            helper.assertTrue(drops.stream().anyMatch(e -> e.getItem().is(net.minecraft.world.item.Items.BONE_MEAL)),
                    "Completed native compost must return usable bone meal fertilizer");
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = BetterContentFixes.MOD_ID, template = "empty")
    public static void nativeBaitLoadsBenefitsAndConsumesWithoutSpoiledMeat(GameTestHelper helper) {
        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(new ResourceLocation("starcatcher", "aquaculture_fillet")).isEmpty(),
                "The old optional fillet workaround must not return");
        boolean absent = assertHeatProfile(helper);
        var meatId = new ResourceLocation("better_industrial_heat", "spoiled_meat");
        var baitItem = ForgeRegistries.ITEMS.getValue(new ResourceLocation("starcatcher", "worm"));
        var player = FakePlayerFactory.get(helper.getLevel(), new com.mojang.authlib.GameProfile(
                java.util.UUID.fromString("7fc91369-142e-43d9-b74d-e563aad8793e"), "SpoilageBridge"));
        var pos = helper.absolutePos(new BlockPos(2, 2, 2));
        player.setPos(pos.getX(), pos.getY(), pos.getZ());
        var rod = new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("starcatcher", "humble_rod")));
        player.setItemInHand(InteractionHand.MAIN_HAND, rod);
        var emptyRod = rod.copy();
        var menu = new TackleBoxMenu(0, player.getInventory(), new TackleBoxContainer() {
            @Override public boolean stillValid(Player viewer) { return viewer == player; }
            @Override public void setChanged() {}
        });
        var rodSlot = menu.getSlot(TackleBoxContainer.ROD_SLOT);
        var baitSlot = menu.getSlot(TackleBoxContainer.BAIT_SLOT);
        helper.assertTrue(rodSlot.mayPlace(rod), "Native slot must admit the humble rod");
        rodSlot.set(rod);
        var bait = new ItemStack(baitItem, 3);
        helper.assertTrue(baitSlot.mayPlace(bait), "Native slot must admit the worm");
        if (!absent) helper.assertTrue(!baitSlot.mayPlace(new ItemStack(ForgeRegistries.ITEMS.getValue(meatId))),
                "Retired spoiled meat bridge must not supply bait");
        baitSlot.set(bait);
        menu.update();
        menu.onPlaceRod(rod.copy());
        helper.assertTrue(baitSlot.getItem().is(baitItem) && baitSlot.getItem().getCount() == 3,
                "Native menu must persist loaded bait on the rod");
        // Starcatcher 5 gathers modifiers from the player's hands, not the constructor argument.
        player.setItemInHand(InteractionHand.MAIN_HAND, emptyRod);
        var emptyBob = new FishingBobEntity(helper.getLevel(), player, emptyRod, new BaseTackleSkin());
        player.setItemInHand(InteractionHand.MAIN_HAND, rod);
        var bob = new FishingBobEntity(helper.getLevel(), player, rod, new BaseTackleSkin());
        try {
            helper.assertTrue(bob.minTicksToFish < emptyBob.minTicksToFish && bob.maxTicksToFish < emptyBob.maxTicksToFish,
                    "Native bobber must apply the basic lure-time benefit, not merely accept a tag");
            helper.setBlock(new BlockPos(2, 1, 2), Blocks.WATER);
            helper.setBlock(new BlockPos(2, 2, 2), Blocks.WATER);
            bob.setPos(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5);
            bob.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            // Preserve the benefit assertions above; only accelerate this fixture's PUBLIC timing fields.
            bob.biteTick = 1;
            bob.ticksInFluid = 0;
            bob.tick(); // Native fluid contact moves FLYING -> BOBBING.
            helper.assertTrue(bob.ticksInFluid == 0,
                    "Initial native fluid contact must precede the bobbing timer");
            bob.tick(); // Native bobbing timer moves BOBBING -> BITING.
            helper.assertTrue(bob.getEntityData().get(FishingBobEntity.BITING) && bob.ticksInFluid == 1,
                    "Native tick must observe BOBBING and advance its timer before entering the bite");
            menu.onPlaceRod(rod.copy());
            helper.assertTrue(baitSlot.getItem().getCount() == 3, "Native bite must not consume bait early");
            bob.timeBiting = bob.nibble;
            bob.tick();
            helper.assertTrue(bob.isRemoved() && bob.timeBiting == bob.nibble + 1, "Native missed bite must discard the bobber");
            menu.onPlaceRod(rod.copy());
            helper.assertTrue(baitSlot.getItem().is(baitItem) && baitSlot.getItem().getCount() == 2,
                    "Native missed bite must consume exactly one bait");
        } finally {
            bob.discard();
            emptyBob.discard();
            menu.removed(player);
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        helper.succeed();
    }

    private static boolean assertHeatProfile(GameTestHelper helper) {
        boolean absent = Boolean.getBoolean("better_compat_fixes.expectHeatAbsent");
        helper.assertTrue(net.minecraftforge.fml.ModList.get().isLoaded("better_industrial_heat") != absent,
                "Native Heat mod presence must match explicitly requested profile");
        for (String name : new String[]{"spoiled_produce", "spoiled_meat"}) {
            var id = new ResourceLocation("better_industrial_heat", name);
            helper.assertTrue(ForgeRegistries.ITEMS.containsKey(id) != absent,
                    "Actual Heat registry identity must match profile: " + id);
        }
        helper.assertTrue(ForgeRegistries.ITEMS.tags().getTag(com.wdiscute.starcatcher.SCTags.BAITS).stream().noneMatch(item ->
                        "better_industrial_heat".equals(ForgeRegistries.ITEMS.getKey(item).getNamespace())),
                "Heat must not inject bait into the native tag");
        return absent;
    }
}
