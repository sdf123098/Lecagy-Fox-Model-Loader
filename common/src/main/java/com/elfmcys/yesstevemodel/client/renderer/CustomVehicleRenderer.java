package com.elfmcys.yesstevemodel.client.renderer;

import com.elfmcys.yesstevemodel.capability.VehicleCapability;

import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.math.Vec3d;

public class CustomVehicleRenderer {
    /**
     * Renders a custom vehicle model if available. Returns false if custom model was rendered.
     */
    public static boolean renderVehicle(Entity entity, float entityYaw, float partialTick, int packedLight) {
        return VehicleCapability.get(entity).map(cap -> {
            if (cap.isModelInitialized() && cap.isModelReady()) {
                RendererManager.getVehicleRenderer().renderEntity(cap, getBodyRotation(entity, entityYaw, partialTick), partialTick, packedLight);
                return false;
            }
            return true;
        }).orElse(true);
    }

    public static float getBodyRotation(Entity entity, float entityYaw, float partialTick) {
        float bodyRotation = entityYaw;
        if (entity instanceof EntityLivingBase) {
            bodyRotation = getLivingBodyRotation((EntityLivingBase) entity, partialTick);
        } else if (entity instanceof EntityMinecart) {
            bodyRotation = getMinecartBodyRotation((EntityMinecart) entity, partialTick, bodyRotation);
        }
        return bodyRotation;
    }

    private static float getLivingBodyRotation(EntityLivingBase entity, float partialTick) {
        float bodyYaw = lerp(partialTick, entity.prevRenderYawOffset, entity.renderYawOffset);
        float headYaw = lerp(partialTick, entity.prevRotationYawHead, entity.rotationYawHead);

        if (entity.isRiding() && entity.getRidingEntity() != null) {
            Entity vehicle = entity.getRidingEntity();
            if (vehicle instanceof EntityLivingBase) {
                EntityLivingBase livingVehicle = (EntityLivingBase) vehicle;
                float vehicleBodyYaw = lerp(partialTick, livingVehicle.prevRenderYawOffset, livingVehicle.renderYawOffset);
                float yawDiff = MathHelper.clamp(wrapDegrees(headYaw - vehicleBodyYaw), -85.0f, 85.0f);
                bodyYaw = headYaw - yawDiff;

                if (yawDiff * yawDiff > 2500.0f) {
                    bodyYaw += yawDiff * 0.2f;
                }
            }
        }
        return bodyYaw;
    }

    private static float getMinecartBodyRotation(EntityMinecart minecart, float partialTick, float defaultYaw) {
        double interpX = lerp(partialTick, minecart.prevPosX, minecart.posX);
        double interpY = lerp(partialTick, minecart.prevPosY, minecart.posY);
        double interpZ = lerp(partialTick, minecart.prevPosZ, minecart.posZ);

        float calculatedYaw = defaultYaw;

        // Simplified minecart rotation calculation
        return calculatedYaw;
    }

    // 1.12.2 does not have MathHelper.lerp, so we provide our own
    private static float lerp(float t, float a, float b) {
        return a + t * (b - a);
    }

    private static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    private static float wrapDegrees(float degrees) {
        degrees = degrees % 360.0f;
        if (degrees >= 180.0f) degrees -= 360.0f;
        if (degrees < -180.0f) degrees += 360.0f;
        return degrees;
    }
}
