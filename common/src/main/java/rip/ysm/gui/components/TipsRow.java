package rip.ysm.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import rip.ysm.gui.OptionRow;

import java.util.List;

public final class TipsRow extends OptionRow<Object> {
    private final String text;
    private List<String> cachedLines;
    private int cachedWidth = -1;

    public TipsRow(String text) {
        super(0, 0, 0, 0, null);
        this.text = text;
    }

    private void recomputeLines() {
        if (cachedWidth == width && cachedLines != null) return;
        FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
        cachedLines = fontRenderer.listFormattedStringToWidth(text, Math.max(20, width - 16));
        cachedWidth = width;
        this.height = Math.max(18, cachedLines.size() * 10 + 8);
    }

    @Override
    public void setWidth(int w) {
        super.setWidth(w);
        cachedLines = null;
        cachedWidth = -1;
        recomputeLines();
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTick) {
        if (!visible) return;
        recomputeLines();
        Gui.drawRect(x, y, x + width, y + height, 0x90000000);
        FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
        int lineY = y + 4;
        for (String line : cachedLines) {
            fontRenderer.drawString(line, x + 8, lineY, 0xFFEEEEEE);
            lineY += 10;
        }
    }

    @Override
    protected void renderControl(int mouseX, int mouseY, float partialTick) {
    }
}
