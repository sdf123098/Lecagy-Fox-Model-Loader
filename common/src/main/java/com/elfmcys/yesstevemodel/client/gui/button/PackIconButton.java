package com.elfmcys.yesstevemodel.client.gui.button;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.resource.models.ModelPackData;
import com.elfmcys.yesstevemodel.client.gui.ModelMetadataPresenter;
import com.elfmcys.yesstevemodel.util.FileTypeUtil;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PackIconButton extends GuiButton {

    private static final ResourceLocation DEFAULT_PACK_ICON = new ResourceLocation(YesSteveModel.MOD_ID, "texture/default_pack_icon.png");

    private static int nextId = 26000;

    private final ModelPackData packData;

    private final Runnable onPressCallback;

    public PackIconButton(int x, int y, int width, int height, ModelPackData packData, Runnable onPress) {
        super(nextId++, x, y, width, height, ModelMetadataPresenter.getLocalizedString(packData, "name", packData.getName()));
        this.packData = packData;
        this.onPressCallback = onPress;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
        FontRenderer font = mc.fontRenderer;

        // Background
        this.drawGradientRect(this.x, this.y, this.x + this.width, this.y + this.height, -6598176, -6598176);

        // Pack icon
        ResourceLocation location = FileTypeUtil.getPackIconLocation(this.packData.getPath());
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        // Check if texture is registered; if not use default
        net.minecraft.client.renderer.texture.ITextureObject texture = mc.getTextureManager().getTexture(location);
        if (texture == null) {
            mc.getTextureManager().bindTexture(DEFAULT_PACK_ICON);
        } else {
            mc.getTextureManager().bindTexture(location);
        }
        Gui.drawModalRectWithCustomSizedTexture(this.x, this.y, 0, 0, this.width, this.height, this.width, this.height);
        GlStateManager.disableBlend();

        // Pack name
        String msg = this.displayString;
        List<String> nameLines = font.listFormattedStringToWidth(msg, 45);
        if (nameLines.size() > 1) {
            drawCenteredString(font, nameLines.get(0), this.x + (this.width / 2), (this.y + this.height) - 19, 5592405);
            drawCenteredString(font, nameLines.get(1), this.x + (this.width / 2), (this.y + this.height) - 10, 5592405);
        } else {
            drawCenteredString(font, msg, this.x + (this.width / 2), (this.y + this.height) - 15, 5592405);
        }

        // Hover border
        if (this.hovered) {
            this.drawGradientRect(this.x, this.y + 1, this.x + 1, (this.y + this.height) - 1, -1982745, -1982745);
            this.drawGradientRect(this.x, this.y, this.x + this.width, this.y + 1, -1982745, -1982745);
            this.drawGradientRect((this.x + this.width) - 1, this.y + 1, this.x + this.width, (this.y + this.height) - 1, -1982745, -1982745);
            this.drawGradientRect(this.x, (this.y + this.height) - 1, this.x + this.width, this.y + this.height, -1982745, -1982745);
        }
    }

    public void renderDescription(Minecraft mc, int mouseX, int mouseY) {
        String str = ModelMetadataPresenter.getLocalizedString(this.packData, "description", this.packData.getDescription());
        if (StringUtils.isBlank(str)) {
            return;
        }
        if (this.hovered) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0f, 0.0f, 4000.0f);
            net.minecraftforge.fml.client.config.GuiUtils.drawHoveringText(
                    Collections.singletonList(str), mouseX, mouseY, mc.displayWidth, mc.displayHeight, -1, mc.fontRenderer);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (super.mousePressed(mc, mouseX, mouseY)) {
            if (this.onPressCallback != null) {
                this.onPressCallback.run();
            }
            return true;
        }
        return false;
    }
}
