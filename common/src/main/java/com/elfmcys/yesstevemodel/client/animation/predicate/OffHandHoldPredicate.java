package com.elfmcys.yesstevemodel.client.animation.predicate;

import com.elfmcys.yesstevemodel.client.animation.IAnimationPredicate;
import com.elfmcys.yesstevemodel.client.entity.LivingAnimatable;
import com.elfmcys.yesstevemodel.client.animation.condition.ConditionHold;
import com.elfmcys.yesstevemodel.geckolib3.core.builder.ILoopType;
import com.elfmcys.yesstevemodel.geckolib3.core.event.predicate.AnimationEvent;
import com.elfmcys.yesstevemodel.geckolib3.core.enums.PlayState;
import com.elfmcys.yesstevemodel.client.entity.IPreviewAnimatable;
import com.elfmcys.yesstevemodel.client.entity.LivingEntityFrameState;
import com.elfmcys.yesstevemodel.molang.runtime.ExpressionEvaluator;
import net.minecraft.util.EnumHand;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import org.apache.commons.lang3.StringUtils;

public class OffHandHoldPredicate implements IAnimationPredicate<LivingAnimatable<?>> {
    @Override
    public PlayState predicate(AnimationEvent<LivingAnimatable<?>> event, ExpressionEvaluator<?> evaluator) {
        EntityLivingBase entity = event.getAnimatable().getEntity();
        if (entity == null || (event.getAnimatable() instanceof IPreviewAnimatable)) {
            return PlayState.STOP;
        }
        if (!checkSwingAndUse(entity, EnumHand.OFF_HAND)) {
            return PlayState.PAUSE;
        }
        int i = event.getAnimatable().getModelAssembly().getModelData().getFormatVersion();
        ItemStack itemInHand = entity.getHeldItem(EnumHand.OFF_HAND);
        // 1.12.2 没有弩 (Crossbow)，跳过此检查
        LivingEntityFrameState<?> c0675x43c72e02Mo1215x3cfc56ba = ((LivingAnimatable) event.getAnimatable()).getPositionTracker();
        if (!isSameItem(itemInHand, c0675x43c72e02Mo1215x3cfc56ba, EnumHand.OFF_HAND)) {
            c0675x43c72e02Mo1215x3cfc56ba.setHandItemsForAnimation(itemInHand, EnumHand.OFF_HAND);
            event.getController().stopTransition();
        }
        ConditionHold conditionHold = event.getAnimatable().getModelConfig().getHoldOffhand();
        if (conditionHold != null) {
            String str = conditionHold.doTest(entity, EnumHand.OFF_HAND);
            if (StringUtils.isNoneBlank(str)) {
                return IAnimationPredicate.playAnimationWithValid(event, str, ILoopType.EDefaultLoopTypes.LOOP, i);
            }
        }
        return PlayState.STOP;
    }

    private boolean isSameItem(ItemStack stack, LivingEntityFrameState<?> frameState, EnumHand hand) {
        ItemStack preItem = frameState.getHandItemsForAnimation(hand);
        if (preItem.isItemDamaged()) {
            return ItemStack.areItemsEqual(stack, preItem);
        }
        return ItemStack.areItemStacksEqual(stack, preItem);
    }

    private boolean checkSwingAndUse(EntityLivingBase entity, EnumHand hand) {
        if (entity.isSwingInProgress && entity.swingingHand == hand) {
            return false;
        }
        return !entity.isHandActive() || entity.getActiveHand() != hand;
    }
}