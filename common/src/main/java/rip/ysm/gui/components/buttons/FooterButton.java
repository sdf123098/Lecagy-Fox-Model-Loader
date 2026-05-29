package rip.ysm.gui.components.buttons;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import rip.ysm.gui.Widget;

import java.awt.*;

public class FooterButton extends Widget {
    private final Runnable onPress;

    public FooterButton(int x, int y, int width, int height, String label, Runnable onPress) {
        super(x, y, width, height, label);
        this.onPress = onPress;
    }

    public void render(int mouseX, int mouseY) {
        if (!visible) return;
        boolean hovered = isHovered(mouseX, mouseY);
        int bg = !active ? 0x90282828 : (hovered ? new Color(0x90171717, true).getRGB() : 0x90000000);
        Gui.drawRect(x, y, x + width, y + height, bg);
        FontRenderer fr = Minecraft.getMinecraft().fontRenderer;
        int tw = fr.getStringWidth(getMessage());
        int color = active ? 0xFFFFFFFF : 0xFF888888;
        fr.drawString(getMessage(), x + (width - tw) / 2, y + (height - 8) / 2, color);
    }

    public void onClick() {
        if (active) onPress.run();
    }
}
