package com.bettercontent.bettercompatfixes.compat;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.fml.ModList;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;

/** No stored links. A contiguous, aligned run ends at a gap or turn, never at another run's answer. */
public final class LadderRun {
    private LadderRun() {}

    public static boolean eligible(BlockState state) {
        return state.is(Blocks.LADDER) || (state.getBlock() instanceof LadderBlock
                && BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals("quark"));
    }

    public static boolean aligned(BlockState state, Direction facing) {
        return eligible(state) && state.getValue(LadderBlock.FACING) == facing;
    }

    public static boolean hasOtherAnchor(BlockPos start, int minY, int maxY,
                                         Predicate<BlockPos> aligned, Predicate<BlockPos> anchor) {
        for (int dy = -1; dy <= 1; dy += 2) {
            var p = start.mutable();
            while (true) {
                p.move(0, dy, 0);
                if (p.getY() < minY || p.getY() >= maxY || !aligned.test(p)) break;
                if (anchor.test(p)) return true;
            }
        }
        return false;
    }

    public static boolean anchored(LevelReader level, BlockPos pos, BlockState state) {
        var facing = state.getValue(LadderBlock.FACING);
        var back = facing.getOpposite();
        var ownWall = pos.relative(back);
        if (level.getBlockState(ownWall).isFaceSturdy(level, ownWall, facing)) return true;
        // A directly mounted rung keeps vanilla placement. But a weak regolith face is not
        // an anchor for *other* rungs when the server evaluates the load of the run.
        Predicate<BlockState> loadBearing = level instanceof ServerLevel server && ModList.get().isLoaded("rbp")
                ? PhysicsBacking.forLevel(server) : wall -> true;
        return hasOtherAnchor(pos, level.getMinBuildHeight(), level.getMaxBuildHeight(),
                p -> aligned(level.getBlockState(p), facing), rung -> {
                    var wallPos = rung.relative(back);
                    var wall = level.getBlockState(wallPos);
                    return wall.isFaceSturdy(level, wallPos, facing) && loadBearing.test(wall);
                });
    }

    // Keep the optional RBP classes out of the vanilla-only path.
    private static final class PhysicsBacking {
        static Predicate<BlockState> forLevel(ServerLevel server) {
            var handler = xbigellx.realisticphysics.RealisticPhysics.physicsManager()
                    .findPhysicsHandler(xbigellx.rbp.internal.physics.BlockPhysicsHandler.class, server).orElse(null);
            if (handler == null || !(handler.getLevel() instanceof xbigellx.rbp.internal.level.RBPLevel level)
                    || !level.physics().settings().physicsEnabled()) return wall -> true;
            var catalog = level.physics().blockDefinitions();
            return wall -> {
                var definition = catalog.get(wall);
                return definition != null && definition.physics().supportStrength() > 0;
            };
        }
    }
}
