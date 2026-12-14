package com.bettercontent.bettercompatfixes;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

import static org.junit.jupiter.api.Assertions.*;

class ColdSweatWaterContractTest {
    private static final String MANAGER = "com/momosoftworks/coldsweat/compat/CompatManager";
    private static final String ADAPTER = "com/bettercontent/bettercompatfixes/mixin/thirst/ColdSweatWaterMixin";

    @Test void nativeRegistrationStillUsesPrivateFlagAndNotTheAdaptedGetter() throws IOException {
        var methods = read(MANAGER).methods.stream().filter(m -> m.name.equals("registerEventHandlers")).toList();
        assertEquals(1, methods.size());
        int flags = 0;
        for (var op : methods.get(0).instructions) {
            if (op instanceof FieldInsnNode f && f.getOpcode() == Opcodes.GETSTATIC && f.name.equals("THIRST_LOADED")) flags++;
            if (op instanceof MethodInsnNode call) assertNotEquals("isThirstLoaded", call.name);
        }
        assertEquals(1, flags);
    }

    @Test void delegatesOnlyToInstalledPurityApiWithAllFourNativeOperations() throws IOException {
        var expected = calls(MANAGER + "$Thirst", "cn/mlus/thirst/content/purity/WaterPurity");
        var actual = calls("com/bettercontent/bettercompatfixes/mixin/thirst/ColdSweatPurityMixin", "dev/ghen/thirst/content/purity/WaterPurity");
        assertEquals(4, expected.size());
        assertEquals(expected, actual);
        var api = read("dev/ghen/thirst/content/purity/WaterPurity");
        assertTrue(api.methods.stream().filter(m -> (m.access & Opcodes.ACC_STATIC) != 0)
                .map(m -> m.name + m.desc).toList().containsAll(actual));
        assertEquals(Set.of("addDrink(Lnet/minecraft/world/item/Item;II)V",
                "addContainer(Ldev/ghen/thirst/content/purity/ContainerWithPurity;)V"),
                calls(ADAPTER, "dev/ghen/thirst/foundation/common/event/RegisterThirstValueEvent"));
    }

    private static Set<String> calls(String name, String owner) throws IOException {
        Set<String> result = new HashSet<>();
        for (var method : read(name).methods) for (var op : method.instructions) {
            if (op instanceof MethodInsnNode call && call.owner.equals(owner)) result.add(call.name + call.desc);
        }
        return result;
    }

    private static ClassNode read(String name) throws IOException {
        var node = new ClassNode();
        try (var in = ColdSweatWaterContractTest.class.getResourceAsStream("/" + name + ".class")) {
            assertNotNull(in, name);
            new ClassReader(in).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        }
        return node;
    }
}
