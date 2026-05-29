package com.elfmcys.yesstevemodel.client.animation.molang.functions.ysm;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.variable.IValueEvaluator;
import com.elfmcys.yesstevemodel.util.CameraUtil;
import net.minecraft.entity.player.EntityPlayer;

public class FirstPersonModHide implements IValueEvaluator<Boolean, IContext<EntityPlayer>> {
    @Override
    public Boolean eval(IContext<EntityPlayer> ctx) {
        // TODO: Compat removed - no 1.12.2 version (FirstPersonCompat)
//        if (!ctx.animationEvent().isFirstPerson() && FirstPersonCompat.isLoaded() && CameraUtil.getCameraType(ctx) == CameraType.FIRST_PERSON.ordinal()) {
//            return FirstPersonCompat.shouldHideHead();
//        }
        return false;
    }
}