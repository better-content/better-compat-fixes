package com.bettercontent.bettercompatfixes;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

import static org.junit.jupiter.api.Assertions.*;

class StarcatcherLineNativeContractTest {
    private static final String BOB = "com/wdiscute/starcatcher/bobentity/FishingBobRenderer";
    private static final String ITEM = "yesman/epicfight/client/renderer/patched/item/RenderItemBase";
    private static final String ROOT = "com/bettercontent/bettercompatfixes/";

    private static ClassNode type(ZipFile jar, String name) throws IOException {
        var entry = jar.getEntry(name + ".class");
        assertNotNull(entry, name);
        var node = new ClassNode();
        new ClassReader(jar.getInputStream(entry)).accept(node, 0);
        return node;
    }

    @Test void pinnedBobberUsesThePlayerEndpointAndEpicFightAppliesTheJointBeforeCapture() throws IOException {
        try (var star = new ZipFile(System.getProperty("bc.starcatcher.native"));
             var epic = new ZipFile(System.getProperty("bc.markerRender.8049910"))) {
            var bob = type(star, BOB);
            String endpoint = "(Lnet/minecraft/world/entity/player/Player;FF)Lnet/minecraft/world/phys/Vec3;";
            assertTrue(bob.methods.stream().anyMatch(m -> m.name.equals("getPlayerHandPos") && m.desc.equals(endpoint)));
            int calls = 0;
            for (var method : bob.methods) {
                for (var insn : method.instructions) {
                    if (insn instanceof MethodInsnNode c && c.owner.equals(BOB) && c.name.equals("getPlayerHandPos")
                            && c.desc.equals(endpoint)) calls++;
                }
            }
            assertEquals(1, calls);
            var draw = type(epic, ITEM).methods.stream().filter(m -> m.name.equals("renderItemInHand")).findFirst().orElseThrow();
            boolean posed = false;
            int reads = 0;
            for (var insn : draw.instructions) {
                if (insn instanceof MethodInsnNode c && c.owner.equals("yesman/epicfight/api/utils/math/MathUtils")
                        && c.name.equals("mulStack")) posed = true;
                if (insn instanceof FieldInsnNode f && f.getOpcode() == Opcodes.GETSTATIC && f.owner.equals(ITEM)
                        && f.name.equals("itemInHandRenderer") && f.desc.equals("Lnet/minecraft/client/renderer/ItemInHandRenderer;")) {
                    assertTrue(posed);
                    reads++;
                }
            }
            assertEquals(1, reads);
        }
    }

    @Test void runtimeShipsOnlyTheTwoClientRenderHooksForStarcatcher() throws IOException {
        try (var jar = new ZipFile("build/libs/better-compat-fixes-0.1.9.jar")) {
            var config = JsonParser.parseReader(new InputStreamReader(jar.getInputStream(
                    jar.getEntry("better_compat_fixes.mixins.json")), StandardCharsets.UTF_8)).getAsJsonObject();
            for (String side : List.of("mixins", "server", "client")) {
                var hooks = config.getAsJsonArray(side).asList().stream().map(e -> e.getAsString())
                        .filter(name -> name.startsWith("starcatcher.")).sorted().toList();
                assertEquals(side.equals("client") ? List.of("starcatcher.FishingLineMixin", "starcatcher.RodPoseMixin")
                        : List.of(), hooks, side);
            }
            type(jar, ROOT + "client/starcatcher/RodTips");
            for (String name : List.of("RodPoseMixin", "FishingLineMixin")) {
                var entry = jar.getEntry(ROOT + "mixin/starcatcher/" + name + ".class");
                assertNotNull(entry);
                String bytes = new String(jar.getInputStream(entry).readAllBytes(), StandardCharsets.ISO_8859_1);
                assertTrue(bytes.contains(name.equals("RodPoseMixin") ? ITEM : BOB));
                assertTrue(bytes.contains("com/wdiscute/starcatcher/SCTags"));
                assertTrue(bytes.contains(ROOT + "client/starcatcher/RodTips"));
            }
        }
    }
}
