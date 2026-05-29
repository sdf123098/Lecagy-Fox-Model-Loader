package com.elfmcys.yesstevemodel.client.animation.molang;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.animation.Priority;
import com.elfmcys.yesstevemodel.geckolib3.core.controller.controllers.PlayerAnimationController;
import com.elfmcys.yesstevemodel.client.animation.molang.functions.ctrl.*;
import com.elfmcys.yesstevemodel.client.entity.CustomPlayerEntity;
import com.elfmcys.yesstevemodel.client.animation.molang.functions.ctrl.HandRenderFunction;
// TODO: SlashBlade compat not ready for 1.12.2
// import rip.ysm.compat.slashblade.SlashBladeCompat;
import com.elfmcys.yesstevemodel.geckolib3.core.AnimatableEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.enums.AnimationState;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.binding.ContextBinding;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.client.entity.IPreviewAnimatable;
import com.elfmcys.yesstevemodel.geckolib3.core.EntityFrameStateTracker;
import com.elfmcys.yesstevemodel.util.data.LazySupplier;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import net.minecraft.entity.player.EntityPlayer;

import java.util.Objects;
import java.util.function.Predicate;

public class CtrlBinding extends ContextBinding {

    public static final LazySupplier<CtrlBinding> INSTANCE = new LazySupplier<>(CtrlBinding::new);

    private static ReferenceArrayList<AnimationStatePredicate>[] data;

    private CtrlBinding() {
        registerLivingEntityState("death", Priority.HIGHEST, entity -> entity.getHealth() <= 0);
        // 1.12.2 没有 isAutoSpinAttack
        registerLivingEntityState("sleep", Priority.HIGHEST, entity -> entity instanceof EntityPlayer && ((EntityPlayer) entity).isPlayerSleeping());
        registerLivingEntityState("swim", Priority.HIGHEST, entity -> false); // 1.12.2 没有游泳状态
        registerLivingEntityState("climb", Priority.HIGHEST, entity -> entity.isOnLadder() && isWalking(entity));
        registerLivingEntityState("climbing", Priority.HIGHEST, entity -> entity.isOnLadder());
        registerLivingEntityState("ladder_up", Priority.HIGHEST, entity -> entity.isOnLadder() && getVerticalVelocity(entity) > 0.0f);
        registerLivingEntityState("ladder_stillness", Priority.HIGHEST, entity -> entity.isOnLadder() && getVerticalVelocity(entity) == 0.0f);
        registerLivingEntityState("ladder_down", Priority.HIGHEST, entity -> entity.isOnLadder() && getVerticalVelocity(entity) < 0.0f);
        registerState("fly", Priority.HIGH, CtrlBinding::isFlying);
        registerLivingEntityState("elytra_fly", Priority.HIGH, entity -> false); // 1.12.2 没有鞘翅飞行
        registerLivingEntityState("swim_stand", Priority.NORMAL, entity -> entity.isInWater() && !entity.onGround);
        registerLivingEntityState("attacked", Priority.NORMAL, entity -> entity.hurtTime > 0);
        registerLivingEntityState("jump", Priority.NORMAL, entity -> !entity.onGround && !entity.isInWater());
        registerLivingEntityState("sneak", Priority.NORMAL, entity -> entity.onGround && entity.isSneaking() && isWalking(entity));
        registerLivingEntityState("sneaking", Priority.NORMAL, entity -> entity.onGround && entity.isSneaking());
        registerLivingEntityState("run", Priority.LOWEST, entity -> entity.onGround && entity.isSprinting());
        registerLivingEntityState("walk", Priority.LOWEST, entity -> entity.onGround && isWalking(entity));
        registerLivingEntityState("idle", Priority.LOWEST, entity -> true);

        var("playing_extra_animation", CtrlBinding::isPlayingExtraAnimation);
        function("hold", HandRenderFunction.createAlways());
        function("swing", HandRenderFunction.createWhenSwinging());
        function("use", HandRenderFunction.createWhenUsing());
        function("armor", Armor.create());
        function("ride", Ride.create());
        // TODO: Compat removed - no 1.12.2 version (CarryOnCompat, TacCompat, SWEMCompat, ParcoolCompat, SBackpackCompat, CreateCompat, BetterCombatCompat, ImmersiveMelodiesCompat, SpellbooksCompat)
//        CarryOnCompat.registerBindings(this);
//        TacCompat.registerControllerFunctions(this);
//        SWEMCompat.registerControllerFunctions(this);
//        ParcoolCompat.registerBindings(this);
        // SlashBladeCompat.registerControllerFunctions(this); // 1.12.2 不可用
//        SBackpackCompat.registerControllerFunctions(this);
//        CreateCompat.registerCreateFunctions(this);
//        BetterCombatCompat.registerBindings(this);
//        ImmersiveMelodiesCompat.registerBindings(this);
//        SpellbooksCompat.registerBindings(this);
        constValue("state_continue", 2);
        constValue("state_stop", 3);
        constValue("state_pause", 4);
        constValue("state_bypass", 5);
        constValue("loop", 10);
        constValue("play_once", 11);
        constValue("hold_on_last_frame", 12);
        function("set_animation", new SetAnimation());
        function("set_beginning_transition_length", new SetTransitionSpeed());
        function("reset", new Reset());
        function("indicate_reload", new IndicateReload());
    }

    private static boolean isPlayingExtraAnimation(IContext<Object> context) {
        AnimatableEntity<?> animatableEntity = context.geoInstance();
        if (!(animatableEntity instanceof CustomPlayerEntity)) {
            return false;
        }
        CustomPlayerEntity customPlayerEntity = (CustomPlayerEntity) animatableEntity;
        return customPlayerEntity.isModelSwitching() && customPlayerEntity.getAnimationState(PlayerAnimationController.CAP_CONTROLLER_KEY) != AnimationState.IDLE;
    }

    @SuppressWarnings("unchecked")
    private void registerState(String name, int priority, Predicate<IContext<EntityLivingBase>> predicate) {
        if (data == null) {
            data = new ReferenceArrayList[Priority.LOWEST + 1];
            for (int i = 0; i < data.length; i++) {
                data[i] = new ReferenceArrayList<>(6);
            }
        }
        data[priority].add(new AnimationStatePredicate(name, predicate));
        var(name, ctx -> predicate.test((IContext<EntityLivingBase>) (IContext<?>) ctx));
    }

    private void registerLivingEntityState(String name, int priority, Predicate<EntityLivingBase> predicate) {
        registerState(name, priority, ctx -> predicate.test(ctx.entity()));
    }

    private static boolean isFlying(IContext<EntityLivingBase> context) {
        AnimatableEntity<?> animatableEntity = context.geoInstance();
        if (animatableEntity instanceof PlayerCapability) {
            PlayerCapability playerCapability = (PlayerCapability) animatableEntity;
            if (!playerCapability.isLocalPlayerModel()) {
                return playerCapability.getPositionTracker().isFlying();
            }
        }
        return context.entity() instanceof EntityPlayer && ((EntityPlayer) context.entity()).capabilities.isFlying;
    }

    private static boolean isWalking(Entity entity) {
        return entity.distanceWalkedModified != entity.prevDistanceWalkedModified;
    }

    private static float getVerticalVelocity(Entity entity) {
        return (float) entity.motionY;
    }

    public static ReferenceArrayList<AnimationStatePredicate>[] getData() {
        return data;
    }

    public static class AnimationStatePredicate {
        public final String name;
        public final Predicate<IContext<EntityLivingBase>> predicate;

        public AnimationStatePredicate(String name, Predicate<IContext<EntityLivingBase>> predicate) {
            this.name = name;
            this.predicate = predicate;
        }
    }
}
