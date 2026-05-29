package rip.ysm.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.math.MathHelper;

public class OptionRow<T> extends Widget {
    protected final Option<T> option;

    protected OptionRow(int x, int y, int width, int height, Option<T> option) {
        super(x, y, width, height, option == null ? "" : option.getLabel().getFormattedText());
        this.option = option;
    }

    public Option<T> getOption() {
        return option;
    }

    public void refresh() {
    }

    public void render(int mouseX, int mouseY, float partialTick) {
        if (!visible) return;
        boolean dirty = option != null && option.isDirty();
        boolean hovered = isHovered(mouseX, mouseY);
        int bg = hovered ? 0x90171717 : (dirty ? 0x90060606 : 0x90000000);
        Gui.drawRect(x, y, x + width, y + height, bg);

        String label = getMessage();
        int textColor = dirty ? -1 : 0x90FFFFFF;
        int textY = y + (height - 8) / 2;
        Minecraft.getMinecraft().fontRenderer.drawString(label, x + 8, textY, textColor);

        renderControl(mouseX, mouseY, partialTick);
    }

    protected void renderControl(int mouseX, int mouseY, float partialTick) {
    }

    protected int controlX() {
        return x + width - controlWidth() - 6;
    }

    protected int controlY() {
        return y + (height - controlHeight()) / 2;
    }

    protected int controlWidth() {
        return 90;
    }

    protected int controlHeight() {
        return Math.min(height - 4, 16);
    }

    protected boolean isMouseOverControl(int mx, int my) {
        int cx = controlX();
        int cy = controlY();
        return mx >= cx && mx < cx + controlWidth() && my >= cy && my < cy + controlHeight();
    }

    public boolean isOverlayOpen() {
        return false;
    }

    public void closeOverlay() {
    }

    public void renderOverlay(int mouseX, int mouseY, float partialTick, float scrollDisplay) {
    }

    public boolean overlayMouseClicked(int mouseX, int mouseY, int button, float scrollDisplay) {
        return false;
    }

    public boolean overlayMouseScrolled(int mouseX, int mouseY, int delta, float scrollDisplay) {
        return false;
    }

    public void onClick(int mouseX, int mouseY) {
    }

    public void onDrag(int mouseX, int mouseY, int dx, int dy) {
    }

    public void onRelease(int mouseX, int mouseY) {
    }

    protected static int blendBg(boolean hover, int base) {
        if (!hover) return base;
        int a = (base >>> 24) & 0xFF;
        int r = MathHelper.clamp(((base >> 16) & 0xFF) + 40, 0, 255);
        int gn = MathHelper.clamp(((base >> 8) & 0xFF) + 40, 0, 255);
        int b = MathHelper.clamp((base & 0xFF) + 40, 0, 255);
        return (a << 24) | (r << 16) | (gn << 8) | b;
    }
}
