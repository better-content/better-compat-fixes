package com.bettercontent.bettercompatfixes;

import com.llamalad7.mixinextras.MixinExtrasBootstrap;
import com.bettercontent.bettercompatfixes.client.ParCoolPlayerRendering;
import com.bettercontent.bettercompatfixes.client.starcatcher.RodTips;
import com.bettercontent.bettercompatfixes.compat.AmbientSurfaceSpawnControl;
import com.bettercontent.bettercompatfixes.compat.CuriosSlotPolicy;
import com.bettercontent.bettercompatfixes.compat.FarmlandTrampleProtection;
import com.bettercontent.bettercompatfixes.compat.ExtendedItemPickup;
import com.bettercontent.bettercompatfixes.compat.FluidMixBlocker;
import com.bettercontent.bettercompatfixes.compat.DynamicTreesUnsupportedTreeFallover;
import com.bettercontent.bettercompatfixes.compat.DecorativeVegetationTrample;
import com.bettercontent.bettercompatfixes.compat.DynamicTreesSoilAliases;
import com.bettercontent.bettercompatfixes.compat.DynamicTreesSupportSweepCommand;
import com.bettercontent.bettercompatfixes.compat.VoidWormSpawnRemoval;
import com.bettercontent.bettercompatfixes.compat.ThirstLootModifierCompat;
import com.bettercontent.bettercompatfixes.compat.emi.EmiDefaultsBootstrap;
import com.bettercontent.bettercompatfixes.compat.epicfight.StyleEvents;
import com.bettercontent.bettercompatfixes.compat.epicfight.StyleNetwork;
import com.bettercontent.bettercompatfixes.config.BcFixesConfig;
import com.bettercontent.bettercompatfixes.config.BcFixesClientConfig;
import com.bettercontent.bettercompatfixes.gametest.AmbientSurfaceSpawnGameTests;
import com.bettercontent.bettercompatfixes.gametest.DaylightProtectionGameTests;
import com.bettercontent.bettercompatfixes.gametest.Weather2LoadedChunkGameTests;
import com.bettercontent.bettercompatfixes.gametest.ForgeEndertechChunkReadyGameTests;
import com.bettercontent.bettercompatfixes.gametest.DecorativeVegetationTrampleGameTests;
import com.bettercontent.bettercompatfixes.gametest.DynamicTreesUnsupportedTreeGameTests;
import com.bettercontent.bettercompatfixes.gametest.FarmlandTrampleProtectionGameTests;
import com.bettercontent.bettercompatfixes.gametest.ExtendedItemPickupGameTests;
import com.bettercontent.bettercompatfixes.gametest.FluidMixBlockerGameTests;
import com.bettercontent.bettercompatfixes.gametest.SophisticatedBarrelHopperGameTests;
import com.bettercontent.bettercompatfixes.gametest.VanillaBoatGameTests;
import com.bettercontent.bettercompatfixes.gametest.WaterWheelBiomePolicyGameTests;
import com.bettercontent.bettercompatfixes.learning.CustomControlEpisodeGameTests;
import com.bettercontent.bettercompatfixes.compat.sleeping.SleepTimelapseEventGameTests;
import com.bettercontent.bettercompatfixes.compat.sleeping.SleepDangerInterruption;
import com.bettercontent.bettercompatfixes.gametest.OptionalIntegrationGameTests;
import com.bettercontent.bettercompatfixes.gametest.PotionStructureSanitizerGameTests;
import com.bettercontent.bettercompatfixes.learning.ParCoolControlLearning;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(BetterContentFixes.MOD_ID)
public final class BetterContentFixes {
    public static final String MOD_ID = "better_compat_fixes";

    public BetterContentFixes() {
        MixinExtrasBootstrap.init();
        if (ModList.get().isLoaded("epicfight")) {
            StyleNetwork.register();
            MinecraftForge.EVENT_BUS.register(StyleEvents.class);
            if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("parcool")) {
                MinecraftForge.EVENT_BUS.register(ParCoolPlayerRendering.class);
            }
            if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("starcatcher")) {
                MinecraftForge.EVENT_BUS.register(RodTips.class);
            }
        }
        EmiDefaultsBootstrap.seedIfApplicable();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, BcFixesConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, BcFixesClientConfig.SPEC);
        final var modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        if (ModList.get().isLoaded("thirst")) {
            ThirstLootModifierCompat.register(modEventBus);
        }
        if (ModList.get().isLoaded("born_in_chaos_v1")) {
            com.bettercontent.bettercompatfixes.compat.caravan.CaravanProcessors.register(modEventBus);
        }
        VoidWormSpawnRemoval.SERIALIZERS.register(modEventBus);
        com.bettercontent.bettercompatfixes.deepvoid.DeepVoidStructures.register(modEventBus);
        com.bettercontent.bettercompatfixes.deepvoid.DeepVoidCompassNetwork.register();
        if (ModList.get().isLoaded("the_deep_void")) {
            MinecraftForge.EVENT_BUS.register(com.bettercontent.bettercompatfixes.deepvoid.DeepVoidCompassSearch.class);
        }
        if (ModList.get().isLoaded("dynamictrees")) {
            modEventBus.addListener(DynamicTreesSoilAliases::onCommonSetup);
        }
        modEventBus.addListener(com.bettercontent.bettercompatfixes.compat.SpoilageReuse::setup);
        modEventBus.addListener(this::onRegisterGameTests);
        MinecraftForge.EVENT_BUS.register(FarmlandTrampleProtection.class);
        MinecraftForge.EVENT_BUS.register(AmbientSurfaceSpawnControl.class);
        MinecraftForge.EVENT_BUS.register(FluidMixBlocker.class);
        MinecraftForge.EVENT_BUS.register(DecorativeVegetationTrample.class);
        MinecraftForge.EVENT_BUS.register(ExtendedItemPickup.class);
        if (ModList.get().isLoaded("dynamictrees")) {
            MinecraftForge.EVENT_BUS.register(DynamicTreesUnsupportedTreeFallover.class);
            MinecraftForge.EVENT_BUS.register(DynamicTreesSupportSweepCommand.class);
        }
        if (ModList.get().isLoaded("sophisticatedbackpacks")) {
            MinecraftForge.EVENT_BUS.register(com.bettercontent.bettercompatfixes.compat.BackpackArmorPolicy.class);
        }
        if (ModList.get().isLoaded("curios") && ModList.get().isLoaded("sophisticatedbackpacks")) {
            MinecraftForge.EVENT_BUS.register(CuriosSlotPolicy.class);
            MinecraftForge.EVENT_BUS.register(com.bettercontent.bettercompatfixes.compat.BackpackEquipmentPolicy.class);
        }
        if (ModList.get().isLoaded("parcool")) {
            MinecraftForge.EVENT_BUS.register(ParCoolControlLearning.class);
        }
        if (ModList.get().isLoaded("sleepingoverhaul")) {
            MinecraftForge.EVENT_BUS.register(SleepDangerInterruption.class);
        }
    }

    private void onRegisterGameTests(final RegisterGameTestsEvent event) {
        if (ModList.get().isLoaded("sophisticatedbackpacks")) {
            event.register(com.bettercontent.bettercompatfixes.gametest.BackpackArmorGameTests.class);
        }
        if (ModList.get().isLoaded("curios") && ModList.get().isLoaded("sophisticatedbackpacks")) {
            event.register(com.bettercontent.bettercompatfixes.gametest.BackpackEquipmentGameTests.class);
        }
        if (ModList.get().isLoaded("prettypipes") && ModList.get().isLoaded("pneumaticcraft")) {
            event.register(com.bettercontent.bettercompatfixes.gametest.PrettyPipesPneumaticGameTests.class);
        }
        if (ModList.get().getModContainerById("the_deep_void")
                .filter(mod -> mod.getModInfo().getVersion().toString().equals("1.99.6")).isPresent()) {
            event.register(com.bettercontent.bettercompatfixes.gametest.DeepVoidFallBoundaryGameTests.class);
            event.register(com.bettercontent.bettercompatfixes.gametest.DeepVoidEntranceGameTests.class);
        }
        if (ModList.get().getModContainerById("wom")
                .filter(mod -> mod.getModInfo().getVersion().toString().equals("2.0.171")).isPresent()) {
            event.register(com.bettercontent.bettercompatfixes.gametest.SaulomonkSpawnGameTests.class);
        }
        event.register(AmbientSurfaceSpawnGameTests.class);
        event.register(DaylightProtectionGameTests.class);
        if (ModList.get().isLoaded("weather2")) {
            event.register(Weather2LoadedChunkGameTests.class);
        }
        if (ModList.get().isLoaded("forgeendertech")) {
            event.register(ForgeEndertechChunkReadyGameTests.class);
        }
        event.register(DecorativeVegetationTrampleGameTests.class);
        event.register(ExtendedItemPickupGameTests.class);
        event.register(FarmlandTrampleProtectionGameTests.class);
        event.register(FluidMixBlockerGameTests.class);
        event.register(com.bettercontent.bettercompatfixes.gametest.OffhandBlockPlacementGameTests.class);
        if (ModList.get().isLoaded("quark") && ModList.get().isLoaded("rbp") && ModList.get().isLoaded("unearthed")) {
            event.register(com.bettercontent.bettercompatfixes.gametest.LadderRunGameTests.class);
        }
        event.register(VanillaBoatGameTests.class);
        if (ModList.get().isLoaded("starcatcher")) {
            event.register(com.bettercontent.bettercompatfixes.gametest.SpoilageReuseGameTests.class);
        }
        event.register(WaterWheelBiomePolicyGameTests.class);
        event.register(OptionalIntegrationGameTests.class);
        if (ModList.get().isLoaded("epicfight")) {
            event.register(com.bettercontent.bettercompatfixes.gametest.StyleComboGameTests.class);
        }
        event.register(PotionStructureSanitizerGameTests.class);
        event.register(CustomControlEpisodeGameTests.class);
        event.register(SleepTimelapseEventGameTests.class);
        if (ModList.get().isLoaded("dynamictrees")) {
            event.register(DynamicTreesUnsupportedTreeGameTests.class);
            if (ModList.get().isLoaded("tconstruct")) {
                event.register(com.bettercontent.bettercompatfixes.gametest.DynamicTreesFellingWearGameTests.class);
            }
        }
        if (ModList.get().isLoaded("sophisticatedstorage")) {
            event.register(SophisticatedBarrelHopperGameTests.class);
        }
    }
}
