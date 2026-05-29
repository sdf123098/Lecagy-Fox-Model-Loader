package com.elfmcys.yesstevemodel.client.compat.slashblade;

import com.elfmcys.yesstevemodel.geckolib3.core.builder.ILoopType;
import com.elfmcys.yesstevemodel.geckolib3.core.enums.PlayState;
import com.elfmcys.yesstevemodel.geckolib3.core.event.predicate.AnimationEvent;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

// SlashBlade state helper not available for 1.12.2 - stubbed out
public class SlashBladeStateHelper {

    public static boolean isSlashBlade(ItemStack itemStack) {
        return false;
    }

    public static String getSlashBladeAnimation(AnimationEvent<?> event) {
        return StringPool.EMPTY;
    }

    @Nullable
    public static PlayState handleSlashBladeAnim(AnimationEvent<?> event, String str, ILoopType loopType) {
        return null;
    }
}
