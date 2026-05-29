package com.elfmcys.yesstevemodel.client.renderer;

import com.elfmcys.yesstevemodel.capability.ProjectileCapability;
import net.minecraft.entity.projectile.EntityThrowable;

public class CustomProjectileRenderer {
    /**
     * Renders a custom projectile model if available. Returns false if custom model was rendered.
     */
    public static boolean renderProjectile(EntityThrowable projectile, float entityYaw, float partialTick, int packedLight) {
        return ProjectileCapability.get(projectile).map(cap -> {
            if (cap.isModelInitialized() && cap.isModelReady()) {
                RendererManager.getProjectileRenderer().render(projectile, entityYaw, partialTick, packedLight);
                return false;
            }
            return true;
        }).orElse(true);
    }
}
