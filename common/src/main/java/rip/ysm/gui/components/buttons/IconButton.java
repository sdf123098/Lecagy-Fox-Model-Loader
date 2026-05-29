package rip.ysm.gui.components.buttons;

public final class IconButton {
    public final int x;
    public final int y;
    public final int size;
    public final int u;
    public final int v;
    public final Runnable onPress;
    public final String tooltip;

    public IconButton(int x, int y, int size, int u, int v, Runnable onPress, String tooltip) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.u = u;
        this.v = v;
        this.onPress = onPress;
        this.tooltip = tooltip;
    }

    public boolean contains(double mx, double my) {
        return mx >= x && mx < x + size && my >= y && my < y + size;
    }
}
