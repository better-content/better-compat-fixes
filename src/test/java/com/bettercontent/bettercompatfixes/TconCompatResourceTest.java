package com.bettercontent.bettercompatfixes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

final class TconCompatResourceTest {
    @Test
    void craftingStationMixinStaysConditionallyRegistered() throws IOException {
        JsonObject config = JsonParser.parseReader(Files.newBufferedReader(
                Path.of("src/main/resources/better_compat_fixes.mixins.json"))).getAsJsonObject();

        assertEquals(
                "com.bettercontent.bettercompatfixes.compat.plugin.BetterContentMixinPlugin",
                config.get("plugin").getAsString());
        assertTrue(config.getAsJsonArray("mixins").toString()
                .contains("tconstruct.CraftingStationPolymorphMixin"));
    }

    @Test
    void buildPinsThePackTconAndPolymorphReleases() throws IOException {
        String build = Files.readString(Path.of("build.gradle.kts"));
        String modsToml = Files.readString(Path.of("src/main/resources/META-INF/mods.toml"));

        assertTrue(build.contains("curse.maven:mantle-74924:9446748"));
        assertTrue(build.contains("curse.maven:tinkers-construct-74072:8944121"));
        assertTrue(build.contains("curse.maven:polymorph-388800:6450982"));
        assertTrue(modsToml.contains("modId=\"tconstruct\""));
        assertTrue(modsToml.contains("versionRange=\"[3.12.1.231,3.13)\""));
        assertTrue(modsToml.contains("modId=\"polymorph\""));
        assertTrue(modsToml.contains("versionRange=\"[0.49.10,0.50)\""));
    }

    @Test
    void dietCacheGuardsBothVariantReadersAndTheActualInvalidator() throws IOException {
        ClassNode cache = new ClassNode();
        try (var jar = new ZipFile(System.getProperty("bc.tcon.native"))) {
            var entry = jar.getEntry("slimeknights/tconstruct/library/recipe/material/MaterialRecipeCache.class");
            new ClassReader(jar.getInputStream(entry)).accept(cache, ClassReader.SKIP_DEBUG);
        }
        String mixin = Files.readString(Path.of("src/main/java/com/bettercontent/bettercompatfixes/"
                + "mixin/tconstruct/MaterialRecipeCacheDietMixin.java"));
        for (String reader : new String[]{"getAllVariants", "getHiddenVariants"}) {
            assertTrue(cache.methods.stream().anyMatch(m -> m.name.equals(reader) && m.desc.equals("()Ljava/util/List;")));
            assertTrue(mixin.contains("\"" + reader + "\""));
        }
        int clears = 0;
        for (var method : cache.methods) {
            for (var op : method.instructions) {
                if (op instanceof FieldInsnNode field && field.getOpcode() == Opcodes.GETSTATIC
                        && field.owner.equals(cache.name) && field.name.equals("KNOWN_VARIANTS")
                        && op.getNext() instanceof MethodInsnNode call && call.name.equals("clear")) {
                    assertEquals("()V", method.desc);
                    assertTrue(mixin.contains("\"" + method.name + method.desc + "\""));
                    clears++;
                }
            }
        }
        assertEquals(1, clears);
    }

    @Test
    void pneumaticJackhammerHeadBridgeIsRegisteredOnlyWithBothProviders() throws IOException {
        final String mixins = Files.readString(Path.of("src/main/resources/better_compat_fixes.mixins.json"));
        final String plugin = Files.readString(Path.of(
                "src/main/java/com/bettercontent/bettercompatfixes/compat/plugin/BetterContentMixinPlugin.java"));
        final String policy = Files.readString(Path.of(
                "src/main/java/com/bettercontent/bettercompatfixes/compat/pneumaticcraft/TconJackhammerHeadPolicy.java"));

        assertTrue(mixins.contains("pneumaticcraft.tconhead.JackHammerDrillBitHeadMixin"));
        assertTrue(mixins.contains("pneumaticcraft.tconhead.JackhammerSetupSlotHeadMixin"));
        assertTrue(mixins.contains("pneumaticcraft.tconhead.JackHammerTconHeadMixin"));
        assertTrue(plugin.contains("PNEUMATICCRAFT_TCON_HEAD_MIXIN_PREFIX"));
        assertTrue(plugin.contains("hasMods(mods, \"pneumaticcraft\", \"tconstruct\")"));
        assertTrue(policy.contains("new ResourceLocation(\"tconstruct\", \"pick_head\")"));
        assertTrue(policy.contains("head.save(new CompoundTag())"));
    }
}
