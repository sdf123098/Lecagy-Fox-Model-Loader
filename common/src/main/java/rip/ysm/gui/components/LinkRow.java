package rip.ysm.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextFormatting;
import rip.ysm.gui.ModernModelInfoScreen;
import rip.ysm.gui.OptionRow;

public final class LinkRow extends OptionRow<Object> {
    private final ModernModelInfoScreen owner;
    private final String label;
    private final String url;

    public LinkRow(ModernModelInfoScreen owner, String label, String url) {
        super(0, 0, 0, 20, null);
        this.owner = owner;
        this.label = label;
        this.url = url;
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTick) {
        if (!visible) return;
        boolean hovered = isHovered(mouseX, mouseY);
        Gui.drawRect(x, y, x + width, y + height, hovered ? 0x90171717 : 0x90000000);
        FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
        String i18nKey = "gui.yes_steve_model.url." + label;
        String translated = I18n.format(i18nKey);
        String nameText = !translated.equals(i18nKey) ? translated : label;
        String nameFormatted = TextFormatting.AQUA + "" + TextFormatting.UNDERLINE + nameText;
        fontRenderer.drawString(nameFormatted, x + 8, y + (height - 8) / 2, -1);
        String urlFormatted = TextFormatting.GRAY + url;
        int urlW = fontRenderer.getStringWidth(urlFormatted);
        int urlX = Math.max(x + 8 + fontRenderer.getStringWidth(nameFormatted) + 12, x + width - urlW - 8);
        fontRenderer.drawString(urlFormatted, urlX, y + (height - 8) / 2, -1);
    }

    @Override
    protected void renderControl(int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void onClick(int mouseX, int mouseY) {
        owner.openUrlWithConfirm(url);
    }
}
