package com.elfmcys.yesstevemodel.client.animation.molang.functions.ctrl;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.funciton.entity.LivingEntityFunction;
import com.elfmcys.yesstevemodel.molang.runtime.ExecutionContext;

import net.minecraft.util.ResourceLocation;

import net.minecraft.entity.Entity;

import net.minecraft.entity.EntityLivingBase;
import org.apache.commons.lang3.StringUtils;

public class Ride extends LivingEntityFunction {

    private static final String PREFIX_ITEM_ID = "$";

    private static final String PREFIX_ITEM_TAG = "#";

    private static final String VEHICLE_KEY = "vehicle";

    private static final String PASSENGER_KEY = "passenger";

    private static final int MODE_VEHICLE = 0;

    private static final int MODE_PASSENGER = 1;

    public static Ride create() {
        return new Ride();
    }

    @Override
    public Object eval(ExecutionContext<IContext<EntityLivingBase>> context, ArgumentCollection arguments) {
        Entity firstPassenger;
        String type = arguments.getAsString(context, 0);
        String id = arguments.getAsString(context, 1);
        EntityLivingBase entity = context.entity().entity();
        if (StringUtils.isBlank(id)) {
            return 0;
        }
        if (VEHICLE_KEY.equals(type)) {
            firstPassenger = entity.getRidingEntity();
        } else if (PASSENGER_KEY.equals(type)) {
            if (entity.getPassengers().isEmpty()) {
                return 0;
            }
            firstPassenger = entity.getPassengers().get(0);
        } else {
            return 0;
        }
        if (firstPassenger == null || firstPassenger.isDead) {
            return 0;
        }
        String strSubstring = id.substring(1);
        if (id.startsWith(PREFIX_ITEM_ID)) {
            String entityName = net.minecraft.entity.EntityList.getEntityString(firstPassenger);
            if (entityName == null) {
                return 0;
            }
            return strSubstring.equals(entityName) ? 1 : 0;
        }
        // 1.12.2 没有 TagKey 系统
        if (id.startsWith(PREFIX_ITEM_TAG)) {
            return 0;
        }
        return 0;
    }

    @Override
    public boolean validateArgumentSize(int size) {
        return size == 2 || size == 3;
    }
}
