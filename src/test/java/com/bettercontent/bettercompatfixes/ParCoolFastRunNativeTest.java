package com.bettercontent.bettercompatfixes;

import static com.bettercontent.bettercompatfixes.ParCoolDodgeNativeContractTest.*;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

final class ParCoolFastRunNativeTest {
    @Test
    void nativeFastRunUsesItsOwnAnimationAndNoLocalStowOverride() throws Exception {
        try (var zip = nativeJar()) {
            var owner = "common/action/impl/FastRun";
            assertEquals(List.of("FAST_MOVE"), fields(method(zip, owner, "getKeyBind")));
            var client = method(zip, owner, "onStartInClient");
            assertTrue(fields(client).contains("FAST_RUN"));
            assertTrue(calls(client).contains("start"));
            assertTrue(fields(method(zip, owner, "onStartInLocalClient")).contains("sprintMarks"));
        }
        assertFalse(Files.exists(Path.of("src/main/java/com/bettercontent/bettercompatfixes/mixin/epicfight/EpicParCoolFastRunStowMixin.java")));
    }
}
