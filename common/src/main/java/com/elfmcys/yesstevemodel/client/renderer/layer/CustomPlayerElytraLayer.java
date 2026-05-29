package com.elfmcys.yesstevemodel.client.renderer.layer;

import com.elfmcys.yesstevemodel.client.entity.CustomPlayerEntity;
import com.elfmcys.yesstevemodel.geckolib3.geo.GeoLayerRenderer;
import com.elfmcys.yesstevemodel.geckolib3.geo.animated.AnimatedGeoModel;
import com.elfmcys.yesstevemodel.geckolib3.util.RenderUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelElytra;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class CustomPlayerElytraLayer extends GeoLayerRenderer<CustomPlayerEntity> {

    private static final ResourceLocation WINGS_LOCATION = new ResourceLocation("textures/entity/elytra.png");

    private final ModelElytra elytraModel;

    public CustomPlayerElytraLayer(RenderManager renderManager) {
        this.elytraModel = new ModelElytra();
    }

    @Override
    public void render(int packedLightIn, CustomPlayerEntity entityLivingBaseIn, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ResourceLocation cloakTextureLocation;
        EntityLivingBase entity = entityLivingBaseIn.getEntity();
        ItemStack stack = entity.getItemStackFromSlot(net.minecraft.inventory.EntityEquipmentSlot.CHEST);
        if (stack.getItem() != net.minecraft.init.Items.ELYTRA) {
            stack = ItemStack.EMPTY;
        }
        AnimatedGeoModel animatedGeoModel = entityLivingBaseIn.getCurrentModel();
        if (!stack.isEmpty() && animatedGeoModel != null && !animatedGeoModel.elytraBones().isEmpty() && (entity instanceof EntityPlayer)) {
            EntityPlayer player = (EntityPlayer) entity;
            // In 1.12.2, use the elytra texture directly
            cloakTextureLocation = WINGS_LOCATION;

            GlStateManager.pushMatrix();
            renderElytra(animatedGeoModel);
            GlStateManager.translate(0.0d, 1.5d, 0.0d);
            GlStateManager.rotate(180.0f, 0, 0, 1);
            GlStateManager.scale(2.0f, 2.0f, 2.0f);

            this.elytraModel.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 1.0f / 16.0f, entity);
            Minecraft.getMinecraft().getTextureManager().bindTexture(cloakTextureLocation);
            this.elytraModel.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 1.0f / 16.0f);

            GlStateManager.popMatrix();
        }
    }

    public void renderElytra(AnimatedGeoModel model) {
        RenderUtils.prepMatrixForLocator(model.elytraBones());
    }
}
