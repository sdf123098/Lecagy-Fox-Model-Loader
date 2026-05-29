package com.elfmcys.yesstevemodel.client.animation;

import com.elfmcys.yesstevemodel.client.entity.CustomPlayerEntity;
// TODO: SlashBlade compat not ready for 1.12.2
// import rip.ysm.compat.slashblade.SlashBladeCompat;
import com.elfmcys.yesstevemodel.client.entity.IPreviewAnimatable;
import com.elfmcys.yesstevemodel.geckolib3.core.builder.ILoopType;
import com.elfmcys.yesstevemodel.geckolib3.core.event.predicate.AnimationEvent;
import com.elfmcys.yesstevemodel.geckolib3.core.enums.PlayState;
import com.elfmcys.yesstevemodel.molang.runtime.ExpressionEvaluator;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Objects;

public class AnimationManager implements IAnimationPredicate<CustomPlayerEntity> {

    private static final ReferenceArrayList<AnimationState<EntityPlayer, CustomPlayerEntity>>[] data = new ReferenceArrayList[Priority.LOWEST + 1];

    static {
        for (int i = 0; i < data.length; i++) {
            data[i] = new ReferenceArrayList<>(6);
        }
    }

    public static void register(AnimationState<EntityPlayer, CustomPlayerEntity> state) {
        data[state.getPriority()].add(state);
    }

    @Override
    public PlayState predicate(AnimationEvent<CustomPlayerEntity> event, ExpressionEvaluator<?> evaluator) {
        EntityPlayer player = event.getAnimatable().getEntity();
        if (player == null) {
            return PlayState.STOP;
        }
        if (event.getAnimatable() instanceof IPreviewAnimatable) {
            return PlayState.STOP;
        }
        // TODO: Compat removed - no 1.12.2 version (ParcoolCompat)
//        if (ParcoolCompat.isPlayerParcooling(player)) {
//            return PlayState.STOP;
//        }
        Entity vehicle = player.getRidingEntity();
        if (vehicle != null && !vehicle.isDead) {
            return PlayState.STOP;
        }
        // TODO: Compat removed - no 1.12.2 version (CreateCompat)
//        if (CreateCompat.isPlayerOnCreateContraption(player)) {
//            return IAnimationPredicate.predicate(event, "parcool:ride_zipline");
//        }
        for (int i = Priority.HIGHEST; i <= Priority.LOWEST; i++) {
            for (AnimationState<EntityPlayer, CustomPlayerEntity> animationState : data[i]) {
                if (animationState.getPredicate().test(player, event)) {
                    String name = animationState.getAnimationName();
                    ILoopType loopType = animationState.getLoopType();
                    // TODO: SlashBladeCompat removed — no 1.12.2 version
                    // TODO: Compat removed - no 1.12.2 version (TacCompat, SWarfareCompat)
//                    PlayState taczPlayState = TacCompat.handleTaczAnimState(player, event, name, loopType);
//                    if (taczPlayState == null) {
//                        taczPlayState = SWarfareCompat.handleTaczAnim(player, event, name, loopType);
//                    }
//                    return Objects.requireNonNullElseGet(taczPlayState, () -> IAnimationPredicate.playAnimationWithLoop(event, name, loopType));
                    return IAnimationPredicate.playAnimationWithLoop(event, name, loopType);
                }
            }
        }
        return PlayState.STOP;
    }
}