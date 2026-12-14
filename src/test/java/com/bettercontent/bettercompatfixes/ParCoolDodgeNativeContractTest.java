package com.bettercontent.bettercompatfixes;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.zip.ZipFile;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.*;

/** Contract against the unmodified 1.20.1 ParCool artifact, not a remapped development copy. */
final class ParCoolDodgeNativeContractTest {
    static ZipFile nativeJar() throws Exception {
        var jar = Path.of(System.getProperty("bc.parcool.native"));
        assertEquals("41c6c1942042076368661fdae8aa6a64641563f5", HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-1").digest(Files.readAllBytes(jar))));
        return new ZipFile(jar.toFile());
    }

    static MethodNode method(ZipFile zip, String owner, String name) throws Exception {
        var node = new ClassNode();
        try (var in = zip.getInputStream(zip.getEntry("com/alrex/parcool/" + owner + ".class"))) {
            new ClassReader(in).accept(node, ClassReader.SKIP_FRAMES);
        }
        return node.methods.stream().filter(m -> m.name.equals(name)).findFirst().orElseThrow();
    }

    static List<String> calls(MethodNode method) {
        return Arrays.stream(method.instructions.toArray()).filter(MethodInsnNode.class::isInstance)
                .map(MethodInsnNode.class::cast).map(c -> c.name).toList();
    }

    static List<String> fields(MethodNode method) {
        return Arrays.stream(method.instructions.toArray()).filter(FieldInsnNode.class::isInstance)
                .map(FieldInsnNode.class::cast).map(f -> f.name).toList();
    }

    @Test
    void nativeDodgeChecksDirectionalInputGroundRecoveryPermissionAndCost() throws Exception {
        try (var zip = nativeJar()) {
            var dodge = "common/action/impl/Dodge";
            assertEquals(List.of("DODGE"), fields(method(zip, dodge, "getKeyBind")));
            var start = method(zip, dodge, "canStart");
            assertTrue(fields(start).containsAll(List.of("FORWARD", "BACKWARD", "LEFT", "RIGHT")));
            assertTrue(calls(start).contains("isActive"));
            assertEquals(4, calls(start).stream().filter("getMovementInput"::equals).count());
            var recovery = calls(method(zip, "api/action/ContinuableAction", "isReadyToStart"));
            assertEquals(List.of("getNotDoingTick", "isReadyToStart"), recovery);
            var action = "api/action/Action";
            assertTrue(calls(method(zip, action, "isReadyToStart")).containsAll(List.of("isPossible", "post", "canStart")));
            assertTrue(calls(method(zip, action, "isPossible")).containsAll(List.of("isExhausted", "needOnGround", "permit")));
            assertTrue(calls(method(zip, "common/Parkourability", "permit")).containsAll(List.of("learned", "isEnabledByPlayer")));
            assertEquals(1, calls(method(zip, action, "start")).stream().filter("takeCost"::equals).count());
            assertEquals(1, calls(method(zip, action, "takeCost")).stream().filter("consume"::equals).count());
        }
    }

    @Test
    void nativeSkillPrerequisitesAreNotTheSameForDodgeAndBreakfall() throws Exception {
        try (var zip = nativeJar(); var in = zip.getInputStream(zip.getEntry("data/parcool/parcool/skilltree/runs.json"))) {
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            assertEquals("parcool:fast_run", root.get("action").getAsString());
            for (var pair : List.of(List.of("trick_jump", "dodge"), List.of("vault", "breakfall"))) {
                var parent = root.getAsJsonArray("children").asList().stream().filter(e -> e.isJsonObject())
                        .map(e -> e.getAsJsonObject()).filter(e -> e.get("action").getAsString().equals("parcool:" + pair.get(0)))
                        .findFirst().orElseThrow();
                assertTrue(parent.getAsJsonArray("children").asList().stream().anyMatch(e -> e.isJsonPrimitive()
                        && e.getAsString().equals("parcool:" + pair.get(1))));
            }
        }
    }
}
