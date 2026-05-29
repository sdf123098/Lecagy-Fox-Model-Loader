package com.elfmcys.yesstevemodel.client.animation.predicate;

import com.elfmcys.yesstevemodel.client.animation.IAnimationPredicate;
import com.elfmcys.yesstevemodel.client.animation.condition.ConditionManager;
// TODO: SlashBlade compat not ready for 1.12.2
// import rip.ysm.compat.slashblade.SlashBladeCompat;
import com.elfmcys.yesstevemodel.client.entity.LivingAnimatable;
import com.elfmcys.yesstevemodel.geckolib3.core.builder.ILoopType;
import com.elfmcys.yesstevemodel.geckolib3.core.event.predicate.AnimationEvent;
import com.elfmcys.yesstevemodel.geckolib3.core.enums.PlayState;
import com.elfmcys.yesstevemodel.client.entity.IPreviewAnimatable;
import com.elfmcys.yesstevemodel.molang.runtime.ExpressionEvaluator;
import com.elfmcys.yesstevemodel.client.animation.condition.ConditionSwing;
import net.minecraft.util.EnumHand;
import net.minecraft.entity.EntityLivingBase;
import org.apache.commons.lang3.StringUtils;

public class ItemHoldAnimationPredicate implements IAnimationPredicate<LivingAnimatable<?>> {
    @Override
    public PlayState predicate(AnimationEvent<LivingAnimatable<?>> event, ExpressionEvaluator<?> evaluator) {
        EntityLivingBase livingEntity = event.getAnimatable().getEntity();
        if (livingEntity == null || (event.getAnimatable() instanceof IPreviewAnimatable)) {
            return PlayState.STOP;
        }
        // TODO: Compat removed - no 1.12.2 version (SpellbooksCompat)
//        PlayState playState = SpellbooksCompat.resolvePlayState(event, livingEntity);
//        if (playState != null) {
//            return playState;
//        }
        int i = event.getAnimatable().getModelAssembly().getModelData().getFormatVersion();
        // TODO: SlashBlade compat not ready for 1.12.2
        // if (!livingEntity.isSleeping() && SlashBladeCompat.isSlashBladeItem(livingEntity.getItemInHand(EnumHand.MAIN_HAND))) {
        //     if (event.getController().isPlaying()) {
        //         event.getController().stopTransition();
        //     }
        //     String str = SlashBladeCompat.getComboAnimName(event);
        //     if (StringUtils.isNoneBlank(str)) {
        //         if (event.getAnimatable().getAnimation(str) != null) {
        //             return IAnimationPredicate.playAnimationWithValid(event, str, ILoopType.EDefaultLoopTypes.PLAY_ONCE, i);
        //         }
        //         return PlayState.CONTINUE;
        //     }
        // }
        if (livingEntity.isSwingInProgress && !livingEntity.isPlayerSleeping()) {
            if (livingEntity.swingProgressInt == 0 && ((LivingAnimatable) event.getAnimatable()).getPositionTracker().markProcessed(1)) {
                event.getController().stopTransition();
            }
            ConditionManager conditionManager = event.getAnimatable().getModelConfig();
            // 1.12.2 没有 swingingArm 字段，默认使用主手
            ConditionSwing conditionSwing = conditionManager.getSwingMainhand();
            if (conditionSwing != null) {
                String str2 = conditionSwing.doTest(livingEntity, livingEntity.swingingHand);
                if (StringUtils.isNoneBlank(str2)) {
                    return IAnimationPredicate.playAnimationWithValid(event, str2, ILoopType.EDefaultLoopTypes.PLAY_ONCE, i);
                }
            }
            return IAnimationPredicate.playAnimationWithValid(event, "swing_hand", ILoopType.EDefaultLoopTypes.PLAY_ONCE, i);
        }
        return PlayState.CONTINUE;
    }
}
