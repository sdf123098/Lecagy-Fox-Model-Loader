package rip.ysm.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.text.TextFormatting;
import rip.ysm.gui.OptionRow;

public final class HeaderRow extends OptionRow<Object> {
    private final String text;

    public HeaderRow(String text) {
        super(0, 0, 0, 22, null);
        this.text = text;
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTick) {
        if (!visible) return;
        Gui.drawRect(x, y, x + width, y + height, 0x90000000);
        FontRenderer fr = Minecraft.getMinecraft().fontRenderer;
        String formatted = TextFormatting.GOLD + "" + TextFormatting.BOLD + text;
        fr.drawString(formatted, x + 8, y + (height - 8) / 2, -1);
    }

    @Override
    protected void renderControl(int mouseX, int mouseY, float partialTick) {
    }
}
