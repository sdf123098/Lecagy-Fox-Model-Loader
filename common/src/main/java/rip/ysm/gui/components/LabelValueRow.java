package rip.ysm.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.text.TextFormatting;
import rip.ysm.gui.OptionRow;

public final class LabelValueRow extends OptionRow<Object> {
    private final String labelKey;
    private final String value;

    public LabelValueRow(String labelKey, String value) {
        super(0, 0, 0, 18, null);
        this.labelKey = labelKey;
        this.value = value;
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTick) {
        if (!visible) return;
        Gui.drawRect(x, y, x + width, y + height, 0x90000000);
        FontRenderer fr = Minecraft.getMinecraft().fontRenderer;
        String label = TextFormatting.AQUA + net.minecraft.client.resources.I18n.format(labelKey);
        fr.drawString(label, x + 8, y + (height - 8) / 2, -1);
        int labelW = fr.getStringWidth(label);
        fr.drawString(value, x + 8 + labelW + 6, y + (height - 8) / 2, 0xFFCCCCCC);
    }

    @Override
    protected void renderControl(int mouseX, int mouseY, float partialTick) {
    }
}
