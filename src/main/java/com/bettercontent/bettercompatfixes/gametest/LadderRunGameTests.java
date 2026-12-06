package com.bettercontent.bettercompatfixes.gametest;

import com.bettercontent.bettercompatfixes.BetterContentFixes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;
import xbigellx.rbp.internal.level.RBPLevel;
import xbigellx.rbp.internal.physics.*;
import xbigellx.realisticphysics.RealisticPhysics;

@PrefixGameTestTemplate(false)
public final class LadderRunGameTests {
    @GameTest(templateNamespace = BetterContentFixes.MOD_ID, template = "empty", timeoutTicks = 140)
    public static void mixedLaddersBridgeRegolith(GameTestHelper test) {
        var world = test.getLevel();
        var level = (RBPLevel) RealisticPhysics.physicsManager().findPhysicsHandler(BlockPhysicsHandler.class, world).orElseThrow().getLevel();
        var root = test.absolutePos(new BlockPos(3,3,3));
        var wall = root.south();
        Block regolith = block("unearthed:gabbro_regolith"), spruce = block("quark:spruce_ladder"), iron = block("quark:iron_ladder");
        // Ordinary stone root on a foundation. Air immediately above/below the root, weak regolith further out.
        for (int i=1; i<=3; i++) world.setBlockAndUpdate(wall.east().below(i), Blocks.BEDROCK.defaultBlockState());
        world.setBlockAndUpdate(wall.east(), Blocks.STONE.defaultBlockState());
        world.setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
        world.setBlockAndUpdate(wall.above(2), regolith.defaultBlockState());
        world.setBlockAndUpdate(root, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
        place(test, root, Direction.UP, iron);
        place(test, root.above(), Direction.UP, Blocks.LADDER);
        place(test, root, Direction.DOWN, spruce);
        test.assertTrue(world.getBlockState(wall.below()).isAir() && world.getBlockState(wall.above()).isAir(), "Test extensions must lack direct backing");
        test.assertTrue(!iron.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST).canSurvive(world,root.above()), "Turned rung borrowed support");
        test.assertTrue(!iron.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH).canSurvive(world,root.above(4)), "Skipped an air gap");
        test.assertTrue(level.getBlockContext(wall.above(2)).blockDefinition().physics().supportStrength()==0, "Fixture needs pack regolith physics");
        for (var pos : new BlockPos[]{root,root.above(),root.above(2),root.below()}) {
            var op = level.physics().physicsEngine().processBlock(level,level.getBlockContext(pos),new BlockProcessingOptions(BlockProcessingDetail.NORMAL),ignored -> {});
            test.assertTrue(op == ProcessedBlockOperation.NONE,"Unsupported rung at " + pos + ": " + op);
        }
        // Isolate the regolith-backed end: without the intermediate rung it must lose RBP support.
        world.removeBlock(root.above(),false);
        var end = level.getBlockContext(root.above(2));
        test.assertTrue(end.blockState().is(Blocks.LADDER) && level.physics().physicsEngine().processBlock(level,end,
                new BlockProcessingOptions(BlockProcessingDetail.NORMAL), ignored -> {}) == ProcessedBlockOperation.FALL,
                "Isolated regolith was treated as a load-bearing root");
        place(test, root, Direction.UP, iron);
        world.removeBlock(wall,false); // Leave the weak regolith in place: it must not prop up the run.
        test.runAfterDelay(5, () -> {
            for (int i=-1;i<=1;i++) test.assertTrue(world.getBlockState(root.above(i)).isAir(), "Detached rung survived at offset " + i);
            world.removeBlock(wall.above(2),false);
            test.assertTrue(world.getBlockState(root.above(2)).isAir(), "Last rung remained without any backing");
            test.succeed();
        });
    }
    private static Block block(String id) {
        return ForgeRegistries.BLOCKS.getDelegateOrThrow(new ResourceLocation(id)).get();
    }
    private static void place(GameTestHelper test, BlockPos clicked, Direction side, Block block) {
        var world = test.getLevel();
        var player = FakePlayerFactory.getMinecraft(world);
        var stack = new ItemStack(block);
        var hit = new BlockHitResult(Vec3.atCenterOf(clicked).add(0,side.getStepY()*.5,0),side,clicked,false);
        var context = new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, hit);
        test.assertTrue(((BlockItem)stack.getItem()).place(context).consumesAction(), "Could not place " + block + " " + side);
        var placed = world.getBlockState(clicked.relative(side));
        test.assertTrue(placed.is(block) && placed.getValue(LadderBlock.FACING)==Direction.NORTH, "Wrong rung or orientation: " + placed);
    }
    private LadderRunGameTests() {}
}
