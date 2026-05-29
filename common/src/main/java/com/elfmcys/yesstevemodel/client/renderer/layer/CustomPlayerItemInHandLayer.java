package com.elfmcys.yesstevemodel.client.renderer.layer;

// TODO: SlashBlade compat not ready for 1.12.2
// import rip.ysm.compat.slashblade.SlashBladeRenderer;
// import rip.ysm.compat.slashblade.SlashBladeCompat;
import com.elfmcys.yesstevemodel.client.entity.CustomPlayerEntity;
import com.elfmcys.yesstevemodel.geckolib3.geo.GeoLayerRenderer;
import com.elfmcys.yesstevemodel.geckolib3.geo.animated.AnimatedGeoModel;
import com.elfmcys.yesstevemodel.geckolib3.util.RenderUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHandSide;

public class CustomPlayerItemInHandLayer extends GeoLayerRenderer<CustomPlayerEntity> {

    public CustomPlayerItemInHandLayer() {
    }

    @Override
    public void render(int packedLightIn, CustomPlayerEntity entityLivingBaseIn, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        EntityLivingBase entity = entityLivingBaseIn.getEntity();
        AnimatedGeoModel animatedGeoModel = entityLivingBaseIn.getCurrentModel();
        if (animatedGeoModel == null) {
            return;
        }
        ItemStack offhandItem = entity.getHeldItemOffhand();
        ItemStack mainHandItem = entity.getHeldItemMainhand();
        if (!offhandItem.isEmpty() || !mainHandItem.isEmpty()) {
            GlStateManager.pushMatrix();
            boolean useExtraPlayer = entityLivingBaseIn.isRenderLayersFirst();
            if (!animatedGeoModel.rightHandBones().isEmpty()) {
                // TODO: SlashBlade compat not ready for 1.12.2
                // if (SlashBladeCompat.isSlashBladeItem(mainHandItem)) {
                //     SlashBladeRenderer.renderOnEntity(entity, animatedGeoModel, packedLightIn, mainHandItem, partialTick);
                // } else {
                    // TODO: Compat removed - no 1.12.2 version (TacCompat)
//                    TacCompat.handleGunSound(entity, mainHandItem);
                    renderItem(animatedGeoModel, entity, mainHandItem, ItemCameraTransforms.TransformType.THIRD_PERSON_RIGHT_HAND, EnumHandSide.RIGHT, packedLightIn);
//                    TacCompat.handleItemSound(mainHandItem);
                // }
            }
            if (!animatedGeoModel.leftHandBones().isEmpty()) {
                // TODO: SlashBlade compat not ready for 1.12.2
                // if (SlashBladeCompat.isSlashBladeItem(offhandItem)) {
                //     SlashBladeRenderer.renderRightWaist(animatedGeoModel, packedLightIn, offhandItem);
                // } else {
                    // TODO: Compat removed - no 1.12.2 version (SWarfareCompat)
//                    if (!SWarfareCompat.isGunItem(offhandItem)) {
                        renderItem(animatedGeoModel, entity, offhandItem, ItemCameraTransforms.TransformType.THIRD_PERSON_LEFT_HAND, EnumHandSide.LEFT, packedLightIn);
//                    }
                // }
            }
            GlStateManager.popMatrix();
            // TODO: Compat removed - no 1.12.2 version (TacCompat, SWarfareCompat)
//            TacCompat.applyItemTransform(offhandItem, animatedGeoModel, entity, packedLightIn, partialTick);
//            SWarfareCompat.applyGunTransform(offhandItem, animatedGeoModel, entity, packedLightIn, partialTick);
        }
    }

    public void renderItem(AnimatedGeoModel model, EntityLivingBase livingEntity, ItemStack itemStack, ItemCameraTransforms.TransformType transformType, EnumHandSide handSide, int packedLight) {
        if (!itemStack.isEmpty()) {
            boolean isLeftHand = handSide == EnumHandSide.LEFT;
            GlStateManager.pushMatrix();
            if (!applyItemBoneTransform(handSide, model)) {
                GlStateManager.translate(0.0d, -0.0625d, -0.1d);
                GlStateManager.rotate(-90.0f, 1, 0, 0);
                // TODO: Compat removed - no 1.12.2 version (SWarfareCompat)
//                if (SWarfareCompat.isGunItem(itemStack)) {
//                    GlStateManager.translate(0.1d, 0.0d, 0.0d);
//                    GlStateManager.scale(1.25f, 1.25f, 1.25f);
//                }
                Minecraft.getMinecraft().getRenderItem().renderItem(itemStack, transformType);
            }
            GlStateManager.popMatrix();
            (isLeftHand ? model.rightHandChain() : model.leftHandChains()).forEach(list -> {
                GlStateManager.pushMatrix();
                if (!RenderUtils.prepMatrixForLocator(list)) {
                    GlStateManager.translate(0.0d, -0.0625d, -0.1d);
                    GlStateManager.rotate(-90.0f, 1, 0, 0);
                    // TODO: Compat removed - no 1.12.2 version (SWarfareCompat)
//                    if (SWarfareCompat.isGunItem(itemStack)) {
//                        GlStateManager.scale(1.25f, 1.25f, 1.25f);
//                    }
                    Minecraft.getMinecraft().getRenderItem().renderItem(itemStack, transformType);
                }
                GlStateManager.popMatrix();
            });
        }
    }

    public boolean applyItemBoneTransform(EnumHandSide handSide, AnimatedGeoModel model) {
        if (handSide == EnumHandSide.LEFT) {
            return RenderUtils.prepMatrixForLocator(model.leftHandBones());
        }
        return RenderUtils.prepMatrixForLocator(model.rightHandBones());
    }
}
