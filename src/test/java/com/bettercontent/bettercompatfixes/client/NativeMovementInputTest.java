package com.bettercontent.bettercompatfixes.client;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

final class NativeMovementInputTest {
    @Test
    void noGestureListenerOrSprintOverrideShips() {
        for (var name : List.of("ArrowDoubleTapDodgeClient", "DirectionalDoubleTapTracker",
                "ArrowDodgeAnimationInputs", "ParCoolDirectionalDodgeClient", "VanillaDoubleTapSprintSuppressor")) {
            assertNull(getClass().getResource(name + ".class"), name);
        }
        assertFalse(Files.exists(Path.of("src/main/java/com/bettercontent/bettercompatfixes/mixin/minecraft/LocalPlayerSprintMixin.java")));
    }
}
