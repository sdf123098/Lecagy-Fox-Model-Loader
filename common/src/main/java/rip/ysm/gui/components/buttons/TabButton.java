package rip.ysm.gui.components.buttons;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import rip.ysm.gui.OptionGroup;
import rip.ysm.gui.Widget;

import java.util.function.Consumer;

public class TabButton extends Widget {

    private final OptionGroup group;
    private final Consumer<OptionGroup> onSelect;
    private boolean selected;
    private boolean horizontal;

    public TabButton(int x, int y, int width, int height, OptionGroup group, Consumer<OptionGroup> onSelect) {
        super(x, y, width, height, group.getTitle().getFormattedText());
        this.group = group;
        this.onSelect = onSelect;
    }

    public OptionGroup getGroup() {
        return group;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public void setHorizontal(boolean horizontal) {
        this.horizontal = horizontal;
    }

    public void render(int mouseX, int mouseY) {
        if (!visible) return;
        boolean hovered = isHovered(mouseX, mouseY);
        int bg = selected ? 0x90171717 : (hovered ? 0x900B0B0B : 0x90000000);
        Gui.drawRect(x, y, x + width, y + height, bg);
        if (selected) {
            if (horizontal) Gui.drawRect(x, y, x + width, y + 1, -1);
            else Gui.drawRect(x, y, x + 1, y + height, -1);
        }
        FontRenderer fr = Minecraft.getMinecraft().fontRenderer;
        String text = getMessage();
        int textY = y + (height - 8) / 2;
        if (horizontal) {
            int tw = fr.getStringWidth(text);
            int textX = x + Math.max(6, (width - tw) / 2);
            fr.drawString(text, textX, textY, 0xFFFFFFFF);
        } else {
            fr.drawString(text, x + 10, textY, 0xFFFFFFFF);
        }
    }

    public void onClick() {
        onSelect.accept(group);
    }
}
