package com.elfmcys.yesstevemodel.client.animation;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.entity.CustomPlayerEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.AnimatableEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.builder.ILoopType;
import com.elfmcys.yesstevemodel.geckolib3.core.event.predicate.AnimationEvent;

import net.minecraft.entity.player.EntityPlayer;

import java.util.function.BiPredicate;

public class AnimationRegister {
    private static final float MIN_SPEED = 0.05f;

    public static void registerAnimationState() {
        register("death", ILoopType.EDefaultLoopTypes.PLAY_ONCE, Priority.HIGHEST, (player, event) -> player.getHealth() <= 0);
        // riptide does not exist in 1.12.2
        register("sleep", Priority.HIGHEST, (player, event) -> player.isPlayerSleeping());
        register("swim", Priority.HIGHEST, (player, event) -> false); // no swimming state in 1.12.2
        register("climb", Priority.HIGHEST, (player, event) -> player.isOnLadder() && Math.abs(event.getLimbSwingAmount()) > MIN_SPEED);
        register("climbing", Priority.HIGHEST, (player, event) -> player.isOnLadder());
        register("ladder_up", Priority.HIGHEST, (player, event) -> player.isOnLadder() && getVerticalSpeed(player) > 0.0f);
        register("ladder_stillness", Priority.HIGHEST, (player, event) -> player.isOnLadder() && getVerticalSpeed(player) == 0.0f);
        register("ladder_down", Priority.HIGHEST, (player, event) -> player.isOnLadder() && getVerticalSpeed(player) < 0.0f);
        register("fly", Priority.HIGH, (player, event) -> {
            AnimatableEntity<EntityPlayer> animatable = event.getAnimatable();
            if (animatable instanceof PlayerCapability) {
                PlayerCapability cap = (PlayerCapability) animatable;
                if (!cap.isLocalPlayerModel()) {
                    return cap.getPositionTracker().isFlying();
                }
            }
            return player.capabilities.isFlying;
        });
        register("elytra_fly", Priority.HIGH, (player, event) -> false); // no elytra flying in 1.12.2
        register("swim_stand", Priority.NORMAL, (player, event) -> player.isInWater() && !player.onGround);
        register("attacked", ILoopType.EDefaultLoopTypes.PLAY_ONCE, 2, (player, event) -> player.hurtTime > 0);
        register("jump", Priority.NORMAL, (player, event) -> !player.onGround && !player.isInWater());
        register("sneak", Priority.NORMAL, (player, event) -> player.onGround && player.isSneaking() && Math.abs(event.getLimbSwingAmount()) > MIN_SPEED);
        register("sneaking", Priority.NORMAL, (player, event) -> player.onGround && player.isSneaking());
        register("run", Priority.LOW, (player, event) -> player.onGround && player.isSprinting());
        register("walk", Priority.LOW, (player, event) -> player.onGround && event.getLimbSwingAmount() > MIN_SPEED);
        register("idle", Priority.LOWEST, (player, event) -> true);
    }

    private static void register(String animationName, ILoopType loopType, int priority, BiPredicate<EntityPlayer, AnimationEvent<CustomPlayerEntity>> predicate) {
        AnimationManager.register(new AnimationState<>(animationName, loopType, priority, predicate));
    }

    private static void register(String animationName, int priority, BiPredicate<EntityPlayer, AnimationEvent<CustomPlayerEntity>> predicate) {
        register(animationName, ILoopType.EDefaultLoopTypes.LOOP, priority, predicate);
    }

    private static float getVerticalSpeed(EntityPlayer player) {
        return (float) player.motionY;
    }
}
