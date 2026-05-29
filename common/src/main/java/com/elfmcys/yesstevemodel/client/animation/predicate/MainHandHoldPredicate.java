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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import org.apache.commons.lang3.StringUtils;

public class MainHandHoldPredicate implements IAnimationPredicate<LivingAnimatable<?>> {
    @Override
    public PlayState predicate(AnimationEvent<LivingAnimatable<?>> event, ExpressionEvaluator<?> evaluator) {
        EntityLivingBase entity = event.getAnimatable().getEntity();
        if (entity == null || (event.getAnimatable() instanceof IPreviewAnimatable)) {
            return PlayState.STOP;
        }
        if (!checkSwingAndUse(entity, EnumHand.MAIN_HAND)) {
            return PlayState.PAUSE;
        }
        int i = event.getAnimatable().getModelAssembly().getModelData().getFormatVersion();
        ItemStack mainHandItem = entity.getHeldItem(EnumHand.MAIN_HAND);
        // TODO: Compat removed - no 1.12.2 version (TacCompat, SWarfareCompat)
//        PlayState playState = TacCompat.handleGunHoldAnimState(mainHandItem, event);
//        if (playState != null) {
//            return playState;
//        }
//        PlayState gunPlayState = SWarfareCompat.handleGunHoldAnim(mainHandItem, event);
//        if (gunPlayState != null) {
//            return gunPlayState;
//        }
        // 1.12.2 没有弩 (Crossbow)，跳过此检查
        boolean isFishing = (entity instanceof EntityPlayer) && ((EntityPlayer) entity).fishEntity != null;
        // TODO: Compat removed - no 1.12.2 version (TouhouLittleMaidCompat)
//        boolean flag = TouhouLittleMaidCompat.isMaidSitting(entity);
        if (isFishing) {
            return IAnimationPredicate.playAnimationWithValid(event, "hold_mainhand:fishing", ILoopType.EDefaultLoopTypes.LOOP, i);
        }
        LivingEntityFrameState<?> c0675x43c72e02Mo1215x3cfc56ba = ((LivingAnimatable) event.getAnimatable()).getPositionTracker();
        if (!isSameItem(mainHandItem, c0675x43c72e02Mo1215x3cfc56ba, EnumHand.MAIN_HAND)) {
            c0675x43c72e02Mo1215x3cfc56ba.setHandItemsForAnimation(mainHandItem, EnumHand.MAIN_HAND);
            event.getController().stopTransition();
        }
        ConditionHold conditionHold = event.getAnimatable().getModelConfig().getHoldMainhand();
        if (conditionHold != null) {
            String str = conditionHold.doTest(entity, EnumHand.MAIN_HAND);
            if (StringUtils.isNoneBlank(str)) {
                return IAnimationPredicate.playAnimationWithValid(event, str, ILoopType.EDefaultLoopTypes.LOOP, i);
            }
        }
        return PlayState.STOP;
    }

    private boolean isSameItem(ItemStack itemStack, LivingEntityFrameState<?> frameState, EnumHand hand) {
        ItemStack preItem = frameState.getHandItemsForAnimation(hand);
        if (preItem.isItemDamaged()) {
            return ItemStack.areItemsEqual(itemStack, preItem);
        }
        return ItemStack.areItemStacksEqual(itemStack, preItem);
    }

    private boolean checkSwingAndUse(EntityLivingBase entity, EnumHand hand) {
        if (entity.isSwingInProgress && entity.swingingHand == hand) {
            return false;
        }
        return !entity.isHandActive() || entity.getActiveHand() != hand;
    }
}