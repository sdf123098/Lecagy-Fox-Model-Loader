package com.elfmcys.yesstevemodel.client.gui.button;

import com.elfmcys.yesstevemodel.client.gui.ISpecialWidget;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;

@SideOnly(Side.CLIENT)
public class FlatIconButton extends GuiButton implements ISpecialWidget {

    private static int nextId = 21000;

    private final int iconHeight;

    public FlatIconButton(int x, int y, int iconHeight, String text) {
        super(nextId++, x, y, 115, 15, text);
        this.iconHeight = iconHeight;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;

        Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.iconHeight, -280804798);

        String msg = this.displayString;
        if (msg != null && !msg.isEmpty()) {
            FontRenderer font = mc.fontRenderer;
            int textWidth = font.getStringWidth(msg);
            if (textWidth > this.width - 4) {
                // Scrolling text approximation: just draw clipped
                int textX = this.x + 2;
                int textY = this.y + (this.height - 8) / 2;
                font.drawString(msg, textX, textY, 16777215);
            } else {
                int textX = this.x + (this.width - textWidth) / 2;
                int textY = this.y + (this.height - 8) / 2;
                font.drawString(msg, textX, textY, 16777215);
            }
        }
    }
}
