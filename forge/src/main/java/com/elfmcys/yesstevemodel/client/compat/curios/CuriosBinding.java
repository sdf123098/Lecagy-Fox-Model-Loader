package com.elfmcys.yesstevemodel.client.compat.curios;

import com.elfmcys.yesstevemodel.geckolib3.core.molang.binding.ContextBinding;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

// Curios API not available for 1.12.2 - stubbed out
public final class CuriosBinding {

    private CuriosBinding() {
    }

    public static void init() {
        // Curios not available in 1.12.2
    }

    public static ItemStack findFirstMatching(Object handler, Predicate<ItemStack> predicate) {
        return ItemStack.EMPTY;
    }

    @Nullable
    public static String getCuriosVar(IContext<?> context, String slotName) {
        return null;
    }
}
