package com.elfmcys.yesstevemodel.client.event;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.client.renderer.CustomEntityTranslucentRenderType;
import com.elfmcys.yesstevemodel.client.renderer.CustomPlayerRenderer;
import com.elfmcys.yesstevemodel.client.renderer.RendererManager;
import com.elfmcys.yesstevemodel.config.GeneralConfig;
import com.elfmcys.yesstevemodel.event.api.SpecialPlayerRenderEvent;
import com.elfmcys.yesstevemodel.geckolib3.geo.NativeModelRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import com.elfmcys.yesstevemodel.geckolib3.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderFirstPlayerBackground {
    // Avoid rendering multiple times per frame
    private static boolean currentFrameRendered = false;

    private RenderFirstPlayerBackground() {
    }

    public static void resetFrame() {
        currentFrameRendered = false;
    }

    /**
     * Renders the first-person hand model background. Called from hand render event.
     */
    public static void onRenderHand(int packedLight, float partialTick) {
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        if (GeneralConfig.DISABLE_SELF_MODEL) {
            return;
        }
        if (GeneralConfig.DISABLE_SELF_HANDS) {
            return;
        }
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (player == null || currentFrameRendered) {
            return;
        }
        currentFrameRendered = true;
        PlayerCapability.get(player).ifPresent(cap -> {
            if (!cap.isModelActive()) {
                return;
            }
            String modelId = cap.getModelId();
            ModelAssembly modelAssembly = cap.getModelAssembly();
            if (modelAssembly == null || !modelAssembly.getAnimationBundle().getArmModel().hasCustomLimbs) {
                return;
            }
            CustomPlayerRenderer instance = RendererManager.getPlayerRenderer();
            if (!SpecialPlayerRenderEvent.post(new SpecialPlayerRenderEvent(player, cap, modelId))) {
                return;
            }
            ResourceLocation texture = cap.getTextureLocation();
            int textureIndex = cap.getTextureIndex();

            // Set up GL state for translucent rendering
            boolean translucent = modelAssembly.getAnimationBundle().getArmModel().isTranslucentTexture(textureIndex);
            if (translucent) {
                CustomEntityTranslucentRenderType.setup(texture);
            } else {
                Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
            }

            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.getBuffer();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.OLDMODEL_POSITION_TEX_NORMAL);

            if (instance != null) {
                GlStateManager.pushMatrix();
                if (Minecraft.getMinecraft().gameSettings.viewBobbing) {
                    applyHandTransform(partialTick, player);
                }
                GlStateManager.translate(0.0d, -1.5d, 0.0d);
                NativeModelRenderer.renderMesh(buffer, modelAssembly.getAnimationBundle().getArmModel(), modelAssembly.getAnimationBundle().getArmModel().getBoneTransformData(), null, textureIndex, 3, packedLight, 0, 1.0f, 1.0f, 1.0f, 1.0f, texture);
                GlStateManager.popMatrix();
            }

            tessellator.draw();

            if (translucent) {
                CustomEntityTranslucentRenderType.cleanup();
            }
        });
    }

    private static void applyHandTransform(float partialTick, EntityPlayer player) {
        float walkPhase = -(player.distanceWalkedModified + ((player.distanceWalkedModified - player.prevDistanceWalkedModified) * partialTick));
        float fLerp = MathHelper.lerp(partialTick, player.prevCameraYaw, player.cameraYaw);
        GlStateManager.translate((-MathHelper.sin(walkPhase * 3.1415927f)) * fLerp * 0.5f, Math.abs(MathHelper.cos(walkPhase * 3.1415927f) * fLerp), 0.0d);
        GlStateManager.rotate(MathHelper.sin(walkPhase * 3.1415927f) * fLerp * 3.0f, 0, 0, -1);
        GlStateManager.rotate(Math.abs(MathHelper.cos((walkPhase * 3.1415927f) - 0.2f) * fLerp) * 5.0f, -1, 0, 0);
    }
}
