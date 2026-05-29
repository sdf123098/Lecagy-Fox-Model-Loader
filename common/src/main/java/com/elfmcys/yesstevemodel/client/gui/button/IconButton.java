package com.elfmcys.yesstevemodel.client.gui.button;

import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class IconButton extends FlatColorButton {

    private static final ResourceLocation ICON_TEXTURE = new ResourceLocation(YesSteveModel.MOD_ID, "texture/icon.png");

    private final int iconU;

    private final int iconV;

    public IconButton(int x, int y, int width, int height, int iconU, int iconV, Runnable onPress) {
        super(x, y, width, height, "", onPress);
        this.iconU = iconU;
        this.iconV = iconV;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        super.drawButton(mc, mouseX, mouseY, partialTicks);
        if (!this.visible) return;

        mc.getTextureManager().bindTexture(ICON_TEXTURE);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        int iconX = this.x + ((this.width - 16) / 2);
        int iconY = this.y + ((this.height - 16) / 2);
        Gui.drawModalRectWithCustomSizedTexture(iconX, iconY, this.iconU, this.iconV, 16, 16, 256, 256);
    }
}
