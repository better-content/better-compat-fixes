package com.bettercontent.bettercompatfixes.compat;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

/** Inspect the pinned Gradle-fetched native artifact, not a historical decompiler/log output. */
final class DeepVoidNativeProcedureTest {
    @Test
    void pinnedTemplePlacementHasFourAnchorReadsAndTwoInlineFloorReads() throws Exception {
        try (InputStream input = getClass().getResourceAsStream(
                "/net/sombrius/thedeepvoid/procedures/CultTemplePlacementProcedure.class")) {
            assertNotNull(input);
            ClassNode type = new ClassNode();
            new ClassReader(input).accept(type, 0);
            assertFalse(type.methods.stream().anyMatch(method -> method.name.startsWith("lambda$execute$")));
            var method = type.methods.stream().filter(candidate -> candidate.name.equals("execute")
                    && candidate.desc.equals("(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;)V"))
                    .findFirst().orElseThrow();
            int heights = 0, conversions = 0, floors = 0;
            for (var instruction : method.instructions) {
                if (instruction instanceof FieldInsnNode field && field.name.equals("HOLESTRUCTUREY")) heights++;
                if (instruction instanceof MethodInsnNode call && call.owner.equals("java/lang/Double")
                        && call.name.equals("doubleValue")) {
                    conversions++;
                    if (call.getNext().getOpcode() == org.objectweb.asm.Opcodes.DCONST_1
                            && call.getNext().getNext().getOpcode() == org.objectweb.asm.Opcodes.DADD) floors++;
                }
            }
            assertEquals(6, heights);
            assertEquals(heights, conversions, "Selector must replace only hole heights");
            assertEquals(2, floors, "Both inline floor openings use anchor + 1");
        }
    }

    @Test
    void pinnedNativeFallProcedureHasExactlyThreeAbsoluteThresholdConversions() throws Exception {
        try (InputStream input = getClass().getResourceAsStream(
                "/net/sombrius/thedeepvoid/procedures/IfPlayerFallsInVoidProcedure.class")) {
            assertNotNull(input, "Pinned Deep Void fixture must be on the test classpath");
            ClassNode type = new ClassNode();
            new ClassReader(input).accept(type, 0);
            var execute = type.methods.stream().filter(method -> method.name.equals("execute")
                    && method.desc.equals("(Lnet/minecraftforge/eventbus/api/Event;DDLnet/minecraft/world/entity/Entity;)V"))
                    .findFirst().orElseThrow();
            int heights = 0;
            int conversions = 0;
            int guards = 0;
            for (var instruction : execute.instructions) {
                if (instruction instanceof FieldInsnNode field
                        && field.owner.equals("net/sombrius/thedeepvoid/configuration/DeepVoidConfigConfiguration")) {
                    if (field.name.equals("TELEPORTHEIGHT")) heights++;
                    if (field.name.equals("PLAYERSTELEPORTINVOID") || field.name.equals("ALLOWOTHERWORLDTP")
                            || field.name.equals("PLAYERSTELEPORTINEND")) guards++;
                }
                if (instruction instanceof MethodInsnNode call && call.owner.equals("java/lang/Double")
                        && call.name.equals("doubleValue") && call.desc.equals("()D")) conversions++;
            }
            assertEquals(3, heights, "normal, any-dimension and End fall routes must all be covered");
            assertEquals(3, conversions, "Exact expression selector must cover only the three thresholds");
            assertEquals(3, guards, "Native enable/eligibility guards must remain present");
        }
    }
}
