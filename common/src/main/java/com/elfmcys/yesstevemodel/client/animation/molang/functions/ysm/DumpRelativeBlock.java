package com.elfmcys.yesstevemodel.client.animation.molang.functions.ysm;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.funciton.entity.EntityFunction;
import com.elfmcys.yesstevemodel.geckolib3.util.MolangUtils;
import com.elfmcys.yesstevemodel.molang.runtime.ExecutionContext;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.block.state.IBlockState;

public class DumpRelativeBlock extends EntityFunction {
    @Override
    public Object eval(ExecutionContext<IContext<Entity>> context, ArgumentCollection arguments) {
        IBlockState blockState;
        ResourceLocation key;
        if (!context.entity().isDebugMode() || (blockState = MolangUtils.getRelativeBlockState(context, arguments)) == null || (key = net.minecraft.block.Block.REGISTRY.getNameForObject(blockState.getBlock())) == null) {
            return null;
        }
        context.entity().logWarningComponent(new TextComponentString("Display " + blockState.getBlock().getLocalizedName()));
        context.entity().logWarningComponent(new TextComponentString("Name " + key.toString()));
        // 1.12.2 没有 Tag 系统
        return null;
    }

    @Override
    public boolean validateArgumentSize(int size) {
        return size == 3;
    }
}
