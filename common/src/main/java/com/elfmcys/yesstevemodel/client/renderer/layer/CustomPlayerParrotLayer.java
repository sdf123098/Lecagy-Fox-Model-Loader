package com.elfmcys.yesstevemodel.client.renderer.layer;

import com.elfmcys.yesstevemodel.client.entity.CustomPlayerEntity;
import com.elfmcys.yesstevemodel.geckolib3.geo.GeoLayerRenderer;
import com.elfmcys.yesstevemodel.geckolib3.geo.animated.AnimatedGeoModel;
import com.elfmcys.yesstevemodel.geckolib3.util.RenderUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelParrot;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityParrot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

/**
 * Parrot shoulder layer. In 1.12.2, parrots sitting on shoulders exist
 * but the rendering is handled differently. This is a simplified version.
 */
public class CustomPlayerParrotLayer extends GeoLayerRenderer<CustomPlayerEntity> {

    private static final String TAG_ID = "id";
    private static final String TAG_VARIANT = "Variant";

    private static final ResourceLocation[] PARROT_TEXTURES = new ResourceLocation[]{
            new ResourceLocation("textures/entity/parrot/parrot_blue.png"),
            new ResourceLocation("textures/entity/parrot/parrot_green.png"),
            new ResourceLocation("textures/entity/parrot/parrot_grey.png"),
            new ResourceLocation("textures/entity/parrot/parrot_red_blue.png"),
            new ResourceLocation("textures/entity/parrot/parrot_yellow_blue.png")
    };

    private final ModelParrot parrotModel;

    public CustomPlayerParrotLayer() {
        this.parrotModel = new ModelParrot();
    }

    @Override
    public void render(int packedLightIn, CustomPlayerEntity entityLivingBaseIn, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        EntityPlayer player = (EntityPlayer) entityLivingBaseIn.getEntity();
        AnimatedGeoModel model = entityLivingBaseIn.getCurrentModel();
        if (model == null) {
            return;
        }
        if (!model.leftShoulderBones().isEmpty()) {
            renderParrot(packedLightIn, model, player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, true);
        }
        if (!model.rightShoulderBones().isEmpty()) {
            renderParrot(packedLightIn, model, player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, false);
        }
    }

    private void renderParrot(int packedLightIn, AnimatedGeoModel model, EntityPlayer player, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, boolean isLeftShoulder) {
        NBTTagCompound shoulderEntity = isLeftShoulder ? player.getEntityData().getCompoundTag("ShoulderEntityLeft") : player.getEntityData().getCompoundTag("ShoulderEntityRight");
        if (shoulderEntity.hasKey(TAG_ID) && "minecraft:parrot".equals(shoulderEntity.getString(TAG_ID))) {
            GlStateManager.pushMatrix();
            applyParrotTransform(model, isLeftShoulder);
            GlStateManager.translate(0.0d, 1.5d, 0.0d);
            GlStateManager.rotate(180.0f, 0, 0, 1);

            int variant = shoulderEntity.hasKey(TAG_VARIANT) ? shoulderEntity.getInteger(TAG_VARIANT) : 0;
            ResourceLocation texture = PARROT_TEXTURES[variant % PARROT_TEXTURES.length];
            Minecraft.getMinecraft().getTextureManager().bindTexture(texture);

            this.parrotModel.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 1.0f / 16.0f, player);
            this.parrotModel.render(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 1.0f / 16.0f);

            GlStateManager.popMatrix();
        }
    }

    public void applyParrotTransform(AnimatedGeoModel model, boolean isLeftShoulder) {
        if (isLeftShoulder) {
            RenderUtils.prepMatrixForLocator(model.leftShoulderBones());
        } else {
            RenderUtils.prepMatrixForLocator(model.rightShoulderBones());
        }
    }
}
