package rip.ysm.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;
import rip.ysm.gui.ModernPlayerTextureScreen;
import rip.ysm.gui.OptionRow;

public final class AnimationRow extends OptionRow<Object> {
    public final String animKey;
    private final ModernPlayerTextureScreen owner;

    public AnimationRow(int x, int y, int width, int height, String animKey, ModernPlayerTextureScreen owner) {
        super(x, y, width, height, null);
        this.animKey = animKey;
        this.owner = owner;
        String i18nKey = "gui.yes_steve_model.texture.button." + animKey.replace(':', '.');
        String translated = I18n.format(i18nKey);
        String label = !translated.equals(i18nKey) ? translated : animKey;
        setMessage(label);
    }

    public boolean matches(String lowerSearch) {
        return animKey.toLowerCase().contains(lowerSearch) || getMessage().toLowerCase().contains(lowerSearch);
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTick) {
        if (!visible) return;
        boolean selected = animKey.equals(owner.currentAnimation());
        int bg = selected ? 0x90333333 : (isHovered(mouseX, mouseY) ? 0x90171717 : 0x90000000);
        Gui.drawRect(x, y, x + width, y + height, bg);
        if (selected) Gui.drawRect(x, y, x + 2, y + height, -1);
        FontRenderer fr = Minecraft.getMinecraft().fontRenderer;
        int textY = y + (height - 8) / 2;
        fr.drawString(getMessage(), x + 8, textY, -1);
    }

    @Override
    protected void renderControl(int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void onClick(int mouseX, int mouseY) {
        owner.selectAnimation(animKey);
    }
}
