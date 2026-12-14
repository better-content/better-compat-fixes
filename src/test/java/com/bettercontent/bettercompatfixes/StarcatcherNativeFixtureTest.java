package com.bettercontent.bettercompatfixes;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StarcatcherNativeFixtureTest {
    private static String sha256(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    @Test void unusedDeepVoidGeneratorsAreExplicitlyIsolatedWithoutChangingNativeTypes() throws Exception {
        assertFalse(Files.exists(Path.of("build/resources/nativeFixture/data/the_deep_void/dimension/the_pit.json")));
        for (String name : new String[]{"deep_void", "endless_abyss"}) {
            String path = "data/the_deep_void/dimension/" + name + ".json";
            var fixture = JsonParser.parseString(Files.readString(Path.of("build/resources/nativeFixture/" + path))).getAsJsonObject();
            assertEquals("the_deep_void:" + name, fixture.get("type").getAsString());
            assertEquals("minecraft:flat", fixture.getAsJsonObject("generator").get("type").getAsString());
            var settings = fixture.getAsJsonObject("generator").getAsJsonObject("settings");
            assertFalse(settings.get("features").getAsBoolean());
            assertTrue(settings.getAsJsonArray("layers").isEmpty());
            assertFalse(Files.exists(Path.of("build/resources/main/" + path)));
        }
    }

    @Test void respiteParityCopiesOnlyExactAuthoredRepairsWithoutShippingThem() throws Exception {
        for (String relative : new String[]{"recipes/filling/water_cup.json", "recipes/pouring/water_cup.json",
                "recipes/emptying/water_cup.json", "loot_tables/blocks/kettle.json", "advancements/main/stunt_tea_bush.json"}) {
            assertArrayEquals(Files.readAllBytes(Path.of("../../better-content-modpack/kubejs/data/farmersrespite/" + relative)),
                    Files.readAllBytes(Path.of("build/resources/nativeFixture/data/farmersrespite/" + relative)));
            assertFalse(Files.exists(Path.of("build/resources/main/data/farmersrespite/" + relative)));
        }
    }

    @Test void pinnedNativeProviderNoLongerRequiresOptionalFilletOverride() throws Exception {
        var nativeJar = Path.of(System.getProperty("bc.starcatcher.native"));
        assertEquals("e54be1612bf8d3d8da266c4d040045601e67836ad73fd69eae102e3469fe40b8", sha256(Files.readAllBytes(nativeJar)));
        String recipe = "data/starcatcher/recipes/aquaculture_fillet.json";
        try (var zip = new ZipFile(nativeJar.toFile())) {
            assertNull(zip.getEntry(recipe));
            assertNotNull(zip.getEntry("data/starcatcher/tags/items/baits.json"));
            assertNotNull(zip.getEntry("com/wdiscute/starcatcher/blocks/tacklebox/TackleBoxMenu.class"));
        }
        for (String root : new String[]{"../../better-content-modpack/kubejs", "build/resources/nativeFixture", "build/resources/main"}) {
            assertFalse(Files.exists(Path.of(root, recipe)), root);
            assertFalse(Files.exists(Path.of(root, "data/starcatcher/tags/items/baits.json")), root);
        }
    }
}
