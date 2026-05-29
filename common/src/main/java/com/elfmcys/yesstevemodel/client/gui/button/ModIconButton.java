package com.elfmcys.yesstevemodel.client.gui.button;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.capability.StarModelsCapability;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.C2SSetStarModelPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class ModIconButton extends FlatColorButton {

    private static final ResourceLocation ICON_TEXTURE = new ResourceLocation(YesSteveModel.MOD_ID, "texture/icon.png");

    public ModIconButton(int x, int y) {
        super(x, y, 20, 20, "", null);
        // Override the callback since we handle it in mousePressed
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        super.drawButton(mc, mouseX, mouseY, partialTicks);
        if (!this.visible) return;

        int iconOffsetX = (this.width - 16) / 2;
        int iconOffsetY = (this.height - 16) / 2;
        EntityPlayerSP localPlayer = mc.player;
        if (localPlayer != null) {
            mc.getTextureManager().bindTexture(ICON_TEXTURE);
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            final int ox = this.x + iconOffsetX;
            final int oy = this.y + iconOffsetY;
            PlayerCapability.get(localPlayer).ifPresent(cap -> {
                StarModelsCapability.get(localPlayer).ifPresent(cap2 -> {
                    if (cap2.containsModel(cap.getModelId())) {
                        Gui.drawModalRectWithCustomSizedTexture(ox, oy, 16.0f, 0.0f, 16, 16, 256, 256);
                    } else {
                        Gui.drawModalRectWithCustomSizedTexture(ox, oy, 0.0f, 0.0f, 16, 16, 256, 256);
                    }
                });
            });
        }
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (super.mousePressed(mc, mouseX, mouseY)) {
            EntityPlayerSP localPlayer = mc.player;
            if (localPlayer != null) {
                PlayerCapability.get(localPlayer).ifPresent(cap -> {
                    StarModelsCapability.get(localPlayer).ifPresent(cap2 -> {
                        String str = cap.getModelId();
                        if (cap2.containsModel(str)) {
                            cap2.removeModel(str);
                            NetworkHandler.sendToServer(C2SSetStarModelPacket.remove(str));
                        } else {
                            cap2.addModel(str);
                            NetworkHandler.sendToServer(C2SSetStarModelPacket.add(str));
                        }
                    });
                });
            }
            return true;
        }
        return false;
    }
}
