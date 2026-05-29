package com.elfmcys.yesstevemodel.client.animation.predicate;

import com.elfmcys.yesstevemodel.client.animation.IAnimationPredicate;
import com.elfmcys.yesstevemodel.client.entity.CustomPlayerEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.event.predicate.AnimationEvent;
import com.elfmcys.yesstevemodel.geckolib3.core.enums.PlayState;
import com.elfmcys.yesstevemodel.client.entity.IPreviewAnimatable;
import com.elfmcys.yesstevemodel.molang.runtime.ExpressionEvaluator;

import net.minecraft.entity.player.EntityPlayer;

public class PlayerAnimationPredicate implements IAnimationPredicate<CustomPlayerEntity> {
    @Override
    public PlayState predicate(AnimationEvent<CustomPlayerEntity> event, ExpressionEvaluator<?> evaluator) {
        EntityPlayer player = event.getAnimatable().getEntity();
        if (player == null || (event.getAnimatable() instanceof IPreviewAnimatable)) {
            return PlayState.STOP;
        }
        // 1.12.2 没有 Pose 枚举和鞘翅飞行
        // if (player.getPose() == Pose.SWIMMING) {
        //     return PlayState.STOP;
        // }
        // if (player.getPose() == Pose.FALL_FLYING && player.isFallFlying()) {
        //     return PlayState.STOP;
        // }
        // TODO: Compat removed - no 1.12.2 version (CarryOnDataHelper)
//        switch (CarryOnDataHelper.getCarryType(player)) {
//            case ENTITY :{
//                return IAnimationPredicate.playLoopAnimation(event, "carryon:entity");
//            }
//            case BLOCK :{
//                return IAnimationPredicate.playLoopAnimation(event, "carryon:block");
//            }
//            case PLAYER: {
//                return IAnimationPredicate.playLoopAnimation(event, "carryon:player");
//            }
//
//        }
        return PlayState.STOP;
    }
}