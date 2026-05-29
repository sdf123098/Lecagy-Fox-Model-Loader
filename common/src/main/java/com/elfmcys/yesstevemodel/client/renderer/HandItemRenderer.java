package com.elfmcys.yesstevemodel.client.renderer;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.entity.PlayerGeoEntity;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.event.api.SpecialPlayerRenderEvent;
import com.elfmcys.yesstevemodel.geckolib3.geo.LayerTypeConstants;
import com.elfmcys.yesstevemodel.geckolib3.geo.NativeModelRenderer;
import com.elfmcys.yesstevemodel.geckolib3.geo.animated.AnimatedGeoModel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class HandItemRenderer {

    private PlayerGeoEntity geoModel = null;

    public void renderHandItem(EntityPlayerSP localPlayer, ModelAssembly modelAssembly, PlayerCapability capability, EnumHandSide arm, int packedLight, float partialTick) {
        AnimatedGeoModel model;
        if (this.geoModel == null || this.geoModel.getEntity() != localPlayer) {
            this.geoModel = new PlayerGeoEntity(localPlayer, capability);
        }
        this.geoModel.tickModel();
        if (this.geoModel.processAnimation(partialTick) == null || (model = this.geoModel.getCurrentModel()) == null) {
            return;
        }
        SpecialPlayerRenderEvent event = new SpecialPlayerRenderEvent(localPlayer, capability, capability.getModelId());
        if (!SpecialPlayerRenderEvent.post(event)) {
            return;
        }
        ResourceLocation resourceLocation = event.getTextureLocation() == null ? capability.getTextureLocation() : event.getTextureLocation();
        int textureIndex = event.getTextureLocation() == null ? capability.getTextureIndex() : 0;
        int renderPartMask = arm == EnumHandSide.LEFT ? LayerTypeConstants.TYPE_LEFT : LayerTypeConstants.TYPE_RIGHT;

        // Bind texture and set up GL state
        boolean translucent = model.getGeoModel().isTranslucentTexture(textureIndex);
        if (translucent) {
            CustomEntityTranslucentRenderType.setup(resourceLocation);
        } else {
            Minecraft.getMinecraft().getTextureManager().bindTexture(resourceLocation);
        }

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.OLDMODEL_POSITION_TEX_NORMAL);

        GlStateManager.pushMatrix();
        if (arm == EnumHandSide.LEFT) {
            GlStateManager.translate(0.25d, 1.8d, 0.0d);
        } else {
            GlStateManager.translate(-0.25d, 1.8d, 0.0d);
        }
        GlStateManager.scale(-1.0f, -1.0f, 1.0f);

        NativeModelRenderer.renderMesh(buffer, model.getGeoModel(), model.getMatrixData(), model.getAbsPivotData(), textureIndex, renderPartMask, packedLight, 0, 1.0f, 1.0f, 1.0f, 1.0f, resourceLocation);

        GlStateManager.popMatrix();

        tessellator.draw();

        if (translucent) {
            CustomEntityTranslucentRenderType.cleanup();
        }
    }
}
