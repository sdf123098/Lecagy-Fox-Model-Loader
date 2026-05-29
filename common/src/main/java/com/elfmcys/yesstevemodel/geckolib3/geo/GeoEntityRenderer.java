package com.elfmcys.yesstevemodel.geckolib3.geo;

import com.elfmcys.yesstevemodel.geckolib3.core.AnimatableEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.event.predicate.AnimationEvent;
import com.elfmcys.yesstevemodel.geckolib3.core.util.Color;
import com.elfmcys.yesstevemodel.geckolib3.geo.animated.AnimatedGeoModel;
import com.elfmcys.yesstevemodel.geckolib3.util.EModelRenderCycle;
import com.elfmcys.yesstevemodel.geckolib3.util.IRenderCycle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import com.elfmcys.yesstevemodel.util.math.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

public abstract class GeoEntityRenderer<TEntity extends Entity, T extends AnimatableEntity<TEntity>> extends Render<TEntity> implements IGeoRenderer<T> {

    public Matrix4f worldMatrix;
    public Matrix4f modelMatrix;

    private IRenderCycle renderState;

    private static final ThreadLocal<FloatBuffer> TEMP_MATRIX_BUFFER = ThreadLocal.withInitial(() -> BufferUtils.createFloatBuffer(16));
    private static final ThreadLocal<float[]> TEMP_MATRIX_ARRAY = ThreadLocal.withInitial(() -> new float[16]);

    public GeoEntityRenderer(RenderManager renderManager) {
        super(renderManager);
        this.worldMatrix = new Matrix4f();
        this.modelMatrix = new Matrix4f();
        this.renderState = EModelRenderCycle.INITIAL;
    }

    /**
     * Renders the entity. Assumes GL matrix is already translated to entity position.
     */
    public void renderEntity(T t, float entityYaw, float partialTick, int packedLight) {
        AnimationEvent<?> event = t.processAnimation(partialTick);
        Minecraft minecraft = Minecraft.getMinecraft();
        if (event != null && minecraft.player != null) {
            Entity entity = t.getEntity();
            boolean visible = !entity.isInvisibleToPlayer(minecraft.player);
            ResourceLocation texture = t.getTextureLocation();
            boolean translucent = t.getCurrentModel().getGeoModel().isTranslucentTexture(0);

            if (visible || translucent) {
                Color color = getRenderColor(t, partialTick, packedLight);
                AnimatedGeoModel model = t.getCurrentModel();

                // Capture current modelview as world matrix
                captureModelViewMatrix(this.worldMatrix);
                setCurrentModelRenderCycle(EModelRenderCycle.INITIAL);

                GlStateManager.pushMatrix();
                GlStateManager.rotate(180.0f - entityYaw, 0, 1, 0);

                int overlay = packOverlayCoords(entity, 0.0f);
                renderWithBoneAndRenderType(model, t, partialTick, texture, 0, packedLight, overlay, color.getRed() / 255.0f, color.getGreen() / 255.0f, color.getBlue() / 255.0f, color.getAlpha() / 255.0f);

                GlStateManager.popMatrix();
            }
        }
    }

    @Override
    public void renderEarly(T animatable, float partialTick, int packedLight, int packedOverlayIn, float red, float green, float blue, float alpha) {
        captureModelViewMatrix(this.modelMatrix);
        IGeoRenderer.super.renderEarly(animatable, partialTick, packedLight, packedOverlayIn, red, green, blue, alpha);
    }

    /**
     * Packs overlay coordinates. In 1.12.2 there is no overlay UV; returns 0.
     */
    public static int packOverlayCoords(Entity entity, float f) {
        return 0;
    }

    @Override
    @NotNull
    public IRenderCycle getCurrentModelRenderCycle() {
        return this.renderState;
    }

    @Override
    public void setCurrentModelRenderCycle(IRenderCycle cycle) {
        this.renderState = cycle;
    }

    /**
     * Captures the current GL modelview matrix into the given Matrix4f.
     */
    private static void captureModelViewMatrix(Matrix4f dest) {
        FloatBuffer buffer = TEMP_MATRIX_BUFFER.get();
        float[] array = TEMP_MATRIX_ARRAY.get();
        ((java.nio.Buffer) buffer).clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, buffer);
        ((java.nio.Buffer) buffer).flip();
        if (buffer.remaining() >= 16) {
            buffer.get(array);
            dest.load(array);
        }
    }
}
