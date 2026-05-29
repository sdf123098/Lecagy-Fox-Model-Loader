package com.elfmcys.yesstevemodel.client.animation.molang.functions.ysm;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.funciton.ContextFunction;
import com.elfmcys.yesstevemodel.molang.runtime.ExecutionContext;

import net.minecraft.util.ResourceLocation;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityTippedArrow;

public class EffectLevel extends ContextFunction<Entity> {
    @Override
    public boolean validateArgumentSize(int size) {
        return size >= 1;
    }

    @Override
    public Object eval(ExecutionContext<IContext<Entity>> context, ArgumentCollection arguments) {
        int effects = 0;

        for (int i = 0; i < arguments.size(); i++) {
            ResourceLocation effectId = arguments.getResourceLocation(context, i);
            if (effectId != null) {
                Potion mobEffect = Potion.REGISTRY.getObject(effectId);
                if (mobEffect != null) {
                    if (context.entity().geoInstance() instanceof PlayerCapability
                            && !((PlayerCapability) context.entity().geoInstance()).isLocalPlayerModel()) {
                        PlayerCapability cap = (PlayerCapability) context.entity().geoInstance();
                        effects += cap.getPositionTracker().getEffectAmplifier(mobEffect);
                    } else if (((IContext<?>)context.entity()).entity() instanceof EntityLivingBase) {
                        PotionEffect mobEffectInstance = ((EntityLivingBase)((IContext<?>)context.entity()).entity())
                                .getActivePotionEffect(mobEffect);
                        if (mobEffectInstance != null) {
                            effects += mobEffectInstance.getAmplifier() + 1;
                        }
                    } else {
                        if (!(((IContext<?>)context.entity()).entity() instanceof EntityTippedArrow)) {
                            return null;
                        }

                        // 1.12.2 EntityTippedArrow 没有直接获取药水效果的方法
                        // 需要通过其他方式获取，暂时返回 0
                        // TODO: 1.12.2 箭矢药水效果检测需要重写
                    }
                }
            }
        }

        return effects;
    }
}
