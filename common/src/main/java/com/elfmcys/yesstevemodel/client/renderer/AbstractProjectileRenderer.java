package com.elfmcys.yesstevemodel.client.renderer;

import com.elfmcys.yesstevemodel.geckolib3.core.AnimatableEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.event.predicate.AnimationEvent;
import com.elfmcys.yesstevemodel.geckolib3.core.util.Color;
import com.elfmcys.yesstevemodel.geckolib3.geo.IGeoRenderer;
import com.elfmcys.yesstevemodel.geckolib3.geo.animated.AnimatedGeoModel;
import com.elfmcys.yesstevemodel.geckolib3.util.EModelRenderCycle;
import com.elfmcys.yesstevemodel.geckolib3.util.IRenderCycle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityThrowable;
import com.elfmcys.yesstevemodel.geckolib3.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import com.elfmcys.yesstevemodel.util.math.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

public abstract class AbstractProjectileRenderer<TEntity extends EntityThrowable, T extends AnimatableEntity<TEntity>> extends Render<TEntity> implements IGeoRenderer<T> {

    public Matrix4f modelViewMatrix;
    public Matrix4f projectionMatrix;

    private IRenderCycle renderState;

    private static final ThreadLocal<FloatBuffer> TEMP_MATRIX_BUFFER = ThreadLocal.withInitial(() -> BufferUtils.createFloatBuffer(16));
    private static final ThreadLocal<float[]> TEMP_MATRIX_ARRAY = ThreadLocal.withInitial(() -> new float[16]);

    public AbstractProjectileRenderer(RenderManager renderManager) {
        super(renderManager);
        this.modelViewMatrix = new Matrix4f();
        this.projectionMatrix = new Matrix4f();
        this.renderState = EModelRenderCycle.INITIAL;
    }

    /**
     * Renders the projectile. Called from CustomProjectileRenderer.
     */
    public void render(T animatable, float entityYaw, float partialTick, int packedLight) {
        AnimationEvent<?> event = animatable.processAnimation(partialTick);
        Minecraft minecraft = Minecraft.getMinecraft();
        if (event != null && minecraft.player != null) {
            EntityThrowable projectile = animatable.getEntity();
            boolean isVisible = !projectile.isInvisibleToPlayer(minecraft.player);
            ResourceLocation texture = animatable.getTextureLocation();
            boolean translucent = animatable.getCurrentModel().getGeoModel().isTranslucentTexture(0);

            if (isVisible) {
                Color color = getRenderColor(animatable, partialTick, packedLight);
                AnimatedGeoModel model = animatable.getCurrentModel();

                // Capture current modelview
                captureModelViewMatrix(this.modelViewMatrix);
                setCurrentModelRenderCycle(EModelRenderCycle.INITIAL);

                GlStateManager.pushMatrix();
                float yaw = MathHelper.lerp(partialTick, projectile.prevRotationYaw, projectile.rotationYaw) - 90.0f;
                float pitch = MathHelper.lerp(partialTick, projectile.prevRotationPitch, projectile.rotationPitch);
                GlStateManager.rotate(yaw, 0, 1, 0);
                GlStateManager.rotate(pitch, 0, 0, 1);

                int overlay = packOverlayCoords(projectile, 0.0f);
                renderWithBoneAndRenderType(model, animatable, partialTick, texture, 0, packedLight, overlay, color.getRed() / 255.0f, color.getGreen() / 255.0f, color.getBlue() / 255.0f, color.getAlpha() / 255.0f);

                GlStateManager.popMatrix();
            }
        }
    }

    @Override
    public void renderEarly(T animatable, float partialTick, int packedLight, int packedOverlayIn, float red, float green, float blue, float alpha) {
        captureModelViewMatrix(this.projectionMatrix);
        IGeoRenderer.super.renderEarly(animatable, partialTick, packedLight, packedOverlayIn, red, green, blue, alpha);
    }

    public static int packOverlayCoords(Entity entity, float u) {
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
