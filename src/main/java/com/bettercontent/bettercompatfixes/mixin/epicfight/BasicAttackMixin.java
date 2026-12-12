package com.bettercontent.bettercompatfixes.mixin.epicfight;

import com.bettercontent.bettercompatfixes.compat.epicfight.StyleCombat;
import java.util.List;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.animation.types.MainFrameAnimation;
import yesman.epicfight.world.entity.eventlistener.ComboCounterHandleEvent.Causal;
import yesman.epicfight.skill.BasicAttack;
import yesman.epicfight.skill.SkillDataKey;
import yesman.epicfight.skill.SkillDataManager;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;

@Mixin(value = BasicAttack.class, remap = false)
public abstract class BasicAttackMixin {
    // EF keeps the next strike index on the server. Mirror changed values using its own
    // skill-data packet; never predict by counting client clicks or altering the index.
    @Redirect(method = "executeOnServer", at = @At(value = "INVOKE", target = SET_DATA), require = 1, allow = 1)
    private void betterContentFixes$advance(SkillDataManager data, SkillDataKey<Object> key, Object value) {
        syncCounter(data, key, value);
    }

    @Redirect(method = "setComboCounterWithEvent", at = @At(value = "INVOKE", target = SET_DATA), require = 1, allow = 1)
    private static void betterContentFixes$reset(SkillDataManager data, SkillDataKey<Object> key, Object value) {
        syncCounter(data, key, value);
    }

    @Unique private static final String SET_DATA =
            "Lyesman/epicfight/skill/SkillDataManager;setData(Lyesman/epicfight/skill/SkillDataKey;Ljava/lang/Object;)V";

    @Unique private static void syncCounter(SkillDataManager data, SkillDataKey<Object> key, Object value) {
        if (!value.equals(data.getDataValue(key))) data.setDataSync(key, value);
        else data.setData(key, value);
    }

    @Redirect(method = "executeOnServer", at = @At(value = "INVOKE",
            target = "Lyesman/epicfight/world/capabilities/item/CapabilityItem;getAutoAttackMotion(Lyesman/epicfight/world/capabilities/entitypatch/player/PlayerPatch;)Ljava/util/List;"),
            require = 1)
    private List<AnimationAccessor<? extends AttackAnimation>> betterContentFixes$selectedCombo(
            CapabilityItem capability, PlayerPatch<?> patch) {
        return StyleCombat.combo(capability, patch);
    }

    @Redirect(method = "setComboCounterWithEvent", at = @At(value = "INVOKE",
            target = "Lyesman/epicfight/world/capabilities/item/CapabilityItem;handleComboCounter(Lyesman/epicfight/world/entity/eventlistener/ComboCounterHandleEvent$Causal;Lyesman/epicfight/world/capabilities/entitypatch/player/PlayerPatch;Lyesman/epicfight/api/animation/AnimationManager$AnimationAccessor;I)I"),
            require = 1, allow = 1)
    private static int betterContentFixes$selectedCounterValidation(CapabilityItem capability,
            Causal cause, PlayerPatch<?> patch,
            AnimationAccessor<? extends MainFrameAnimation> animation, int next) {
        return StyleCombat.counter(capability, cause, patch, animation, next);
    }

    @Redirect(method = "setComboCounterWithEvent", at = @At(value = "INVOKE",
            target = "Lyesman/epicfight/world/capabilities/item/CapabilityItem;getAutoAttackMotion(Lyesman/epicfight/world/capabilities/entitypatch/player/PlayerPatch;)Ljava/util/List;"),
            require = 1)
    private static List<AnimationAccessor<? extends AttackAnimation>> betterContentFixes$selectedCounterCombo(
            CapabilityItem capability, PlayerPatch<?> patch) {
        return StyleCombat.combo(capability, patch);
    }
}
