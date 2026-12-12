package com.bettercontent.bettercompatfixes.client;

import java.util.List;
import com.bettercontent.bettercompatfixes.compat.epicfight.StyleCatalogue;
import com.bettercontent.bettercompatfixes.compat.epicfight.StyleClientState;
import com.bettercontent.bettercompatfixes.mixin.epicfight.PreviewColliderAccess;
import com.bettercontent.bettercompatfixes.mixin.epicfight.PreviewMultiAccess;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.Joint;
import yesman.epicfight.api.animation.JointTransform;
import yesman.epicfight.api.animation.Pose;
import yesman.epicfight.api.animation.property.AnimationProperty.AttackAnimationProperty;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.collider.Collider;
import yesman.epicfight.api.collider.MultiCollider;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.skill.BasicAttack;
import yesman.epicfight.skill.SkillDataKeys;
import yesman.epicfight.skill.SkillSlots;

/** Sample EF's contact poses against just the aimed hitbox. Never play an animation or transform a shared collider. */
final class EpicMeleePreview {
    private EpicMeleePreview() {}

    static boolean reaches(LocalPlayerPatch patch, Entity target) {
        var player = patch.getOriginal();
        if (!player.onGround() || player.isPassenger() || !patch.canPlayAttackAnimation()) return false;
        var basic = patch.getSkill(SkillSlots.BASIC_ATTACK);
        if (basic == null || !(basic.getSkill() instanceof BasicAttack)) return false;
        var key = SkillDataKeys.COMBO_COUNTER.get();
        if (!basic.getDataManager().hasData(key)) return false;
        int counter = basic.getDataManager().getDataValue(key);
        var held = patch.getHoldingItemCapability(InteractionHand.MAIN_HAND);
        var style = StyleClientState.snapshot();
        var selected = style.motions();
        AttackAnimation animation;
        if (!style.selected().isEmpty() && StyleCatalogue.melee(held)) {
            int i = MeleeContactSamples.nextIndex(selected.size(), counter, player.isSprinting());
            if (i < 0) return false;
            var accessor = AnimationManager.byKey(selected.get(i));
            if (accessor == null || !(accessor.get() instanceof AttackAnimation attack)) return false;
            animation = attack;
        } else {
            var nativeCombo = held.getAutoAttackMotion(patch);
            int i = MeleeContactSamples.nextIndex(nativeCombo == null ? 0 : nativeCombo.size(), counter, player.isSprinting());
            if (i < 0 || nativeCombo.get(i) == null) return false;
            animation = nativeCombo.get(i).get();
        }
        if (animation == null) return false;
        boolean heldOverride = selected.contains(animation.getRegistryName()); // same rule as StyleCombat.collide
        float speed = animation.getPlaySpeed(patch, animation);
        if (!Float.isFinite(speed) || speed <= 0) return false;
        var window = new MeleeContactSamples();
        var model = OpenMatrix4f.createTranslation(-(float)player.getX(), (float)player.getY(), -(float)player.getZ())
                .mulBack(patch.getModelMatrix(1));
        int extra = animation.getProperty(AttackAnimationProperty.EXTRA_COLLIDERS).orElse(0);
        for (var phase : animation.phases) {
            float end = Math.min(phase.contact, animation.getTotalTime());
            if (!Float.isFinite(phase.preDelay) || !Float.isFinite(end) || end < phase.preDelay) continue;
            for (var pair : phase.getColliders()) {
                Collider shape = pair.getSecond();
                var live = patch.getColliderMatching(heldOverride ? InteractionHand.MAIN_HAND : phase.hand);
                if (shape == null || (heldOverride && live != null)) shape = live;
                if (shape == null) continue;
                boolean multi = shape instanceof MultiCollider<?>;
                var shapes = multi ? ((PreviewMultiAccess)shape).betterContent$samples() : List.of(shape);
                int n = shapes.size();
                if (n == 0) continue;
                int samples = multi ? Math.max(n, Math.round((n + (float)extra) * speed)) : 1;
                // Clamp each simulated tick to the phase's contact interval as EF does on hit ticks.
                if (window.hits(phase.preDelay, end, speed, n, samples, (index, time) -> {
                    Collider original = shapes.get(index);
                    Collider copy = original.deepCopy();
                    if (copy == null || copy == original) return false;
                    var transform = jointPose(patch, animation, pair.getFirst(), time);
                    ((PreviewColliderAccess)copy).betterContent$transformCopy(transform.mulFront(model));
                    return copy.isCollide(target);
                })) return true;
            }
        }
        return false;
    }

    private static OpenMatrix4f jointPose(LocalPlayerPatch patch, AttackAnimation attack, Joint joint, float time) {
        var rig = patch.getArmature();
        if (!rig.rootJoint.equals(joint)) return rig.getBoundTransformFor(attack.getPoseByTime(patch, time, 1), joint);
        var pose = new Pose();
        pose.putJointData("Root", JointTransform.empty());
        attack.modifyPose(attack, pose, patch, time, 1);
        return pose.orElseEmpty("Root").getAnimationBoundMatrix(joint, new OpenMatrix4f()).removeTranslation();
    }
}
