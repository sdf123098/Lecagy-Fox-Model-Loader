package com.elfmcys.yesstevemodel.client.animation.molang.functions.ysm;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.funciton.entity.EntityFunction;
import com.elfmcys.yesstevemodel.geckolib3.util.MolangUtils;
import com.elfmcys.yesstevemodel.molang.runtime.ExecutionContext;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.block.state.IBlockState;

public class RelativeBlockNameAny extends EntityFunction {
    @Override
    public Object eval(ExecutionContext<IContext<Entity>> context, ArgumentCollection arguments) {
        ResourceLocation key;
        IBlockState blockState = MolangUtils.getRelativeBlockState(context, arguments);
        if (blockState == null || (key = net.minecraft.block.Block.REGISTRY.getNameForObject(blockState.getBlock())) == null) {
            return null;
        }
        for (int i = 3; i < arguments.size(); i++) {
            if (key.equals(arguments.getResourceLocation(context, i))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean validateArgumentSize(int size) {
        return size > 3;
    }
}
