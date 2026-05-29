package com.elfmcys.yesstevemodel.client.renderer;

import com.elfmcys.yesstevemodel.capability.ProjectileCapability;
import com.elfmcys.yesstevemodel.client.entity.GeoEntity;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class CustomFishingHookRenderer {
    /**
     * Tries to render a custom fishing hook model. Returns false if custom model was rendered.
     */
    public static boolean tryRenderCustomHook(EntityFishHook fishingHook, float entityYaw, float partialTick, int packedLight) {
        return ProjectileCapability.get(fishingHook).map(cap -> {
            if (cap.isModelInitialized() && cap.isModelReady()) {
                fishingHook.rotationPitch = 0.0f;
                fishingHook.prevRotationPitch = 0.0f;
                @SuppressWarnings("unchecked")
                GeoEntity<EntityThrowable> geoEntity = (GeoEntity<EntityThrowable>) (GeoEntity<?>) new com.elfmcys.yesstevemodel.client.entity.GeckoProjectileEntity(fishingHook);
                RendererManager.getProjectileRenderer().render(geoEntity, entityYaw, partialTick, packedLight);
                EntityPlayer playerOwner = fishingHook.getAngler();
                if (playerOwner != null) {
                    GlStateManager.pushMatrix();
                    renderFishingLine(fishingHook, partialTick, playerOwner);
                    GlStateManager.popMatrix();
                }
                return false;
            }
            return true;
        }).orElse(true);
    }

    private static void renderFishingLine(EntityFishHook fishingHook, float partialTick, EntityPlayer player) {
        int hand = player.getPrimaryHand() == EnumHandSide.RIGHT ? 1 : -1;
        if (player.getHeldItemMainhand().isEmpty()) {
            hand = -hand;
        }
        float swingProgressSqrt = MathHelper.sin(MathHelper.sqrt(player.getSwingProgress(partialTick)) * 3.1415927f);
        float yawOffset = lerp(partialTick, player.prevRenderYawOffset, player.renderYawOffset) * 0.017453292f;
        double dSin = MathHelper.sin(yawOffset);
        double dCos = MathHelper.cos(yawOffset);
        double handOffset = hand * 0.35d;

        // Calculate fishing line start position
        double anglerX = (lerp(partialTick, player.prevPosX, player.posX) - (dCos * handOffset)) - (dSin * 0.8d);
        double anglerY = ((player.prevPosY + player.getEyeHeight()) + ((player.posY - player.prevPosY) * partialTick)) - 0.45d;
        double anglerZ = (lerp(partialTick, player.prevPosZ, player.posZ) - (dSin * handOffset)) + (dCos * 0.8d);
        float anglerEye = player.isSneaking() ? -0.1875f : 0.0f;

        float startX = (float) (anglerX - lerp(partialTick, fishingHook.prevPosX, fishingHook.posX));
        float startY = ((float) (anglerY - (lerp(partialTick, fishingHook.prevPosY, fishingHook.posY) + 0.25d))) + anglerEye;
        float startZ = (float) (anglerZ - lerp(partialTick, fishingHook.prevPosZ, fishingHook.posZ));

        // Render fishing line using GL lines
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.glLineWidth(2.0f);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION_COLOR);

        for (int i = 0; i <= 16; i++) {
            float frac = i / 16.0f;
            float vx = startX * frac;
            float vy = (startY * ((frac * frac) + frac) * 0.5f) + 0.25f;
            float vz = startZ * frac;
            buffer.pos(vx, vy, vz).color(0, 0, 0, 255).endVertex();
        }

        tessellator.draw();

        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
    }

    // 1.12.2 does not have MathHelper.lerp, so we provide our own
    private static float lerp(float t, float a, float b) {
        return a + t * (b - a);
    }

    private static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }
}
