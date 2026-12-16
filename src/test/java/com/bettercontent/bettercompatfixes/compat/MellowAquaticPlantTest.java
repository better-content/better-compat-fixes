package com.bettercontent.bettercompatfixes.compat;

import com.bettercontent.bettercompatfixes.mixin.oculus.MellowAquaticPlantMixin;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.*;

class MellowAquaticPlantTest {
    @Test
    void onlyPlantBoxesUseWaterInsteadOfOpaqueCutoutColor() throws Exception {
        PotionAcquisitionPolicyTest.bootstrapMinecraftRegistries();
        for (var plant : new BlockState[]{Blocks.KELP.defaultBlockState(), Blocks.KELP_PLANT.defaultBlockState(),
                Blocks.SEAGRASS.defaultBlockState(), Blocks.TALL_SEAGRASS.defaultBlockState()}) {
            var result = decide(plant);
            assertTrue(result.isCancelled(), plant::toString);
            assertTrue(result.getReturnValueZ());
        }
        for (var other : new BlockState[]{Blocks.WATER.defaultBlockState(), Blocks.LILY_PAD.defaultBlockState(),
                Blocks.STONE.defaultBlockState(), Blocks.OAK_STAIRS.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true)}) {
            assertFalse(decide(other).isCancelled(), other::toString);
        }
    }

    private static CallbackInfoReturnable<Boolean> decide(BlockState state) throws Exception {
        var wrapper = Proxy.newProxyInstance(IBlockStateWrapper.class.getClassLoader(), new Class<?>[]{IBlockStateWrapper.class},
                (proxy, method, args) -> switch (method.getName()) {
                    // Loader-free bootstrap hasn't populated BlockState's fluid cache. Query its source.
                    case "isLiquid" -> !state.getBlock().getFluidState(state).isEmpty();
                    case "getWrappedMcObject" -> state;
                    default -> throw new AssertionError(method);
                });
        var handler = MellowAquaticPlantMixin.class.getDeclaredMethod("betterContent$submergedPlants",
                CallbackInfoReturnable.class, IBlockStateWrapper.class);
        handler.setAccessible(true);
        var result = new CallbackInfoReturnable<Boolean>("isReplacedWithWater", true);
        handler.invoke(null, result, wrapper);
        return result;
    }
}
