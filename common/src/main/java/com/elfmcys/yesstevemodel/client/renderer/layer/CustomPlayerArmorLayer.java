package com.elfmcys.yesstevemodel.client.renderer.layer;

import com.elfmcys.yesstevemodel.client.entity.CustomPlayerEntity;
import com.elfmcys.yesstevemodel.geckolib3.geo.GeoLayerRenderer;
import com.elfmcys.yesstevemodel.geckolib3.geo.animated.AnimatedGeoModel;
import com.elfmcys.yesstevemodel.geckolib3.util.RenderUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class CustomPlayerArmorLayer extends GeoLayerRenderer<CustomPlayerEntity> {

    private final RenderManager renderManager;

    public CustomPlayerArmorLayer(RenderManager renderManager) {
        this.renderManager = renderManager;
    }

    @Override
    public void render(int packedLightIn, CustomPlayerEntity entityLivingBaseIn, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        EntityPlayer player = entityLivingBaseIn.getEntity();
        AnimatedGeoModel model = entityLivingBaseIn.getCurrentModel();
        if (model != null && !model.headBones().isEmpty()) {
            ItemStack itemBySlot = player.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
            if (!itemBySlot.isEmpty() && !isArmorItem(itemBySlot)) {
                renderArmorPiece(packedLightIn, model, player, itemBySlot);
            }
            // TODO: Compat removed - no 1.12.2 version (SimpleHatsHelper)
//            ItemStack stack = SimpleHatsHelper.getHatItem(player);
//            if (stack != null && !stack.isEmpty()) {
//                renderArmorPiece(packedLightIn, model, player, stack);
//            }
        }
    }

    private boolean isArmorItem(ItemStack stack) {
        Item item = stack.getItem();
        return (item instanceof ItemArmor) && ((ItemArmor) item).armorType == EntityEquipmentSlot.HEAD;
    }

    private void renderArmorPiece(int packedLight, AnimatedGeoModel model, EntityPlayer player, ItemStack stack) {
        GlStateManager.pushMatrix();
        RenderUtils.prepMatrixForLocator(model.headBones());
        GlStateManager.scale(0.625f, 0.625f, 0.625f);
        GlStateManager.translate(0.0f, 0.25f, 0.0f);
        // In 1.12.2, render item on head using the item renderer
        Minecraft.getMinecraft().getRenderItem().renderItem(stack, player, net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.HEAD, false);
        GlStateManager.popMatrix();
    }
}
