package com.elfmcys.yesstevemodel.geckolib3.geo;

import com.elfmcys.yesstevemodel.client.renderer.CustomEntityTranslucentRenderType;
import com.elfmcys.yesstevemodel.geckolib3.core.AnimatableEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.util.Color;
import com.elfmcys.yesstevemodel.geckolib3.geo.animated.AnimatedGeoModel;
import com.elfmcys.yesstevemodel.geckolib3.util.EModelRenderCycle;
import com.elfmcys.yesstevemodel.geckolib3.util.IRenderCycle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

public interface IGeoRenderer<T extends AnimatableEntity<?>> {

    /**
     * Called to render the model with bone transformations.
     * Sets up GL state and submits vertices via Tessellator/BufferBuilder.
     */
    default void renderWithBone(AnimatedGeoModel model, T animatable, float partialTick, int packedLight, int packedOverlayIn, float red, float green, float blue, float alpha) {
        renderEarly(animatable, partialTick, packedLight, packedOverlayIn, red, green, blue, alpha);
        renderLate(animatable, partialTick, packedLight, packedOverlayIn, red, green, blue, alpha);
    }

    /**
     * Renders the model with the specified texture. Sets up GL state, binds texture,
     * creates a BufferBuilder, submits vertices, and draws.
     */
    default void renderWithBoneAndRenderType(AnimatedGeoModel model, T animatable, float partialTick, ResourceLocation texture, int textureIndex, int packedLight, int packedOverlayIn, float red, float green, float blue, float alpha) {
        boolean translucent = model.getGeoModel().isTranslucentTexture(textureIndex);
        if (translucent) {
            CustomEntityTranslucentRenderType.setup(texture);
        } else {
            Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        }

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.OLDMODEL_POSITION_TEX_NORMAL);

        animatable.resetAnimationState();
        NativeModelRenderer.renderMesh(buffer, model.getGeoModel(), model.getMatrixData(), model.getAbsPivotData(), textureIndex, 0, packedLight, packedOverlayIn, red, green, blue, alpha, texture);

        tessellator.draw();

        if (translucent) {
            CustomEntityTranslucentRenderType.cleanup();
        }

        setCurrentModelRenderCycle(EModelRenderCycle.REPEATED);
    }

    /**
     * Called before the main render. Applies scale transformations.
     */
    default void renderEarly(T animatable, float partialTick,
                             int packedLight, int packedOverlayIn,
                             float red, float green, float blue, float alpha) {
        if (getCurrentModelRenderCycle() == EModelRenderCycle.INITIAL) {
            float width = animatable.getHeightScale();
            float height = animatable.getWidthScale();
            GlStateManager.scale(width, height, width);
        }
    }

    /**
     * Called after renderEarly. Default is no-op.
     */
    default void renderLate(T animatable, float partialTick,
                            int packedLight, int packedOverlayIn,
                            float red, float green, float blue, float alpha) {
    }

    /**
     * Sets up GL render state for the given texture.
     * Returns true if rendering should proceed, false to skip.
     */
    default boolean setupRenderState(ResourceLocation texture, boolean visible, boolean glowing, boolean translucent) {
        if (visible) {
            if (translucent) {
                CustomEntityTranslucentRenderType.setup(texture);
            } else {
                Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
            }
            return true;
        }
        return false;
    }

    /**
     * Cleans up GL render state after rendering.
     */
    default void cleanupRenderState(boolean translucent) {
        if (translucent) {
            CustomEntityTranslucentRenderType.cleanup();
        }
    }

    /**
     * Returns the render color for the animatable entity.
     */
    default Color getRenderColor(T animatable, float partialTick, int packedLight) {
        return Color.WHITE;
    }

    @NotNull
    default IRenderCycle getCurrentModelRenderCycle() {
        return EModelRenderCycle.INITIAL;
    }

    default void setCurrentModelRenderCycle(IRenderCycle cycle) {
    }
}
