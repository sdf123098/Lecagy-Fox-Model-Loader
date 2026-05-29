package rip.ysm.gui.components;

import net.minecraft.client.gui.Gui;
import rip.ysm.gui.Option;
import rip.ysm.gui.OptionRow;

public class BooleanOptionRow extends OptionRow<Boolean> {
    public BooleanOptionRow(int x, int y, int width, int height, Option<Boolean> option) {
        super(x, y, width, height, option);
    }

    @Override
    protected void renderControl(int mouseX, int mouseY, float partialTick) {
        int size = Math.min(controlHeight(), 14);
        int cx = controlX() + controlWidth() - size;
        int cy = controlY() + (controlHeight() - size) / 2;
        boolean value = option.get();
        boolean hover = isMouseOverControl(mouseX, mouseY);

        Gui.drawRect(cx, cy, cx + size, cy + size, blendBg(hover, 0xFF1A1A1A));
        drawOutline(cx, cy, size, size, -1);
        if (value) {
            Gui.drawRect(cx + 3, cy + 3, cx + size - 3, cy + size - 3, -1);
        }
    }

    @Override
    public void onClick(int mouseX, int mouseY) {
        if (isMouseOverControl(mouseX, mouseY)) {
            option.setPending(!option.get());
        }
    }
}
