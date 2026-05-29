package com.elfmcys.yesstevemodel.client.renderer;

import com.elfmcys.yesstevemodel.capability.ProjectileCapability;
import com.elfmcys.yesstevemodel.client.entity.GeckoProjectileEntity;
import com.elfmcys.yesstevemodel.client.entity.GeoEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class ProjectileRenderer extends AbstractProjectileRenderer<EntityThrowable, GeoEntity<EntityThrowable>> {
    public ProjectileRenderer(RenderManager renderManager) {
        super(renderManager);
    }

    /**
     * Renders the projectile. Called from CustomProjectileRenderer.
     */
    public void render(EntityThrowable projectile, float entityYaw, float partialTick, int packedLight) {
        if (Minecraft.getMinecraft().player == null || projectile.isInvisibleToPlayer(Minecraft.getMinecraft().player)) {
            return;
        }
        ProjectileCapability.get(projectile).ifPresent(cap -> {
            cap.tickModel();
            @SuppressWarnings("unchecked")
            GeoEntity<EntityThrowable> geoEntity = (GeoEntity<EntityThrowable>) (GeoEntity<?>) new GeckoProjectileEntity(projectile);
            super.render(geoEntity, entityYaw, partialTick, packedLight);
        });
    }

    @NotNull
    public ResourceLocation getEntityTexture(EntityThrowable entity) {
        return ProjectileCapability.get(entity).map(ProjectileCapability::getTextureLocation).orElse(new ResourceLocation("missingno"));
    }
}
