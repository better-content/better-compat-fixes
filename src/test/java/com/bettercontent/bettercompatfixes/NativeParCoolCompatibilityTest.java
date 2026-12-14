package com.bettercontent.bettercompatfixes;

import static com.bettercontent.bettercompatfixes.ParCoolDodgeNativeContractTest.*;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

final class NativeParCoolCompatibilityTest {
    @Test
    void noBridgeCancellationOrKeyConflictOverrideRemains() throws Exception {
        var root = Path.of("src/main/java/com/bettercontent/bettercompatfixes");
        var canceller = Files.readString(root.resolve("compat/interfacefix/UpstreamMixinCanceller.java"));
        assertFalse(canceller.contains("epicparcool"));
        assertFalse(canceller.contains("ParCoolMixinAnimation"));
        assertTrue(canceller.contains("case CHAIN"));
        assertTrue(canceller.contains("case VIBRATION"));
        assertFalse(Files.exists(root.resolve("mixin/epicfight/EpicParCoolDodgeKeyConflictMixin.java")));
        assertFalse(Files.exists(root.resolve("client/DodgeKeyConflictPolicy.java")));
        assertFalse(Files.exists(root.resolve("client/ArrowDodgeAnimationInputs.java")));
    }

    @Test
    void nativeDodgeRetainsItsOwnAnimationSelection() throws Exception {
        try (var zip = nativeJar()) {
            var start = method(zip, "common/action/impl/Dodge", "onStartInClient");
            assertTrue(fields(start).containsAll(List.of("DODGE_BACK", "DODGE_FRONT", "DODGE_RIGHT")));
            assertEquals(4, calls(start).stream().filter("start"::equals).count());
            assertNotNull(zip.getEntry("com/alrex/parcool/extern/epicfight/EpicFightManager.class"));
            assertTrue(fields(method(zip, "config/ParCoolConfig$Server", "<init>")).contains("PARCOOL_STAMINA"));
        }
    }

    @Test
    void acceptedActionIsPostedAfterStartOnNetworkPath() throws Exception {
        try (var zip = nativeJar()) {
            var packet = "common/network/PlayerActionPacket$1";
            assertTrue(calls(method(zip, packet, "handleInLogicalServer")).contains("processPlayer"));
            var body = method(zip, packet, "processPlayer");
            boolean started = false, created = false, posted = false;
            for (var insn : body.instructions) {
                if (!(insn instanceof org.objectweb.asm.tree.MethodInsnNode call)) continue;
                if (call.owner.endsWith("/action/Action") && call.name.equals("start")) started = true;
                if (started && call.owner.endsWith("/ParCoolActionEvent$Start$Post") && call.name.equals("<init>")) created = true;
                if (created && call.name.equals("post")) posted = true;
            }
            assertTrue(posted);
        }
    }
}
