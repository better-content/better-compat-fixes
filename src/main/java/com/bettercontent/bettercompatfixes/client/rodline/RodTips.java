package com.bettercontent.bettercompatfixes.client.rodline;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.IdentityHashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = "better_compat_fixes", value = Dist.CLIENT)
public final class RodTips {
    private record Tip(ItemStack stack, Vec3 pos) {}
    private static Map<Player,Tip> current = new IdentityHashMap<>(), previous = new IdentityHashMap<>();
    private static final Matrix4f inverseView = new Matrix4f();
    private static PoseStack worldStack;
    private static Vec3 camera;

    @SubscribeEvent
    public static void logout(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut e) {
        current.clear(); previous.clear(); worldStack = null;
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent e) {
        if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            var spare = previous; previous = current; current = spare; current.clear();
            worldStack = e.getPoseStack();
            inverseView.set(worldStack.last().pose()).invert();
            camera = e.getCamera().getPosition();
        } else if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) worldStack = null;
    }

    private static boolean firstPerson(Player p) {
        var mc = Minecraft.getInstance();
        return mc.getCameraEntity() == p && mc.options.getCameraType().isFirstPerson();
    }

    public static void capture(Player p, ItemStack item, InteractionHand hand, PoseStack pose) {
        if (worldStack != pose || firstPerson(p)) return;
        boolean left = hand == InteractionHand.OFF_HAND;
        var context = left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        var model = Minecraft.getInstance().getItemRenderer().getModel(item, p.level(), p, p.getId() + context.ordinal());
        pose.pushPose();
        try {
            model.applyTransform(context, pose, left);
            // Generated handheld model: center the model, then aim near the upper-right texel.
            var tip = pose.last().pose().transformPosition(new Vector3f(0.40625f, 0.46875f, 0));
            inverseView.transformPosition(tip);
            current.put(p, new Tip(item, camera.add(tip.x, tip.y, tip.z)));
        } finally { pose.popPose(); }
    }

    public static Vec3 lookup(Player p, ItemStack rod) {
        if (worldStack == null || firstPerson(p)) return null;
        Tip tip = current.get(p);
        if (tip == null) tip = previous.get(p);
        return tip != null && tip.stack == rod ? tip.pos : null;
    }
}
