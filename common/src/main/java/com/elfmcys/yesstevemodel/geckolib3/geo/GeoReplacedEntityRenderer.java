package com.elfmcys.yesstevemodel.geckolib3.geo;

import com.elfmcys.yesstevemodel.capability.VehicleCapability;
import com.elfmcys.yesstevemodel.client.entity.LivingAnimatable;
import com.elfmcys.yesstevemodel.geckolib3.core.event.predicate.AnimationEvent;
import com.elfmcys.yesstevemodel.geckolib3.core.util.Color;
import com.elfmcys.yesstevemodel.geckolib3.geo.animated.AnimatedGeoModel;
import com.elfmcys.yesstevemodel.geckolib3.model.provider.data.EntityModelData;
import com.elfmcys.yesstevemodel.geckolib3.util.EModelRenderCycle;
import com.elfmcys.yesstevemodel.geckolib3.util.IRenderCycle;
// Mixin accessor not available in 1.12.2
// import com.elfmcys.yesstevemodel.mixin.client.LivingEntityAccessor;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.elfmcys.yesstevemodel.util.math.Matrix4f;
import com.elfmcys.yesstevemodel.util.math.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.util.List;
import java.util.Optional;

@SuppressWarnings("rawtypes")
public abstract class GeoReplacedEntityRenderer<TEntity extends EntityLivingBase, T extends LivingAnimatable<TEntity>> extends RenderLiving implements IGeoRenderer<T> {

    public final List<GeoLayerRenderer<T>> layerRenderers = new ObjectArrayList<>();

    public Matrix4f dispatchedMat = new Matrix4f();

    public Matrix4f renderEarlyMat = new Matrix4f();

    private IRenderCycle currentModelRenderCycle = EModelRenderCycle.INITIAL;

    private static final ThreadLocal<FloatBuffer> TEMP_MATRIX_BUFFER = ThreadLocal.withInitial(() -> BufferUtils.createFloatBuffer(16));
    private static final ThreadLocal<float[]> TEMP_MATRIX_ARRAY = ThreadLocal.withInitial(() -> new float[16]);

    public GeoReplacedEntityRenderer(RenderManager renderManager) {
        super(renderManager, new ModelPlayer(0.0f, true), 0.5f);
    }

    /**
     * Packs overlay coordinates for hurt/damage overlay.
     * In 1.12.2 there is no separate overlay UV; we return 0 for no overlay.
     */
    public static int packOverlayCoords(EntityLivingBase entity, float u) {
        return 0; // No overlay in 1.12.2 vertex format
    }

    @Override
    @NotNull
    public IRenderCycle getCurrentModelRenderCycle() {
        return this.currentModelRenderCycle;
    }

    @Override
    public void setCurrentModelRenderCycle(IRenderCycle cycle) {
        this.currentModelRenderCycle = cycle;
    }

    @Override
    public void renderEarly(T animatable, float partialTick, int packedLight, int packedOverlayIn, float red, float green, float blue, float alpha) {
        // Capture current modelview matrix into renderEarlyMat
        captureModelViewMatrix(this.renderEarlyMat);
        IGeoRenderer.super.renderEarly(animatable, partialTick, packedLight, packedOverlayIn, red, green, blue, alpha);
    }

    /**
     * Main entry point for entity rendering. Called from doRender and from preview.
     * Assumes the GL matrix is already translated to the entity position.
     */
    public void renderEntity(T t, float entityYaw, float partialTick, int packedLight) {
        renderEntityWithTexture(t, null, entityYaw, partialTick, packedLight);
    }

    /**
     * Renders the entity with an optional texture override.
     */
    public void renderEntityWithTexture(T t, @Nullable ResourceLocation resourceLocation, float entityYaw, float partialTick, int packedLight) {
        TEntity entityForEvent = t.getEntity();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.client.event.RenderLivingEvent.Pre(entityForEvent, (net.minecraft.client.renderer.entity.RenderLivingBase) this, partialTick, entityForEvent.posX, entityForEvent.posY, entityForEvent.posZ));
        AnimationEvent<?> event = t.processAnimation(partialTick);
        TEntity entity = t.getEntity();
        Minecraft minecraft = Minecraft.getMinecraft();
        if (event != null && minecraft.player != null) {
            EntityModelData modelData = event.getModelData();
            // Capture current modelview matrix
            captureModelViewMatrix(this.dispatchedMat);
            setCurrentModelRenderCycle(EModelRenderCycle.INITIAL);
            GlStateManager.pushMatrix();

            // Handle sleeping offset
            if (entity instanceof net.minecraft.entity.player.EntityPlayer && ((net.minecraft.entity.player.EntityPlayer) entity).isPlayerSleeping()) {
                // In 1.12.2, get bed orientation from the block state
                float eyeHeight = entity.getEyeHeight();
                // Simplified: no bed orientation offset for now
                // TODO: implement proper bed orientation in 1.12.2
            }

            setupRotations(entity, entityYaw, partialTick);

            // Vehicle expression offset
            if (entity.getRidingEntity() != null) {
                VehicleCapability.get(entity.getRidingEntity()).ifPresent(cap -> {
                    Vector3f vector3f = cap.getExpressionOffset();
                    if (vector3f != null) {
                        // Convert quaternion rotation to GlStateManager calls
                        // rotateZYX(z, 0, x) -> rotate X then Z
                        GlStateManager.rotate((float) Math.toDegrees(vector3f.x), 1, 0, 0);
                        GlStateManager.rotate((float) Math.toDegrees(vector3f.z), 0, 0, 1);
                    }
                });
            }

            preRenderCallback(entity, partialTick);
            GlStateManager.translate(0.0f, 0.01f, 0.0f);

            AnimatedGeoModel animatedGeoModel = t.getCurrentModel();
            int textureIndex = resourceLocation == null ? t.getTextureIndex() : 0;
            ResourceLocation texture = resourceLocation == null ? t.getTextureLocation() : resourceLocation;
            boolean visible = !entity.isInvisible();
            boolean translucent = animatedGeoModel.getGeoModel().isTranslucentTexture(textureIndex);

            Color color = getRenderColor(t, partialTick, packedLight);
            int overlay = packOverlayCoords(entity, getHurtOverlayProgress(entity, partialTick));

            // First pass: render with bone (scale/transform only)
            renderWithBone(animatedGeoModel, t, partialTick, packedLight, overlay, color.getRed() / 255.0f, color.getGreen() / 255.0f, color.getBlue() / 255.0f, color.getAlpha() / 255.0f);

            // Check if we should render layers first
            boolean useExtraPlayer = t.isRenderLayersFirst();

            // Render layers before main model if flagged
            if (useExtraPlayer && !(entity instanceof net.minecraft.entity.player.EntityPlayer && ((net.minecraft.entity.player.EntityPlayer) entity).isSpectator())) {
                renderLayers(t, partialTick, packedLight, event, modelData);
            }

            // Main model render with texture
            if (visible) {
                renderWithBoneAndRenderType(animatedGeoModel, t, partialTick, texture, textureIndex, packedLight, overlay, color.getRed() / 255.0f, color.getGreen() / 255.0f, color.getBlue() / 255.0f, color.getAlpha() / 255.0f);
            }

            // Render layers after main model if not flagged to render first
            if (!useExtraPlayer && !(entity instanceof net.minecraft.entity.player.EntityPlayer && ((net.minecraft.entity.player.EntityPlayer) entity).isSpectator())) {
                renderLayers(t, partialTick, packedLight, event, modelData);
            }

            GlStateManager.popMatrix();

            // Render name tag
            // In 1.12.2, name tags are rendered by the RenderManager, not here
            // TODO: implement name tag rendering if needed
        }
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.client.event.RenderLivingEvent.Post(entity, (net.minecraft.client.renderer.entity.RenderLivingBase) this, partialTick, entity.posX, entity.posY, entity.posZ));
    }

    /**
     * Renders all layer renderers (items, armor, elytra, etc.)
     */
    public void renderLayers(T entity, float partialTick, int packedLightIn, AnimationEvent<?> event, EntityModelData data) {
        for (GeoLayerRenderer<T> layerRenderer : this.layerRenderers) {
            layerRenderer.render(packedLightIn, entity, event.getLimbSwing(), event.getLimbSwingAmount(), partialTick, data.lerpedAge, data.rawNetHeadYaw, data.rawHeadPitch);
        }
    }

    public float getHurtOverlayProgress(TEntity entity, float partialTick) {
        return 0.0f;
    }

    public void preRenderCallback(EntityLivingBase entity, float partialTick) {
    }

    /**
     * Sets up entity rotations (body rotation, death animation, climbing, etc.)
     * Uses GlStateManager instead of PoseStack.
     */
    public void setupRotations(TEntity entity, float entityYaw, float partialTicks) {
        GlStateManager.rotate(180.0f - entityYaw, 0, 1, 0);

        // Death animation
        if (entity.deathTime > 0) {
            float f = ((float) entity.deathTime + partialTicks - 1.0F) / 20.0F * 1.6F;
            f = MathHelper.sqrt(f);
            if (f > 1.0F) f = 1.0F;
            GlStateManager.rotate(f * getDeathMaxRotation(entity), 0, 0, 1);
        }

        // Sneaking pose
        if (entity.isSneaking()) {
            GlStateManager.translate(0.0f, 0.2f, 0.0f);
        }
    }

    /**
     * Returns the maximum rotation angle for the death animation.
     */
    protected float getDeathMaxRotation(EntityLivingBase entity) {
        return 90.0f;
    }

    @Override
    protected boolean canRenderName(EntityLivingBase entity) {
        double d = entity.isSneaking() ? 32.0d : 64.0d;
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
        double distSq = entity.getDistanceSq(mc.player);
        return distSq < d * d && entity.getAlwaysRenderNameTag();
    }

    public final boolean addLayerRenderer(GeoLayerRenderer<T> layerRenderer) {
        return this.layerRenderers.add(layerRenderer);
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

    // MathHelper utility
    private static class MathHelper {
        static float sqrt(float value) {
            return (float) Math.sqrt(value);
        }
    }
}
