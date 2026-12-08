package com.bettercontent.bettercompatfixes.compat.plugin;

import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class BetterContentMixinPlugin implements IMixinConfigPlugin {
    private static final String BETTER_CAVES_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.bettercaves.";
    private static final String CRAFTING_STATION_POLYMORPH_MIXIN =
            "com.bettercontent.bettercompatfixes.mixin.tconstruct.CraftingStationPolymorphMixin";
    private static final String EPIC_FIGHT_VS_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.epicfightvs.";
    private static final String EPIC_FIGHT_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.epicfight.";
    private static final String EPIC_FIGHT_CONTROLIFY_MIXIN = EPIC_FIGHT_MIXIN_PREFIX
            + "EpicFightControlifyEntrypointMixin";
    private static final String EPIC_FIGHT_FIRST_PERSON_RENDERER_MIXIN = EPIC_FIGHT_MIXIN_PREFIX
            + "FirstPersonRendererMixin";
    private static final String EPIC_FIGHT_FIRST_PERSON_ARMOR_MIXIN = EPIC_FIGHT_MIXIN_PREFIX
            + "WearableItemLayerMixin";
    private static final String EPIC_FIGHT_ATTACK_POV_MIXIN = EPIC_FIGHT_MIXIN_PREFIX
            + "LocalPlayerAttackPovMixin";
    private static final String EPIC_PARCOOL_LEDGE_CAMERA_MIXIN = EPIC_FIGHT_MIXIN_PREFIX
            + "EpicParCoolLedgeCameraMixin";
    private static final String FALLOUT_WASTELANDS_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.falloutwastelands.";
    private static final String TWILIGHT_FOREST_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.twilightforest.";
    private static final String PARCOOL_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.parcool.";
    private static final String ALI_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.ali.";
    private static final String APOTHEOSIS_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.apotheosis.";
    private static final String EXPLOSION_OVERHAUL_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.explosionoverhaul.";
    private static final String PATCHOULI_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.patchouli.";
    private static final String PNEUMATICCRAFT_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.pneumaticcraft.";
    private static final String PNEUMATICCRAFT_TCON_HEAD_MIXIN_PREFIX =
            PNEUMATICCRAFT_MIXIN_PREFIX + "tconhead.";
    private static final String COMPLICATED_BEES_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.complicatedbees.";
    private static final String ADPOTHER_COLD_SWEAT_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.adpother.coldsweat.";
    private static final String ADPOTHER_LITTLE_LOGISTICS_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.adpother.littlelogistics.";
    private static final String ADPOTHER_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.adpother.";
    private static final String SODIUM_DYNAMIC_LIGHTS_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.sodiumdynamiclights.";
    private static final String VALKYRIEN_SKIES_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.valkyrienskies.";
    private static final String JSON_THINGS_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.jsonthings.";
    private static final String THIRST_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.thirst.";
    private static final String KUBEJS_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.kubejs.";
    private static final String DYNAMIC_TREES_POISSON_MIXIN =
            "com.bettercontent.bettercompatfixes.mixin.dynamictrees.LevelPoissonDiscProviderMixin";
    private static final String DYNAMIC_TREES_BRANCH_HARDNESS_MIXIN =
            "com.bettercontent.bettercompatfixes.mixin.dynamictrees.BranchHardnessMixin";
    private static final String DTAETHER_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.dtaether.";
    private static final String CREATE_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.create.";
    private static final String CREATE_SIFTER_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.createsifter.";
    private static final String HYLE_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.hyle.";
    private static final String LOST_CITIES_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.lostcities.";
    private static final String LOST_CITIES_SECTION_BOUNDS_MIXIN = LOST_CITIES_MIXIN_PREFIX
            + "ChunkDriverMixin";
    private static final String POLLUTION_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.pollution.";
    private static final String SGI_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.sgi.";
    private static final String DISTANT_HORIZONS_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.distanthorizons.";
    private static final String SOPHISTICATED_STORAGE_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.sophisticatedstorage.";
    private static final String SOPHISTICATED_BACKPACKS_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.sophisticatedbackpacks.";
    private static final String SLEEPING_OVERHAUL_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.sleepingoverhaul.";
    private static final String TACZ_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.tacz.";
    private static final String FLESH_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.thefleshthathates.";
    private static final String CATACLYSM_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.cataclysm.";
    private static final String UNTAMED_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.untamedwilds.";
    private static final String TRASH_SLOT_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.trashslot.";
    private static final String ICE_AND_FIRE_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.iceandfire.";
    private static final String CURIOS_MIXIN_PREFIX =
            "com.bettercontent.bettercompatfixes.mixin.curios.";

    @Override
    public void onLoad(final String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(final String targetClassName, final String mixinClassName) {
        final LoadingModList mods = FMLLoader.getLoadingModList();
        if (mixinClassName.startsWith("com.bettercontent.bettercompatfixes.mixin.rodline.")) {
            return hasVersion(mods, "epicfight", "20.14.17")
                    && hasVersion(mods, "starcatcher", "2.2.1-FORGE-1.20.1");
        }
        if (mixinClassName.endsWith(".minecraft.ChunkMapRecipientLevelMixin")) {
            return hasMods(mods, "c2me");
        }
        if (mixinClassName.endsWith(".chunksfadein.LodMaskTextureMixin")) {
            return hasVersion(mods, "chunksfadein", "3.0.20-1.20");
        }
        if (mixinClassName.startsWith("com.bettercontent.bettercompatfixes.mixin.caravan.")) {
            if (!hasMods(mods, "born_in_chaos_v1")) return false;
            if (!hasVersion(mods, "born_in_chaos_v1", "1.7.5")) {
                throw new IllegalStateException("Caravan jigsaw anchor normalization requires pinned Born in Chaos 1.7.5; revalidate template/settings APIs");
            }
            return true;
        }
        if (mixinClassName.startsWith("com.bettercontent.bettercompatfixes.mixin.emi.JemiRecipeSlot")) {
            return hasVersion(mods, "emi", "1.1.24+1.20.1+forge")
                    && hasVersion(mods, "jei", "15.74.0.234");
        }
        if (mixinClassName.startsWith("com.bettercontent.bettercompatfixes.mixin.emi.")) {
            if (!hasMods(mods, "emi")) return false;
            if (!hasVersion(mods, "emi", "1.1.24+1.20.1+forge")) {
                throw new IllegalStateException("Ingredient-first EMI integration requires pinned EMI 1.1.24+1.20.1+forge; revalidate native APIs");
            }
            return true;
        }
        if (mixinClassName.endsWith("complicatedbees.ColonyActivityMixin")
                || mixinClassName.endsWith("complicatedbees.DecodedChromosomeColorMixin")
                || mixinClassName.endsWith("complicatedbees.QueenColorInvalidationMixin")) {
            if (!hasMods(mods, "complicated_bees")) return false;
            if (!hasVersion(mods, "complicated_bees", "1.20.1-3.4.6")) {
                throw new IllegalStateException("Cosmetic colony activity requires pinned Complicated Bees 1.20.1-3.4.6; revalidate native APIs");
            }
            return true;
        }
        if (mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.tconstruct.ArmoredSlimeCausalMixin")) {
            return hasMods(mods, "tconstruct");
        }
        if (mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.tconstruct.ButcherKnifeSuccessfulCutWearMixin")) {
            return hasVersion(mods, "tconstruct", "3.11.2.166");
        }
        if (mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.tconstruct.MaterialRecipeCacheDietMixin")) {
            return hasVersion(mods, "tconstruct", "3.11.2.166")
                    && hasVersion(mods, "diet", "2.1.1+1.20.1");
        }
        if (mixinClassName.startsWith("com.bettercontent.bettercompatfixes.mixin.aetherepicfight.")) {
            return hasVersion(mods, "aether", "1.20.1-1.5.2-neoforge")
                    && hasVersion(mods, "curios", "5.14.1+1.20.1")
                    && hasVersion(mods, "epicfight", "20.14.17");
        }
        if (mixinClassName.startsWith("com.bettercontent.bettercompatfixes.mixin.quark.")) {
            return hasVersion(mods, "quark", "4.0-462")
                    && hasVersion(mods, "zeta", "1.0-31");
        }
        if (mixinClassName.startsWith("com.bettercontent.bettercompatfixes.mixin.rbp.")) {
            return hasVersion(mods, "rbp", "1.0.0")
                    && hasVersion(mods, "realisticphysics", "1.0.1");
        }
        if (mixinClassName.startsWith("com.bettercontent.bettercompatfixes.mixin.prettypipes.")) {
            return hasVersion(mods, "prettypipes", "1.15.0") && hasMods(mods, "pneumaticcraft");
        }
        if (mixinClassName.startsWith("com.bettercontent.bettercompatfixes.mixin.forgeendertech.")) {
            return hasVersion(mods, "forgeendertech", "11.1.10.2");
        }
        if (mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.weather2.CoroUtilCompatibilityMixin")) {
            return hasVersion(mods, "weather2", "1.20.1-2.8.3")
                    && hasVersion(mods, "coroutil", "1.20.1-1.3.7");
        }
        if (mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.weather2.WeatherUtilBlockMixin")
                || mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.weather2.StormObjectMixin")) {
            return hasVersion(mods, "weather2", "1.20.1-2.8.3");
        }
        if (mixinClassName.startsWith("com.bettercontent.bettercompatfixes.mixin.wom.")) {
            return hasVersion(mods, "wom", "2.0.171");
        }
        if (mixinClassName.startsWith("com.bettercontent.bettercompatfixes.mixin.deepvoid.")) {
            return hasVersion(mods, "the_deep_void", "1.98.1");
        }
        if (mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.backpackequipment.PlayerMixin")
                || mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.backpackequipment.BackpackItemMixin")) {
            return hasVersion(mods, "sophisticatedbackpacks", "3.24.35.1675");
        }
        if (mixinClassName.startsWith("com.bettercontent.bettercompatfixes.mixin.backpackequipment.")) {
            return hasVersion(mods, "curios", "5.14.1+1.20.1")
                    && hasVersion(mods, "sophisticatedbackpacks", "3.24.35.1675");
        }
        if (mixinClassName.startsWith(CURIOS_MIXIN_PREFIX)) {
            return hasMods(mods, "curios");
        }
        if (mixinClassName.startsWith(FLESH_MIXIN_PREFIX)) {
            return hasVersion(mods, "the_flesh_that_hates", "0.4");
        }
        if (mixinClassName.startsWith(CATACLYSM_MIXIN_PREFIX)) {
            return hasVersion(mods, "cataclysm", "3.31");
        }
        if (mixinClassName.startsWith(UNTAMED_MIXIN_PREFIX)) {
            return hasVersion(mods, "untamedwilds", "4.0.4");
        }
        if (mixinClassName.startsWith(TRASH_SLOT_MIXIN_PREFIX)) {
            return hasVersion(mods, "trashslot", "15.1.5");
        }
        if (mixinClassName.startsWith(ICE_AND_FIRE_MIXIN_PREFIX)) {
            return hasVersion(mods, "iceandfire", "2.1.13-1.20.1");
        }
                        if (mixinClassName.startsWith(PNEUMATICCRAFT_TCON_HEAD_MIXIN_PREFIX)) {
            return hasMods(mods, "pneumaticcraft", "tconstruct");
        }
        if (mixinClassName.startsWith(BETTER_CAVES_MIXIN_PREFIX)) {
            return hasVersion(mods, "bettercaves", "1.20.1-Forge-2.0.6");
        }
        if (CRAFTING_STATION_POLYMORPH_MIXIN.equals(mixinClassName)) {
            return mods != null
                    && mods.getModFileById("tconstruct") != null
                    && mods.getModFileById("polymorph") != null;
        }
        if (mixinClassName.startsWith(EPIC_FIGHT_VS_MIXIN_PREFIX)) {
            return mods != null
                    && mods.getModFileById("epicfight") != null
                    && mods.getModFileById("valkyrienskies") != null;
        }
        if (EPIC_FIGHT_CONTROLIFY_MIXIN.equals(mixinClassName)) {
            return mods != null
                    && mods.getModFileById("epicfight") != null
                    && mods.getModFileById("controlify") != null;
        }
        if (EPIC_PARCOOL_LEDGE_CAMERA_MIXIN.equals(mixinClassName)
                || (EPIC_FIGHT_MIXIN_PREFIX + "EpicParCoolDodgeKeyConflictMixin").equals(mixinClassName)
                || (EPIC_FIGHT_MIXIN_PREFIX + "EpicParCoolFastRunStowMixin").equals(mixinClassName)) {
            return hasVersion(mods, "epicfight", "20.14.17")
                    && hasVersion(mods, "epicparcool", "20.12.0.1")
                    && hasVersion(mods, "parcool", "3.4.3.3");
        }
        if (EPIC_FIGHT_FIRST_PERSON_RENDERER_MIXIN.equals(mixinClassName)
                || EPIC_FIGHT_FIRST_PERSON_ARMOR_MIXIN.equals(mixinClassName)
                || EPIC_FIGHT_ATTACK_POV_MIXIN.equals(mixinClassName)
                || (EPIC_FIGHT_MIXIN_PREFIX + "EpicFightClimbCameraMixin").equals(mixinClassName)) {
            return hasVersion(mods, "epicfight", "20.14.17");
        }
        if (mixinClassName.startsWith(FALLOUT_WASTELANDS_MIXIN_PREFIX)) {
            return hasVersion(mods, "fallout_wastelands_", "1.0.0");
        }
        if (mixinClassName.startsWith(TWILIGHT_FOREST_MIXIN_PREFIX)) {
            return hasVersion(mods, "twilightforest", "4.3.2508")
                    && mods != null
                    && mods.getModFileById("c2me") != null;
        }
        if (mixinClassName.startsWith(PARCOOL_MIXIN_PREFIX)) {
            return hasVersion(mods, "parcool", "3.4.3.3");
        }
        if (mixinClassName.startsWith(EPIC_FIGHT_MIXIN_PREFIX)) {
            return mods != null && mods.getModFileById("epicfight") != null;
        }
                if (mixinClassName.startsWith(ALI_MIXIN_PREFIX)) {
            return mods != null && mods.getModFileById("ali") != null;
        }
        if (mixinClassName.startsWith(APOTHEOSIS_MIXIN_PREFIX)) {
            return mods != null && mods.getModFileById("apotheosis") != null;
        }
        if (mixinClassName.startsWith(EXPLOSION_OVERHAUL_MIXIN_PREFIX)) {
            return hasVersion(mods, "explosionoverhaul", "0.2.3.0-forge");
        }
        if (mixinClassName.startsWith(PATCHOULI_MIXIN_PREFIX)) {
            return mods != null && mods.getModFileById("patchouli") != null;
        }
        if (mixinClassName.startsWith(PNEUMATICCRAFT_MIXIN_PREFIX)) {
            return mods != null && mods.getModFileById("pneumaticcraft") != null;
        }
        if (mixinClassName.startsWith(COMPLICATED_BEES_MIXIN_PREFIX)) {
            return mods != null && mods.getModFileById("complicated_bees") != null;
        }
        if (mixinClassName.startsWith(ADPOTHER_COLD_SWEAT_MIXIN_PREFIX)) {
            return hasVersion(mods, "adpother", "8.1.49.0")
                    && hasVersion(mods, "cold_sweat", "2.4");
        }
        if (mixinClassName.startsWith(ADPOTHER_LITTLE_LOGISTICS_MIXIN_PREFIX)) {
            return hasVersion(mods, "adpother", "8.1.49.0")
                    && hasVersion(mods, "littlelogistics", "1.20.1.2");
        }
        if (mixinClassName.startsWith(ADPOTHER_MIXIN_PREFIX)) {
            return hasVersion(mods, "adpother", "8.1.49.0");
        }
        if (mixinClassName.startsWith(SODIUM_DYNAMIC_LIGHTS_MIXIN_PREFIX)) {
            return hasVersion(mods, "sodiumdynamiclights", "1.0.9");
        }
        if (mixinClassName.startsWith(VALKYRIEN_SKIES_MIXIN_PREFIX)) {
            return hasVersion(mods, "valkyrienskies", "2.4.11");
        }
        if (mixinClassName.startsWith(JSON_THINGS_MIXIN_PREFIX)) {
            return hasVersion(mods, "jsonthings", "0.9.13");
        }
                        if (mixinClassName.startsWith(THIRST_MIXIN_PREFIX)) {
            return hasVersion(mods, "thirst", "1.20.1-1.4.0");
        }
                if (mixinClassName.startsWith(KUBEJS_MIXIN_PREFIX)) {
            return hasVersion(mods, "kubejs", "2001.6.5-build.16");
        }
        if (DYNAMIC_TREES_POISSON_MIXIN.equals(mixinClassName)
                || mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.dynamictrees.JoCodeRootySoilAdmissionMixin")) {
            return hasVersion(mods, "dynamictrees", "1.20.1-1.4.10");
        }
        if (mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.dynamictrees.FellingBranchMixin")
                || mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.dynamictrees.FellingItemStackMixin")) {
            return hasVersion(mods, "dynamictrees", "1.20.1-1.4.10");
        }
        if (DYNAMIC_TREES_BRANCH_HARDNESS_MIXIN.equals(mixinClassName)) {
            return hasVersion(mods, "dynamictrees", "1.20.1-1.4.10");
        }
        if (mixinClassName.startsWith(DTAETHER_MIXIN_PREFIX)) {
            return hasVersion(mods, "dtaether", "1.20.1-1.3.3");
        }
        if (mixinClassName.startsWith(CREATE_MIXIN_PREFIX)) {
            return mods != null && mods.getModFileById("create") != null;
        }
        if (mixinClassName.startsWith(CREATE_SIFTER_MIXIN_PREFIX)) {
            return hasVersion(mods, "createsifter", "1.20.1-1.8.6-6.0.6");
        }
        if (mixinClassName.startsWith(HYLE_MIXIN_PREFIX)) {
            return mods != null && mods.getModFileById("hyle") != null;
        }
        if (LOST_CITIES_SECTION_BOUNDS_MIXIN.equals(mixinClassName)) {
            return hasVersion(mods, "lostcities", "1.20-7.4.11");
        }
        if (mixinClassName.startsWith(LOST_CITIES_MIXIN_PREFIX)) {
            return mods != null && mods.getModFileById("lostcities") != null;
        }
        if (mixinClassName.startsWith(POLLUTION_MIXIN_PREFIX)) {
            return mods != null && mods.getModFileById("adpother") != null;
        }
        if (mixinClassName.startsWith(SGI_MIXIN_PREFIX)) {
            return hasVersion(mods, "structure_generation_improver", "1.0.0");
        }
        if (mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.oculus.DHCompatInternalMixin")) {
            return hasVersion(mods, "oculus", "1.8.0")
                    && hasVersion(mods, "distanthorizons", "2.4.5-b");
        }
        if (mixinClassName.startsWith(DISTANT_HORIZONS_MIXIN_PREFIX)) {
            return hasVersion(mods, "distanthorizons", "2.4.5-b");
        }
        if (mixinClassName.startsWith(SOPHISTICATED_STORAGE_MIXIN_PREFIX)) {
            return mods != null && mods.getModFileById("sophisticatedstorage") != null;
        }
        if (mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.malum.SpectatorNaturalSpiritCollectionMixin")) {
            return hasVersion(mods, "malum", "1.20.1-1.6.7");
        }
        if (mixinClassName.equals("com.bettercontent.bettercompatfixes.mixin.sophisticatedbackpacks.SpectatorWornMagnetMixin")) {
            return hasVersion(mods, "sophisticatedcore", "1.3.21.1676")
                    && hasVersion(mods, "sophisticatedbackpacks", "3.24.35.1675");
        }
        if (mixinClassName.startsWith(SOPHISTICATED_BACKPACKS_MIXIN_PREFIX)) {
            return mods != null && mods.getModFileById("sophisticatedbackpacks") != null;
        }
        if (mixinClassName.startsWith(SLEEPING_OVERHAUL_MIXIN_PREFIX)) {
            return hasVersion(mods, "sleepingoverhaul", "2.1.0-Forge-1.20.1");
        }
        if (mixinClassName.startsWith(TACZ_MIXIN_PREFIX)) {
            return hasVersion(mods, "tacz", "1.20.1-1.1.8-hotfix");
        }
        return true;
    }

    private static boolean hasVersion(
            final LoadingModList mods,
            final String modId,
            final String expectedVersion
    ) {
        if (mods == null || mods.getModFileById(modId) == null) {
            return false;
        }
        return mods.getModFileById(modId).getMods().stream()
                .anyMatch(mod -> modId.equals(mod.getModId())
                        && expectedVersion.equals(mod.getVersion().toString()));
    }

    private static boolean hasMods(final LoadingModList mods, final String... modIds) {
        if (mods == null) return false;
        for (String modId : modIds) {
            if (mods.getModFileById(modId) == null) return false;
        }
        return true;
    }

    @Override
    public void acceptTargets(final Set<String> myTargets, final Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(
            final String targetClassName,
            final ClassNode targetClass,
            final String mixinClassName,
            final IMixinInfo mixinInfo
    ) {
    }

    @Override
    public void postApply(
            final String targetClassName,
            final ClassNode targetClass,
            final String mixinClassName,
            final IMixinInfo mixinInfo
    ) {
    }
}
