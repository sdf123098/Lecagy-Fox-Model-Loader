package com.elfmcys.yesstevemodel.util;

import com.elfmcys.yesstevemodel.client.renderer.ModelPreviewRenderer;
import com.elfmcys.yesstevemodel.geckolib3.core.AnimatableEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.context.IContext;
import com.elfmcys.yesstevemodel.client.entity.IPreviewAnimatable;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

public final class CameraUtil {
    // 1.12.2: 0 = first person, 1 = third person back, 2 = third person front
    public static int getCameraType(IContext<? extends Entity> IContext) {
        if (IContext.entity() == Minecraft.getMinecraft().player && ModelPreviewRenderer.isFirstPerson()) {
            return Minecraft.getMinecraft().gameSettings.thirdPersonView;
        }
        return 2; // THIRD_PERSON_FRONT
    }

    public static boolean isFirstPerson(AnimatableEntity<? extends Entity> animatableEntity) {
        return animatableEntity.getEntity() == Minecraft.getMinecraft().player
                && ModelPreviewRenderer.isFirstPerson() && Minecraft.getMinecraft().gameSettings.thirdPersonView == 0;
    }

    public static boolean isThirdPerson(IContext<? extends Entity> IContext) {
        return isThirdPersonModel(IContext.geoInstance());
    }

    public static boolean isThirdPersonModel(AnimatableEntity<?> model) {
        return (model instanceof IPreviewAnimatable) || ModelPreviewRenderer.isPreview();
    }
}
