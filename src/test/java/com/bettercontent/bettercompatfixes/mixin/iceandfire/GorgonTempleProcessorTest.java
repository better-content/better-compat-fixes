package com.bettercontent.bettercompatfixes.mixin.iceandfire;

import static com.bettercontent.bettercompatfixes.compat.GorgonTemplePlacement.ownsBlock;
import static org.junit.jupiter.api.Assertions.*;

import java.util.zip.ZipFile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

class GorgonTempleProcessorTest {
    @Test void ownerChunkAndPlacementBoundsMustBothAdmitTheBlock() {
        var wide = new BoundingBox(-32, -64, -32, 31, 319, 31);
        for (int x : new int[]{-17, -16, -1, 0, 15, 16}) {
            for (int z : new int[]{-17, -16, -1, 0, 15, 16}) {
                var pos = new BlockPos(x, 30, z);
                boolean owned = x >= -16 && x < 0 && z >= 0 && z < 16;
                assertEquals(owned, ownsBlock(-1, 0, wide, pos));
                assertEquals(owned, ownsBlock(-1, 0, null, pos));
            }
        }
        assertFalse(ownsBlock(-1, 0, wide, new BlockPos(-8, -65, 8)));
    }

    @Test void pinnedProcessorStillClearsWaterBeforeVanillaClippingAndReturnsCurrentEntry() throws Exception {
        try (var zip = new ZipFile(System.getProperty("bc.clientReload.iceandfire"));
             var in = zip.getInputStream(zip.getEntry("com/github/alexthe666/iceandfire/world/gen/processor/GorgonTempleProcessor.class"))) {
            var node = new ClassNode();
            new ClassReader(in).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            var methods = node.methods.stream().filter(m -> m.name.equals("process")).toList();
            assertEquals(1, methods.size());
            var method = methods.get(0);
            assertEquals(7, Type.getArgumentTypes(method.desc).length);
            int writes = 0, returns = 0;
            for (var op : method.instructions) {
                if (op instanceof MethodInsnNode call && call.owner.equals("net/minecraft/world/level/chunk/ChunkAccess")
                        && call.name.equals("m_6978_")) writes++;
                if (op.getOpcode() == Opcodes.ARETURN) {
                    assertEquals(Opcodes.ALOAD, op.getPrevious().getOpcode());
                    assertEquals(5, ((org.objectweb.asm.tree.VarInsnNode) op.getPrevious()).var);
                    returns++;
                }
            }
            assertEquals(1, writes);
            assertEquals(1, returns);
        }
    }
}
