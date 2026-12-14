package com.bettercontent.bettercompatfixes;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

final class StructureGenerationImproverUnearthedResourceTest {
    @Test void nativeNoiseStageReplacesPostDecorationRockWrites() throws Exception {
        String root = "com/vivideru/sgi/";
        try (var zip = new ZipFile(System.getProperty("bc.sgi.native"))) {
            assertNull(zip.getEntry("net/mcreator/structuregenerationimprover/TerrainConformUtil.class"));
            boolean shaper = false, wrapper = false;
            for (var file : zip.stream().filter(e -> e.getName().startsWith(root) && e.getName().endsWith(".class")).toList()) {
                ClassNode type = new ClassNode();
                try (var in = zip.getInputStream(file)) {
                    new ClassReader(in).accept(type, ClassReader.SKIP_FRAMES | ClassReader.SKIP_DEBUG);
                }
                for (var method : type.methods) for (var instruction : method.instructions) {
                    if (!(instruction instanceof MethodInsnNode call)) continue;
                    assertNotEquals("applyDuringSurface", call.name);
                    assertFalse(call.owner.equals("net/minecraft/world/level/chunk/ChunkAccess")
                        && call.name.equals("m_6978_"), "Review direct chunk writes for Hyle compatibility: " + type.name);
                    if (type.name.equals(root + "mixin/NoiseBasedChunkGeneratorMixin")) {
                        shaper |= call.owner.equals(root + "worldgen/TerrainConformUtil") && call.name.equals("shaperFor");
                        wrapper |= call.owner.equals(root + "worldgen/TerrainShaper") && call.name.equals("wrapping");
                    }
                }
            }
            assertTrue(shaper && wrapper, "SGI must shape noise before surface rules and Hyle decoration");
        }
        String config = Files.readString(Path.of("src/main/resources/better_compat_fixes.mixins.json"));
        assertFalse(config.contains("sgi.ChunkGeneratorMixin"));
        assertFalse(config.contains("sgi.TerrainConformUtilMixin"));
        assertFalse(Files.readString(Path.of("src/main/java/com/bettercontent/bettercompatfixes/config/BcFixesConfig.java"))
            .contains("rerunHyleAfterSurfaceConform"));
    }
}
