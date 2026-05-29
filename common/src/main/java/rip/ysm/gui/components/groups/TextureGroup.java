package rip.ysm.gui.components.groups;

import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

public final class TextureGroup extends CategoryGroup {
    public TextureGroup() {
        super("_textures");
    }

    @Override
    public ITextComponent getTitle() {
        String key = "gui.yes_steve_model.animation.category._textures";
        String translated = I18n.format(key);
        if (!translated.equals(key)) return new TextComponentTranslation(key);
        return new TextComponentString("Textures");
    }
}
