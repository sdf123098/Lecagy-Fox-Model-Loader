package com.elfmcys.yesstevemodel.client.gui.button;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FlatColorButton extends GuiButton {

    private static int nextId = 20000;

    private boolean selected;

    private List<String> tooltip;

    private Runnable onPressCallback;

    public FlatColorButton(int x, int y, int width, int height, String text, Runnable onPress) {
        super(nextId++, x, y, width, height, text);
        this.selected = false;
        this.onPressCallback = onPress;
    }

    public FlatColorButton setTooltipText(String translationKey) {
        this.tooltip = Collections.singletonList(I18n.format(translationKey));
        return this;
    }

    public FlatColorButton setTooltipLines(List<String> lines) {
        this.tooltip = lines;
        return this;
    }

    public void renderTooltip(int mouseX, int mouseY) {
        if (this.hovered && this.tooltip != null && !this.tooltip.isEmpty()) {
            Minecraft mc = Minecraft.getMinecraft();
            net.minecraftforge.fml.client.config.GuiUtils.drawHoveringText(
                    this.tooltip, mouseX, mouseY, mc.displayWidth, mc.displayHeight, -1, mc.fontRenderer);
        }
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) return;
        FontRenderer font = mc.fontRenderer;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;

        if (this.selected) {
            this.drawGradientRect(this.x, this.y, this.x + this.width, this.y + this.height, -14774017, -14774017);
        } else {
            this.drawGradientRect(this.x, this.y, this.x + this.width, this.y + this.height, -12369342, -12369342);
        }
        if (this.hovered) {
            this.drawGradientRect(this.x, this.y + 1, this.x + 1, (this.y + this.height) - 1, -790560, -790560);
            this.drawGradientRect(this.x, this.y, this.x + this.width, this.y + 1, -790560, -790560);
            this.drawGradientRect((this.x + this.width) - 1, this.y + 1, this.x + this.width, (this.y + this.height) - 1, -790560, -790560);
            this.drawGradientRect(this.x, (this.y + this.height) - 1, this.x + this.width, this.y + this.height, -790560, -790560);
        }

        int textColor = 15986656;
        String msg = this.displayString;
        int textWidth = font.getStringWidth(msg);
        int textX = this.x + (this.width - textWidth) / 2;
        int textY = this.y + (this.height - 8) / 2;
        font.drawString(msg, textX, textY, textColor);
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

    public void setSelected(boolean selected) {
        this.selected = selected;
    }
}
