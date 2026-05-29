package com.elfmcys.yesstevemodel.client.renderer;

import com.elfmcys.yesstevemodel.capability.VehicleCapability;
import com.elfmcys.yesstevemodel.client.entity.GeckoVehicleEntity;
import com.elfmcys.yesstevemodel.geckolib3.geo.GeoEntityRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class VehicleRenderer extends GeoEntityRenderer<Entity, GeckoVehicleEntity> {
    public VehicleRenderer(RenderManager renderManager) {
        super(renderManager);
    }

    /**
     * Renders the vehicle entity. Called from CustomVehicleRenderer.
     */
    public void render(Entity entity, float entityYaw, float partialTick, int packedLight) {
        if (Minecraft.getMinecraft().player == null || entity.isInvisibleToPlayer(Minecraft.getMinecraft().player)) {
            return;
        }
        VehicleCapability.get(entity).ifPresent(cap -> {
            cap.tickModel();
            renderEntity(cap, entityYaw, partialTick, packedLight);
        });
    }

    @NotNull
    public ResourceLocation getEntityTexture(Entity entity) {
        return VehicleCapability.get(entity).map(VehicleCapability::getTextureLocation).orElse(new ResourceLocation("missingno"));
    }
}
