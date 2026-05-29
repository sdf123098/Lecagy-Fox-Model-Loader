package com.elfmcys.yesstevemodel.geckolib3.geo;

import com.elfmcys.yesstevemodel.geckolib3.core.AnimatableEntity;

public abstract class GeoLayerRenderer<T extends AnimatableEntity<?>> {
    /**
     * Renders this layer. Uses GlStateManager for matrix operations
     * and direct GL calls for rendering.
     */
    public abstract void render(int packedLightIn, T entityLivingBaseIn, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch);
}
