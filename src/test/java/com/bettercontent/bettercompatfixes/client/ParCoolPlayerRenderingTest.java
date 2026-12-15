package com.bettercontent.bettercompatfixes.client;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Method;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

/** Exercise the compiled listener without bootstrapping a client or loading the optional mods. */
public final class ParCoolPlayerRenderingTest {
    private static Method listener() throws Exception {
        var writer = new ClassWriter(0);
        try (var input = ParCoolPlayerRenderingTest.class.getResourceAsStream("ParCoolPlayerRendering.class")) {
            assertNotNull(input);
            new ClassReader(input).accept(new ClassRemapper(writer, new Remapper() {
                @Override public String map(String name) {
                    if (name.startsWith("com/alrex/parcool/") || name.startsWith("yesman/epicfight/")
                            || name.startsWith("net/minecraft/world/entity/")) {
                        return Type.getInternalName(ParCoolPlayerRenderingTest.class) + "$" + name.substring(name.lastIndexOf('/') + 1);
                    }
                    return name;
                }
            }), 0);
        }
        var bytes = writer.toByteArray();
        var handler = new ClassLoader(ParCoolPlayerRenderingTest.class.getClassLoader()) {
            Class<?> load() { return defineClass(null, bytes, 0, bytes.length); }
        }.load();
        return handler.getMethod("onRender", RenderEpicFightPlayerEvent.class);
    }

    @Test void handoffFollowsTheRenderedPlayerAndEndsWithThePose() throws Exception {
        var render = listener();
        var actor = new Player();
        var peer = new Player();
        actor.parkour.firstPerson = true;
        assertTrue(epic(render, actor));
        assertFalse(epic(render, peer));
        actor.parkour.firstPerson = false;
        assertFalse(epic(render, actor));
        actor.parkour.pose = new BlendingModelTransform(new ModelTransform(), .1f);
        assertFalse(epic(render, actor), "retain the native fade");
        actor.parkour.pose = new BlendingModelTransform(new ModelTransform(), 0f);
        assertTrue(epic(render, actor));
        actor.parkour.pose = new BlendingModelTransform(ModelTransform.NO_TRANSFORMATION, 1f);
        assertTrue(epic(render, actor));
        actor.parkour.pose = null;
        assertTrue(epic(render, actor));
        assertFalse(epic(render, peer));
    }

    @Test void combatOnEitherLayerAndItemUseTakePriority() throws Exception {
        var render = listener();
        var player = new Player();
        for (var layer : player.animator.layers) {
            layer.mainFrame = true;
            assertTrue(epic(render, player));
            layer.off = true;
            assertFalse(epic(render, player));
        }
        player.animator.overlay = LivingMotions.BLOCK;
        assertTrue(epic(render, player));
        player.animator.overlay = LivingMotions.NONE;
        assertFalse(epic(render, player));
        player.usingItem = true;
        assertTrue(epic(render, player));
    }

    @Test void neverOverridesAnotherListenerOrAnIneligibleModel() throws Exception {
        var render = listener();
        var event = new RenderEpicFightPlayerEvent(null);
        event.epic = false;
        render.invoke(null, event);
        assertFalse(event.epic);
        var player = new Player();
        player.battle = false;
        assertTrue(epic(render, player));
        player.battle = true;
        player.riding = true;
        assertTrue(epic(render, player));
        player.riding = false;
        player.abilities.flying = true;
        assertTrue(epic(render, player));
    }

    private static boolean epic(Method render, Player player) throws Exception {
        var event = new RenderEpicFightPlayerEvent(new PlayerPatch(player));
        render.invoke(null, event);
        return event.epic;
    }

    public static class RenderEpicFightPlayerEvent {
        final PlayerPatch patch;
        boolean epic = true;
        RenderEpicFightPlayerEvent(PlayerPatch patch) { this.patch = patch; }
        public boolean getShouldRender() { return epic; }
        public void setShouldRender(boolean value) { epic = value; }
        public PlayerPatch getPlayerPatch() { return patch; }
    }
    public record PlayerPatch(Player player) {
        public Entity getOriginal() { return player; }
        public boolean isEpicFightMode() { return player.battle; }
        public ClientAnimator getClientAnimator() { return player.animator; }
    }
    public static class Entity {}
    public static class Abilities { public boolean flying; }
    public interface IPlayerAnimatorHolder { PlayerAnimator getParCoolPlayerAnimator(); }
    public static class Player extends Entity implements IPlayerAnimatorHolder {
        final PlayerAnimator parkour = new PlayerAnimator();
        final ClientAnimator animator = new ClientAnimator();
        final Abilities abilities = new Abilities();
        boolean battle = true, riding, usingItem;
        public PlayerAnimator getParCoolPlayerAnimator() { return parkour; }
        public boolean isAlive() { return true; }
        public boolean isPassenger() { return riding; }
        public boolean isFallFlying() { return false; }
        public Abilities getAbilities() { return abilities; }
        public boolean isUsingItem() { return usingItem; }
    }
    public static class PlayerAnimator {
        boolean firstPerson;
        BlendingModelTransform pose = new BlendingModelTransform(new ModelTransform(), 1f);
        public BlendingModelTransform getCurrentTransformation() { return pose; }
        public boolean isFirstPersonViewPlayer() { return firstPerson; }
    }
    public record BlendingModelTransform(ModelTransform transformation, float blendFactor) {}
    public static class ModelTransform { public static final ModelTransform NO_TRANSFORMATION = new ModelTransform(); }
    public interface LivingMotion {}
    public enum LivingMotions implements LivingMotion { RUN, BLOCK, NONE }
    public static class ClientAnimator {
        final Layer[] layers = {new Layer(), new Layer()};
        LivingMotion overlay = LivingMotions.RUN;
        public LivingMotion currentMotion() { return LivingMotions.RUN; }
        public LivingMotion currentCompositeMotion() { return overlay; }
        public boolean iterVisibleLayersUntilFalse(Function<Layer, Boolean> visit) {
            for (var layer : layers) if (!visit.apply(layer)) return false;
            return true;
        }
    }
    public static class Layer {
        boolean off, mainFrame;
        public final AnimationPlayer animationPlayer = new AnimationPlayer(() -> new DynamicAnimation(mainFrame));
        public boolean isOff() { return off; }
    }
    public record AnimationPlayer(AssetAccessor getAnimation) {}
    public interface AssetAccessor { Object get(); }
    public record DynamicAnimation(boolean isMainFrameAnimation) {}
}
