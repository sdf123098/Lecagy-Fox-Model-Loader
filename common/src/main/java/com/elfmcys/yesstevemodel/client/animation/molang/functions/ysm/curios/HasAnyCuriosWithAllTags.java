package com.elfmcys.yesstevemodel.client.animation.molang.functions.ysm.curios;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.funciton.entity.LivingEntityFunction;
import com.elfmcys.yesstevemodel.molang.runtime.ExecutionContext;

import net.minecraft.entity.EntityLivingBase;

// 1.12.2 没有 Curios 模组和 TagKey 系统
public class HasAnyCuriosWithAllTags extends LivingEntityFunction {
    @Override
    public Object eval(ExecutionContext<IContext<EntityLivingBase>> context, ArgumentCollection arguments) {
        // 1.12.2 没有 Curios 模组
        return false;
    }

    @Override
    public boolean validateArgumentSize(int size) {
        return size > 1;
    }
}
