package com.bettercontent.bettercompatfixes;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ForgeEndertechChunkReadinessResourceTest {
    private static final Path MAIN = Path.of("src/main/java/com/bettercontent/bettercompatfixes");
    @Test void notificationUsesResidentChunksWithoutReplacingNativeTickLifecycle() throws Exception {
        assertFalse(Files.exists(MAIN.resolve("mixin/forgeendertech/WorldDataChunkReadinessMixin.java")));
        var node = new org.objectweb.asm.tree.ClassNode();
        try (var stream = getClass().getResourceAsStream("/com/endertech/minecraft/forge/world/GameWorld$WorldData.class")) {
            assertNotNull(stream);
            new org.objectweb.asm.ClassReader(stream).accept(node, 0);
        }
        var tick = node.methods.stream().filter(m -> m.name.equals("onLevelTick")).findFirst().orElseThrow();
        var calls = new java.util.ArrayList<String>();
        for (var op : tick.instructions) if (op instanceof org.objectweb.asm.tree.MethodInsnNode call) {
            assertFalse(java.util.Set.of("getChunk", "getChunkFuture", "addRegionTicket").contains(call.name));
            if (java.util.Set.of("isFullChunkFutureReady", "getChunkNow", "onChunkFullyLoaded").contains(call.name)) calls.add(call.name);
        }
        assertEquals(java.util.List.of("isFullChunkFutureReady", "getChunkNow", "onChunkFullyLoaded"), calls);
    }
    @Test void versionPinnedNativeStateRegressionIsRegisteredAndPackaged() throws Exception {
        String plugin = Files.readString(MAIN.resolve("compat/plugin/BetterContentMixinPlugin.java"));
        assertTrue(plugin.contains("hasVersion(mods, \"forgeendertech\", \"11.1.12.0\")"));
        String config = Files.readString(Path.of("src/main/resources/better_compat_fixes.mixins.json"));
        assertTrue(!config.contains("forgeendertech.WorldDataChunkReadinessMixin") && config.contains("forgeendertech.WorldDataAccessor"));
        String entry = Files.readString(MAIN.resolve("BetterContentFixes.java"));
        assertTrue(entry.contains("if (ModList.get().isLoaded(\"forgeendertech\")) {\n            event.register(ForgeEndertechChunkReadyGameTests.class);\n        }"),
                "consumer test classpaths without ForgeEndertech must not resolve its native event regression");
        String tests = Files.readString(MAIN.resolve("gametest/ForgeEndertechChunkReadyGameTests.java"));
        assertTrue(tests.contains("GameWorld.WorldData.onLevelTick(tick)"));
        assertTrue(tests.contains("delivered.get() == 1"));
        assertTrue(tests.contains("pending.containsKey(missing)") && tests.contains("level.getGameTime() - 100"));
        assertFalse(tests.contains("java.lang.reflect"));
    }
}
