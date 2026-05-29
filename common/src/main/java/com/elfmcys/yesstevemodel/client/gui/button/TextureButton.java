package com.elfmcys.yesstevemodel.client.gui.button;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.entity.PlayerPreviewEntity;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.client.gui.ModelMetadataPresenter;
import com.elfmcys.yesstevemodel.client.renderer.ModelPreviewRenderer;
import com.elfmcys.yesstevemodel.client.renderer.RendererManager;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.C2SRequestSwitchModelPacket;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.entity.EntityPlayerSP;
import org.lwjgl.opengl.GL11;

import java.util.List;

public class TextureButton extends GuiButton {

    private static int nextId = 27000;

    public final PlayerPreviewEntity previewEntity;

    public final ModelAssembly modelAssembly;

    public TextureButton(int x, int y, PlayerPreviewEntity previewEntity, ModelAssembly modelAssembly) {
        super(nextId++, x, y, 54, 102, "");
        this.previewEntity = previewEntity;
        this.modelAssembly = modelAssembly;
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (super.mousePressed(mc, mouseX, mouseY)) {
            EntityPlayerSP localPlayer = mc.player;
            if (localPlayer != null) {
                PlayerCapability.get(localPlayer).ifPresent(cap -> {
                    cap.setCurrentTexture(this.previewEntity.getCurrentTextureName());
                    NetworkHandler.sendToServer(new C2SRequestSwitchModelPacket(this.previewEntity.getModelId(), this.previewEntity.getCurrentTextureName()));
                });
            }
            return true;
        }
        return false;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
        FontRenderer font = mc.fontRenderer;

        // Background
        this.drawGradientRect(this.x, this.y, this.x + this.width, this.y + this.height, -12369342, -12369342);

        // Player preview
        renderPlayerPreview(mc, partialTicks);

        // Texture name
        String texName = this.previewEntity.getCurrentTextureName();
        String displayName = ModelMetadataPresenter.getLocalizedModelString(this.modelAssembly, String.format("files.player.texture.%s", texName), texName);
        List<String> nameLines = font.listFormattedStringToWidth(displayName, 50);
        if (nameLines.size() > 1) {
            drawCenteredString(font, nameLines.get(0), this.x + (this.width / 2), (this.y + this.height) - 19, 15986656);
            drawCenteredString(font, nameLines.get(1), this.x + (this.width / 2), (this.y + this.height) - 10, 15986656);
        } else {
            drawCenteredString(font, displayName, this.x + (this.width / 2), (this.y + this.height) - 15, 15986656);
        }

        // Hover border
        if (this.hovered) {
            this.drawGradientRect(this.x, this.y + 1, this.x + 1, (this.y + this.height) - 1, -790560, -790560);
            this.drawGradientRect(this.x, this.y, this.x + this.width, this.y + 1, -790560, -790560);
            this.drawGradientRect((this.x + this.width) - 1, this.y + 1, this.x + this.width, (this.y + this.height) - 1, -790560, -790560);
            this.drawGradientRect(this.x, (this.y + this.height) - 1, this.x + this.width, this.y + this.height, -790560, -790560);
        }
    }

    public void renderPlayerPreview(Minecraft mc, float partialTick) {
        double guiScale = new net.minecraft.client.gui.ScaledResolution(mc).getScaleFactor();
        int scissorX = (int) (this.x * guiScale);
        int scissorY = (int) (mc.displayHeight - ((this.y + this.height - 20) * guiScale));
        int scissorW = (int) (this.width * guiScale);
        int scissorH = (int) ((this.height - 20) * guiScale);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(scissorX, scissorY, scissorW, scissorH);
        ModelPreviewRenderer.renderLivingEntityPreview(this.x + (this.width / 2.0f), this.y + (this.height / 2.0f) + 24.0f, 35.0f, partialTick, this.previewEntity, RendererManager.getPlayerRenderer(), false, true);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }
}
