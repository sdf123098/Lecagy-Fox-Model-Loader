package com.elfmcys.yesstevemodel.geckolib3.core.molang.builtin.query;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.funciton.ContextFunction;
import com.elfmcys.yesstevemodel.molang.runtime.ExecutionContext;
import net.minecraft.client.Minecraft;

// TODO: Camera class doesn't exist in 1.12.2 - needs rewrite
public class RotationToCamera extends ContextFunction<Object> {
    @Override
    public Object eval(ExecutionContext<IContext<Object>> context, ArgumentCollection arguments) {
        // Stub - Camera API not available in 1.12.2
        return null;
    }

    @Override
    public boolean validateArgumentSize(int size) {
        return size >= 1;
    }
}
