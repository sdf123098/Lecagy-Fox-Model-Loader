package rip.ysm.gui.components.groups;

import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import rip.ysm.gui.OptionGroup;

public class CategoryGroup extends OptionGroup {
    private final String catKey;

    public CategoryGroup(String catKey) {
        super("animation_category." + catKey);
        this.catKey = catKey;
    }

    @Override
    public ITextComponent getTitle() {
        String key = "gui.yes_steve_model.animation.category." + catKey;
        String translated = I18n.format(key);
        if (!translated.equals(key)) return new TextComponentTranslation(key);
        return new TextComponentString(catKey);
    }
}
