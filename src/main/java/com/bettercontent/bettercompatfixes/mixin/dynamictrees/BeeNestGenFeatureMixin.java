package com.bettercontent.bettercompatfixes.mixin.dynamictrees;

import com.accbdd.complicated_bees.registry.BlocksRegistration;
import com.bettercontent.bettercompatfixes.compat.dynamictrees.TreeNestAttempt;
import com.ferreusveritas.dynamictrees.systems.genfeature.BeeNestGenFeature;
import com.ferreusveritas.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.ferreusveritas.dynamictrees.systems.genfeature.context.PostGenerationContext;
import com.ferreusveritas.dynamictrees.systems.genfeature.context.PostGrowContext;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = BeeNestGenFeature.class, remap = false)
abstract class BeeNestGenFeatureMixin {
    private static final String FEATURE = "Lcom/ferreusveritas/dynamictrees/systems/genfeature/BeeNestGenFeature;";
    private static final String SEARCH = FEATURE + "placeBeeNestInValidPlace(Lcom/ferreusveritas/dynamictrees/systems/genfeature/GenFeatureConfiguration;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;ZLnet/minecraft/util/RandomSource;)Z";

    @ModifyArg(method = "postGenerate", at = @At(value = "INVOKE", target = SEARCH), index = 0, require = 1)
    private GenFeatureConfiguration bc$generatedTree(GenFeatureConfiguration config, @Local(argsOnly = true) PostGenerationContext tree) {
        return TreeNestAttempt.forTree(config, tree);
    }

    @ModifyArg(method = "postGrow", at = @At(value = "INVOKE", target = SEARCH), index = 0, require = 1)
    private GenFeatureConfiguration bc$growingTree(GenFeatureConfiguration config, @Local(argsOnly = true) PostGrowContext tree) {
        return TreeNestAttempt.forTree(config, tree);
    }

    @WrapOperation(method = "placeBeeNestInValidPlace", require = 1, at = @At(value = "INVOKE", target = FEATURE +
            "nestAlreadyPresent(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/BlockPos;I)Z"))
    private boolean bc$recognizeBothNests(BeeNestGenFeature feature, LevelAccessor level, Block block, BlockPos root,
            int height, Operation<Boolean> original, @Local(argsOnly = true) GenFeatureConfiguration config) {
        return original.call(feature, level, block, root, height) || (config instanceof TreeNestAttempt
                && original.call(feature, level, BlocksRegistration.BEE_NEST.get(), root, height));
    }

    @WrapOperation(method = "placeBeeNestInValidPlace", require = 1, at = @At(value = "INVOKE", target = FEATURE +
            "placeBeeNestWithBees(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;ZLnet/minecraft/util/RandomSource;)Z"))
    private boolean bc$populateNest(BeeNestGenFeature feature, LevelAccessor level, Block block, BlockPos pos,
            Direction facing, boolean generated, RandomSource random, Operation<Boolean> original,
            @Local(argsOnly = true) GenFeatureConfiguration config) {
        return config instanceof TreeNestAttempt nest ? nest.place(level, pos)
                : original.call(feature, level, block, pos, facing, generated, random);
    }
}
