package com.elfmcys.yesstevemodel.client.compat.slashblade;

import com.elfmcys.yesstevemodel.client.entity.LivingAnimatable;
import com.elfmcys.yesstevemodel.geckolib3.core.builder.ILoopType;
import com.elfmcys.yesstevemodel.geckolib3.core.event.predicate.AnimationEvent;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.geckolib3.core.enums.PlayState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

// SlashBlade compat not available for 1.12.2 - stubbed out
public class SlashBladeCompat {

    public static void init() {
    }

    public static boolean isLoaded() {
        return false;
    }

    public static boolean isSlashBladeItem(ItemStack itemStack) {
        return false;
    }

    public static String getComboAnimName(AnimationEvent<?> event) {
        return StringPool.EMPTY;
    }

    @Nullable
    public static PlayState handleSlashBladeAnim(EntityLivingBase livingEntity, AnimationEvent<?> event, String str, ILoopType loopType) {
        return null;
    }
}
