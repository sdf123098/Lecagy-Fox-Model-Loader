package com.elfmcys.yesstevemodel.geckolib3.core.molang.builtin.query;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.util.MolangUtils;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.funciton.entity.LivingEntityFunction;
import com.elfmcys.yesstevemodel.molang.runtime.ExecutionContext;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class RemainingDurability extends LivingEntityFunction {
    @Override
    public Object eval(ExecutionContext<IContext<EntityLivingBase>> context, ArgumentCollection arguments) {
        ItemStack stack = context.entity().entity().getItemStackFromSlot(MolangUtils.parseSlotType(context, arguments, 0));
        return stack.getMaxDamage() - stack.getItemDamage();
    }

    @Override
    public boolean validateArgumentSize(int size) {
        return size == 1;
    }
}