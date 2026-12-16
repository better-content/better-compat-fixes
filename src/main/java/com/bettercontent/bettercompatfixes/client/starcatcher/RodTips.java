package com.bettercontent.bettercompatfixes.client.starcatcher;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class RodTips {
    private static final Frames<Player, ItemStack> TIPS = new Frames<>();
    private static PoseStack worldStack;

    private RodTips() {}

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            worldStack = event.getPoseStack();
            TIPS.begin(worldStack.last().pose(), event.getCamera().getPosition());
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            worldStack = null;
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        worldStack = null;
        TIPS.clear();
    }

    private static boolean firstPerson(Player player) {
        Minecraft mc = Minecraft.getInstance();
        return mc.options.getCameraType().isFirstPerson() && (player == mc.player || player == mc.getCameraEntity());
    }

    public static void capture(Player player, ItemStack rod, InteractionHand hand, PoseStack pose) {
        if (pose != worldStack || firstPerson(player)) return;
        // Match RenderItemBase's display context and ItemInHandRenderer's model seed.
        boolean left = hand == InteractionHand.OFF_HAND;
        var context = left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        var model = Minecraft.getInstance().getItemRenderer().getModel(rod, player.level(), player, player.getId() + context.ordinal());
        pose.pushPose();
        try {
            model.applyTransform(context, pose, left);
            TIPS.capture(player, rod, pose.last().pose());
        } finally {
            pose.popPose();
        }
    }

    public static Vec3 lookup(Player player, ItemStack rod) {
        return worldStack == null || firstPerson(player) ? null : TIPS.lookup(player, rod);
    }

    // The bobber may render before its owner. Keep at most one previous frame, keyed by identity.
    static final class Frames<P, R> {
        private record Tip<R>(R rod, Vec3 position) {}
        private Map<P, Tip<R>> current = new IdentityHashMap<>();
        private Map<P, Tip<R>> previous = new IdentityHashMap<>();
        private final Matrix4f inverseView = new Matrix4f();
        private Vec3 camera;

        void begin(Matrix4fc view, Vec3 camera) {
            var spare = previous;
            previous = current;
            current = spare;
            current.clear();
            inverseView.set(view).invert();
            this.camera = camera;
        }

        void capture(P player, R rod, Matrix4fc modelView) {
            // Center of texel (14, 0) on the centered 16x16 Starcatcher cast model.
            var tip = modelView.transformPosition(new Vector3f(6.5f / 16, 7.5f / 16, 0));
            inverseView.transformPosition(tip);
            current.put(player, new Tip<>(rod, camera.add(tip.x, tip.y, tip.z)));
        }

        Vec3 lookup(P player, R rod) {
            var tip = current.get(player);
            if (tip == null) tip = previous.get(player);
            return tip != null && tip.rod == rod ? tip.position : null;
        }

        void clear() {
            current.clear();
            previous.clear();
        }
    }
}
