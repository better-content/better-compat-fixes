package com.bettercontent.bettercompatfixes.gametest;

import com.accbdd.complicated_bees.block.entity.BeeNestBlockEntity;
import com.bettercontent.bettercompatfixes.BetterContentFixes;
import com.ferreusveritas.dynamictrees.api.TreeRegistry;
import com.ferreusveritas.dynamictrees.systems.genfeature.*;
import com.ferreusveritas.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.ferreusveritas.dynamictrees.systems.genfeature.context.PostGrowContext;
import com.ferreusveritas.dynamictrees.util.LevelContext;
import com.ferreusveritas.dynamictrees.util.SafeChunkBounds;
import com.ferreusveritas.dynamictrees.worldgen.GenerationContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@Mod.EventBusSubscriber(modid = BetterContentFixes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public final class TreeNestGameTests {
    @SubscribeEvent public static void register(RegisterGameTestsEvent event) {
        if (ModList.get().isLoaded("complicated_bees")) event.register(TreeNestGameTests.class);
    }

    @GameTest(templateNamespace = BetterContentFixes.MOD_ID, template = "empty")
    public static void treeNestPlacementAndDuplicateGuard(GameTestHelper helper) {
        var level = helper.getLevel();
        var root = helper.absolutePos(new BlockPos(2, 1, 2));
        var oak = TreeRegistry.findSpecies(new ResourceLocation("dynamictrees:oak"));
        var branch = oak.getFamily().getBranch().orElseThrow().defaultBlockState();
        for (int y = 1; y <= 4; y++) level.setBlock(root.above(y), branch, 2);
        var site = root.above(2).east();
        level.setBlock(site.above(), branch, 2);
        var config = GenFeatures.BEE_NEST.getDefaultConfiguration().copy()
                .with(BeeNestGenFeature.WORLD_GEN_CHANCE_FUNCTION, (l, p) -> 1.0)
                .with(GenFeature.CAN_GROW_PREDICATE, (l, p) -> true);
        var gen = new GenerationContext(LevelContext.create(level), oak, root, root.mutable(), level.getBiome(root),
                Direction.NORTH, 4, SafeChunkBounds.ANY);
        var post = new PostGenerationContext(gen, List.of(), Blocks.DIRT.defaultBlockState());
        helper.assertTrue(config.generate(GenFeature.Type.POST_GENERATION, post), "DT should fill the branch pit");
        assertSpecies(helper, site, "forest");
        var cherry = TreeRegistry.findSpecies(new ResourceLocation("dynamictrees:cherry"));
        var grow = new PostGrowContext(level, root, cherry, root.above(), 1, true);
        // A second pit ensures a failed placement really is the duplicate guard, not lack of space.
        var otherSite = root.above(2).west();
        level.setBlock(otherSite.above(), branch, 2);
        helper.assertTrue(!config.generate(GenFeature.Type.POST_GROW, grow), "Small nest must block another roll");
        level.setBlock(site, Blocks.BEE_NEST.defaultBlockState(), 2);
        helper.assertTrue(!config.generate(GenFeature.Type.POST_GROW, grow), "Pre-existing vanilla nest must survive");
        level.removeBlock(site, false);
        helper.assertTrue(config.generate(GenFeature.Type.POST_GROW, grow), "DT growth should fill an empty pit");
        assertSpecies(helper, level.isEmptyBlock(site) ? otherSite : site, "plains");
        helper.succeed();
    }

    private static void assertSpecies(GameTestHelper helper, BlockPos pos, String species) {
        helper.assertTrue(helper.getLevel().getBlockEntity(pos) instanceof BeeNestBlockEntity nest &&
                ("complicated_bees:" + species).equals(nest.saveWithoutMetadata().getString("species")),
                "Expected a persistable " + species + " small nest at " + pos);
    }
}
