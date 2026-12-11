package com.bettercontent.bettercompatfixes.compat.dynamictrees;

import com.accbdd.complicated_bees.bees.Species;
import com.accbdd.complicated_bees.block.entity.BeeNestBlockEntity;
import com.accbdd.complicated_bees.registry.BlocksRegistration;
import com.accbdd.complicated_bees.registry.SpeciesRegistration;
import com.ferreusveritas.dynamictrees.api.configuration.ConfigurationProperty;
import com.ferreusveritas.dynamictrees.systems.genfeature.BeeNestGenFeature;
import com.ferreusveritas.dynamictrees.systems.genfeature.GenFeatureConfiguration;
import com.ferreusveritas.dynamictrees.systems.genfeature.context.GenerationContext;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Call-local view used only inside DT's chance-approved branch search. Never mutate its shared feature config. */
public final class TreeNestAttempt extends GenFeatureConfiguration {
    private final GenFeatureConfiguration original;
    private final ResourceLocation bee;

    private TreeNestAttempt(GenFeatureConfiguration original, String bee) {
        super(original.getGenFeature());
        this.original = original;
        this.bee = new ResourceLocation("complicated_bees", bee);
    }

    @Override public <V> V get(ConfigurationProperty<V> property) { return original.get(property); }

    public static GenFeatureConfiguration forTree(GenFeatureConfiguration config, GenerationContext tree) {
        if (!(tree.level() instanceof ServerLevelAccessor server) || server.getLevel().dimension() != Level.OVERWORLD
                || config.get(BeeNestGenFeature.NEST_BLOCK) != Blocks.BEE_NEST) return config;
        String bee = switch (tree.species().getRegistryName().toString()) {
            case "dynamictrees:oak", "dynamictrees:birch", "dynamictrees:tall_birch",
                    "better_hexerei_dynamic_trees:witch_hazel", "dtquark:frosty_blossom" -> "forest";
            case "dynamictrees:cherry", "dtquark:sunny_blossom", "dtquark:warm_blossom",
                    "dtquark:serene_blossom", "dtquark:fiery_blossom" -> "plains";
            case "dynamictrees:mangrove" -> "jungle";
            default -> null;
        };
        return bee == null ? config : new TreeNestAttempt(config, bee);
    }

    public boolean place(LevelAccessor level, BlockPos pos) {
        Species species = SpeciesRegistration.getFromResourceLocation(bee);
        if (species == null || species == Species.INVALID || !level.isEmptyBlock(pos)) return false;
        var before = level.getBlockState(pos);
        var state = BlocksRegistration.BEE_NEST.get().defaultBlockState();
        if (!level.setBlock(pos, state, Block.UPDATE_ALL)) return false;
        if (!(level.getBlockEntity(pos) instanceof BeeNestBlockEntity nest)) {
            level.setBlock(pos, before, Block.UPDATE_ALL);
            return false;
        }
        nest.setSpecies(species);
        nest.setChanged();
        if (level instanceof ServerLevel server) server.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        return true;
    }
}
