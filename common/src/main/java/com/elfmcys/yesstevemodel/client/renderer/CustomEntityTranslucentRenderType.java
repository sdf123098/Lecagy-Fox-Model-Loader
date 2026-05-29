package com.elfmcys.yesstevemodel.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

/**
 * In 1.12.2 there is no RenderType class. This helper sets up GL state
 * for translucent entity rendering, equivalent to what entityTranslucent did.
 */
public class CustomEntityTranslucentRenderType {

    /**
     * Sets up GL state for translucent entity rendering: enables alpha blending,
     * enables texture, and binds the given texture.
     */
    public static void setup(ResourceLocation texture) {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableTexture2D();
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
    }

    /**
     * Cleans up GL state after translucent rendering: disables blending.
     */
    public static void cleanup() {
        GlStateManager.disableBlend();
    }
}
