package com.elfmcys.yesstevemodel.client.animation.molang.functions.ysm;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.variable.IValueEvaluator;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.EntityLivingBase;

// 1.12.2 没有 getLastClimbablePos()，需要其他方式检测梯子朝向
public class LadderFacing implements IValueEvaluator<Integer, IContext<EntityLivingBase>> {
    @Override
    public Integer eval(IContext<EntityLivingBase> ctx) {
        EntityLivingBase entity = ctx.entity();
        if (entity.isOnLadder()) {
            BlockPos pos = entity.getPosition();
            IBlockState state = entity.world.getBlockState(pos);
            if (state.getBlock() instanceof BlockLadder) {
                EnumFacing facing = state.getValue(BlockLadder.FACING);
                return facing.getHorizontalIndex();
            }
        }
        return 0;
    }
}
