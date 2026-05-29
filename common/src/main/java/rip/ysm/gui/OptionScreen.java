package rip.ysm.gui;

import com.elfmcys.yesstevemodel.config.GeneralConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import rip.ysm.gui.components.buttons.FooterButton;
import rip.ysm.gui.components.buttons.TabButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class OptionScreen extends GuiScreen {
    protected final GuiScreen parentScreen;
    protected final String title;
    protected final List<OptionGroup> groups = new ArrayList<>();
    protected final List<TabButton> tabButtons = new ArrayList<>();
    protected final List<OptionRow<?>> activeRows = new ArrayList<>();
    protected OptionGroup activeGroup;
    protected OptionRow<?> hoveredRow;

    protected int panelLeft;
    protected int panelTop;
    protected int panelRight;
    protected int panelBottom;

    protected int tabAreaLeft;
    protected int tabAreaTop;
    protected int tabAreaRight;
    protected int tabAreaBottom;

    protected int rowAreaLeft;
    protected int rowAreaTop;
    protected int rowAreaRight;
    protected int rowAreaBottom;

    protected int rowScrollOffset;
    protected float rowScrollDisplay;
    protected int maxRowScroll;
    protected int rowContentHeight;

    protected int tabScrollOffset;
    protected float tabScrollDisplay;
    protected int maxTabScroll;
    private int tabContentHeight;
    private int tabContentWidth;

    protected boolean compactTabs;

    private long lastFrameNanos;

    private boolean draggingRowScrollbar;
    private boolean draggingTabScrollbar;

    private OptionRow<?> draggedRow;
    private int lastDragX;
    private int lastDragY;

    protected FooterButton applyBtn;
    protected FooterButton undoBtn;
    protected FooterButton saveBtn;
    protected FooterButton cancelBtn;

    private static final Map<Class<? extends OptionScreen>, String> lastSelectedGroup = new HashMap<>();

    public OptionScreen(ITextComponent title, GuiScreen parent) {
        super();
        this.title = title.getFormattedText();
        this.parentScreen = parent;
    }

    protected abstract void registerGroups();

    @Override
    public void initGui() {
        groups.clear();
        tabButtons.clear();
        activeRows.clear();
        registerGroups();

        int totalWidth = computePanelWidth();
        int totalHeight = computePanelHeight();
        panelLeft = (this.width - totalWidth) / 2;
        panelTop = (this.height - totalHeight) / 2;
        panelRight = panelLeft + totalWidth;
        panelBottom = panelTop + totalHeight;

        compactTabs = shouldUseCompactTabs();
        boolean tabs = showTabs();

        if (!tabs) {
            tabAreaLeft = panelLeft;
            tabAreaRight = panelLeft;
            tabAreaTop = panelTop + 6 + 18;
            tabAreaBottom = tabAreaTop;

            rowAreaLeft = panelLeft;
            rowAreaTop = panelTop + 6 + 18;
            rowAreaRight = computeRowAreaRight();
            rowAreaBottom = panelBottom - 60;
        } else if (compactTabs) {
            tabAreaLeft = panelLeft;
            tabAreaRight = panelRight;
            tabAreaTop = panelTop + 6 + 18;
            tabAreaBottom = tabAreaTop + 22;

            rowAreaLeft = panelLeft;
            rowAreaTop = tabAreaBottom + 4;
            rowAreaRight = computeRowAreaRight();
            rowAreaBottom = panelBottom - 60;
        } else {
            tabAreaLeft = panelLeft;
            tabAreaTop = panelTop + 6 + 18;
            tabAreaRight = panelLeft + 110;
            tabAreaBottom = panelBottom - 60;

            rowAreaLeft = panelLeft + 110 + 6;
            rowAreaTop = panelTop + 6 + 18;
            rowAreaRight = computeRowAreaRight();
            rowAreaBottom = panelBottom - 60;
        }

        tabContentHeight = 0;
        tabContentWidth = 0;
        if (tabs && compactTabs) {
            int tabX = tabAreaLeft;
            for (OptionGroup g : groups) {
                int textW = this.fontRenderer.getStringWidth(g.getTitle().getFormattedText());
                int w = MathHelper.clamp(textW + 16, 60, 140);
                TabButton tb = new TabButton(tabX, tabAreaTop, w, 22, g, this::selectGroup);
                tb.setHorizontal(true);
                tabButtons.add(tb);
                tabX += w + 2;
            }
            tabContentWidth = tabX - tabAreaLeft;
            maxTabScroll = Math.max(0, tabContentWidth - (tabAreaRight - tabAreaLeft));
        } else if (tabs) {
            int tabY = tabAreaTop;
            for (OptionGroup g : groups) {
                TabButton tb = new TabButton(tabAreaLeft, tabY, 110, 22, g, this::selectGroup);
                tabButtons.add(tb);
                tabY += 22;
            }
            tabContentHeight = tabY - tabAreaTop;
            maxTabScroll = Math.max(0, tabContentHeight - (tabAreaBottom - tabAreaTop));
        }
        tabScrollOffset = 0;
        tabScrollDisplay = 0;

        int footerY = panelBottom - 56;
        int btnW = 70;
        int btnH = 20;
        int gap = 4;
        cancelBtn = new FooterButton(panelRight - btnW, footerY, btnW, btnH, new TextComponentTranslation("gui.yes_steve_model.config.cancel").getFormattedText(), this::onCancel);
        saveBtn = new FooterButton(cancelBtn.getX() - btnW - gap, footerY, btnW, btnH, new TextComponentTranslation("gui.yes_steve_model.config.save").getFormattedText(), this::onSave);
        applyBtn = new FooterButton(saveBtn.getX() - btnW - gap, footerY, btnW, btnH, new TextComponentTranslation("gui.yes_steve_model.config.apply").getFormattedText(), this::onApply);
        undoBtn = new FooterButton(panelLeft, footerY, btnW, btnH, new TextComponentTranslation("gui.yes_steve_model.config.undo").getFormattedText(), this::onUndo);

        if (!groups.isEmpty()) {
            OptionGroup toSelect = groups.get(0);
            String stored = lastSelectedGroup.get(getClass());
            if (stored != null) {
                for (OptionGroup candidate : groups) {
                    if (stored.equals(candidate.getTranslationKey())) {
                        toSelect = candidate;
                        break;
                    }
                }
            }
            selectGroup(toSelect);
        }
    }

    protected int computePanelWidth() {
        return Math.min(this.width - 40, 540);
    }

    protected int computePanelHeight() {
        return Math.min(this.height - 40, 320);
    }

    protected int computeRowAreaRight() {
        return panelRight;
    }

    protected boolean shouldUseCompactTabs() {
        return this.width < 500;
    }

    protected boolean showTabs() {
        return true;
    }

    protected void selectGroup(OptionGroup group) {
        if (activeGroup == group && !activeRows.isEmpty()) return;
        for (OptionRow<?> r : activeRows) r.closeOverlay();
        activeRows.clear();
        activeGroup = group;
        lastSelectedGroup.put(getClass(), group.getTranslationKey());
        int selectedIndex = -1;
        for (int i = 0; i < tabButtons.size(); i++) {
            TabButton tb = tabButtons.get(i);
            tb.setSelected(tb.getGroup() == group);
            if (tb.getGroup() == group) selectedIndex = i;
        }
        if (selectedIndex >= 0 && maxTabScroll > 0) {
            TabButton sel = tabButtons.get(selectedIndex);
            if (compactTabs) {
                int btnLeft = sel.getX() - tabAreaLeft;
                int btnRight = btnLeft + sel.getWidth();
                int viewW = tabAreaRight - tabAreaLeft;
                if (btnLeft < tabScrollOffset) tabScrollOffset = btnLeft;
                else if (btnRight > tabScrollOffset + viewW) tabScrollOffset = btnRight - viewW;
            } else {
                int btnTop = selectedIndex * 22;
                int btnBot = btnTop + 22;
                int viewH = tabAreaBottom - tabAreaTop;
                if (btnTop < tabScrollOffset) tabScrollOffset = btnTop;
                else if (btnBot > tabScrollOffset + viewH) tabScrollOffset = btnBot - viewH;
            }
            tabScrollOffset = MathHelper.clamp(tabScrollOffset, 0, maxTabScroll);
        }

        int rowY = rowAreaTop;
        int rowW = rowAreaRight - rowAreaLeft;
        for (OptionRow<?> template : group.getRows()) {
            template.setX(rowAreaLeft);
            template.setY(rowY);
            template.setWidth(rowW);
            activeRows.add(template);
            rowY += template.getHeight() + 2;
        }
        rowContentHeight = rowY - rowAreaTop;
        maxRowScroll = Math.max(0, rowContentHeight - (rowAreaBottom - rowAreaTop));
        rowScrollOffset = Math.min(rowScrollOffset, maxRowScroll);
        rowScrollDisplay = Math.min(rowScrollDisplay, maxRowScroll);
    }

    protected boolean anyDirty() {
        for (OptionGroup g : groups) if (g.isDirty()) return true;
        return false;
    }

    protected void onApply() {
        for (OptionGroup g : groups) g.apply();
    }

    protected void onSave() {
        onApply();
        Minecraft.getMinecraft().displayGuiScreen(parentScreen);
    }

    protected void onCancel() {
        for (OptionGroup g : groups) g.undo();
        Minecraft.getMinecraft().displayGuiScreen(parentScreen);
    }

    protected void onUndo() {
        if (activeGroup != null) activeGroup.undo();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        drawDefaultBackground();

        renderPanelBackdrop();

        Gui.drawRect(panelLeft, panelTop, panelRight, panelTop + 18, 0x90000000);
        this.fontRenderer.drawString(this.title, panelLeft + 6, panelTop + 5, 0xFFFFFFFF);

        long now = System.nanoTime();
        if (lastFrameNanos == 0L) lastFrameNanos = now;
        float dt = Math.min(0.1f, (now - lastFrameNanos) / 1.0e9f);
        lastFrameNanos = now;
        float lerp = 1.0f - (float) Math.exp(-dt * 18.0f);
        rowScrollDisplay += (rowScrollOffset - rowScrollDisplay) * lerp;
        if (Math.abs(rowScrollOffset - rowScrollDisplay) < 0.5f) rowScrollDisplay = rowScrollOffset;
        tabScrollDisplay += (tabScrollOffset - tabScrollDisplay) * lerp;
        if (Math.abs(tabScrollOffset - tabScrollDisplay) < 0.5f) tabScrollDisplay = tabScrollOffset;

        int descY = panelBottom - 32;

        boolean inRowArea = mouseX >= rowAreaLeft && mouseX < rowAreaRight && mouseY >= rowAreaTop && mouseY < rowAreaBottom;
        int adjMouseY = inRowArea ? mouseY + Math.round(rowScrollDisplay) : Integer.MIN_VALUE;

        hoveredRow = null;
        if (inRowArea) {
            for (OptionRow<?> row : activeRows) {
                if (mouseX >= row.getX() && mouseX < row.getX() + row.getWidth() && adjMouseY >= row.getY() && adjMouseY < row.getY() + row.getHeight()) {
                    hoveredRow = row;
                    break;
                }
            }
        }

        boolean dirty = anyDirty();
        applyBtn.active = dirty;
        undoBtn.active = activeGroup != null && activeGroup.isDirty();

        // Render footer buttons
        undoBtn.render(mouseX, mouseY);
        applyBtn.render(mouseX, mouseY);
        saveBtn.render(mouseX, mouseY);
        cancelBtn.render(mouseX, mouseY);

        if (!tabButtons.isEmpty()) {
            boolean inTabArea = mouseX >= tabAreaLeft && mouseX < tabAreaRight && mouseY >= tabAreaTop && mouseY < tabAreaBottom;
            int adjTabMouseX = mouseX;
            int adjTabMouseY = mouseY;
            if (compactTabs) {
                adjTabMouseX = inTabArea ? mouseX + Math.round(tabScrollDisplay) : Integer.MIN_VALUE;
            } else {
                adjTabMouseY = inTabArea ? mouseY + Math.round(tabScrollDisplay) : Integer.MIN_VALUE;
            }
            enableScissor(tabAreaLeft, tabAreaTop, tabAreaRight, tabAreaBottom);
            net.minecraft.client.renderer.GlStateManager.pushMatrix();
            if (compactTabs) net.minecraft.client.renderer.GlStateManager.translate(-tabScrollDisplay, 0, 0);
            else net.minecraft.client.renderer.GlStateManager.translate(0, -tabScrollDisplay, 0);
            for (TabButton tb : tabButtons) {
                tb.render(adjTabMouseX, adjTabMouseY);
            }
            net.minecraft.client.renderer.GlStateManager.popMatrix();
            disableScissor();
            if (maxTabScroll > 0) renderTabScrollbar();
        }

        enableScissor(rowAreaLeft, rowAreaTop, rowAreaRight, rowAreaBottom);
        net.minecraft.client.renderer.GlStateManager.pushMatrix();
        net.minecraft.client.renderer.GlStateManager.translate(0, -rowScrollDisplay, 0);
        for (OptionRow<?> row : activeRows) {
            row.render(mouseX, adjMouseY, partialTick);
        }
        net.minecraft.client.renderer.GlStateManager.popMatrix();
        disableScissor();
        if (maxRowScroll > 0) renderRowScrollbar();

        renderDescription(descY);

        renderExtras(mouseX, mouseY, partialTick);

        for (OptionRow<?> row : activeRows) {
            if (row.isOverlayOpen()) {
                row.renderOverlay(mouseX, mouseY, partialTick, rowScrollDisplay);
            }
        }
    }

    protected void renderExtras(int mouseX, int mouseY, float partialTick) {
    }

    protected void collectBlurRegions(List<int[]> out) {
        // Blur is not available in 1.12.2
    }

    private void renderPanelBackdrop() {
        // Blur is not available in 1.12.2
    }

    private void renderRowScrollbar() {
        int trackX = rowAreaRight - 1;
        int trackTop = rowAreaTop + 1;
        int trackBot = rowAreaBottom - 1;
        int trackH = trackBot - trackTop;
        int areaH = rowAreaBottom - rowAreaTop;
        int thumbH = Math.max(16, trackH * areaH / Math.max(1, rowContentHeight));
        int thumbY = trackTop + (int) ((trackH - thumbH) * rowScrollDisplay / Math.max(1, maxRowScroll));
        Gui.drawRect(trackX, thumbY, trackX + 1, thumbY + thumbH, draggingRowScrollbar ? 0xFFFFFFFF : 0xFFAAAAAA);
    }

    private void renderTabScrollbar() {
        if (compactTabs) {
            int trackY = tabAreaBottom - 1;
            int trackLeft = tabAreaLeft + 1;
            int trackRight = tabAreaRight - 1;
            int trackW = trackRight - trackLeft;
            int areaW = tabAreaRight - tabAreaLeft;
            int thumbW = Math.max(16, trackW * areaW / Math.max(1, tabContentWidth));
            int thumbX = trackLeft + (int) ((trackW - thumbW) * tabScrollDisplay / Math.max(1, maxTabScroll));
            Gui.drawRect(thumbX, trackY, thumbX + thumbW, trackY + 1, draggingTabScrollbar ? 0xFFFFFFFF : 0xFFAAAAAA);
            return;
        }
        int trackX = tabAreaRight - 1;
        int trackTop = tabAreaTop + 1;
        int trackBot = tabAreaBottom - 1;
        int trackH = trackBot - trackTop;
        int areaH = tabAreaBottom - tabAreaTop;
        int thumbH = Math.max(16, trackH * areaH / Math.max(1, tabContentHeight));
        int thumbY = trackTop + (int) ((trackH - thumbH) * tabScrollDisplay / Math.max(1, maxTabScroll));
        Gui.drawRect(trackX, thumbY, trackX + 1, thumbY + thumbH, draggingTabScrollbar ? 0xFFFFFFFF : 0xFFAAAAAA);
    }

    protected void renderDescription(int descY) {
        if (hoveredRow == null || hoveredRow.getOption() == null) return;
        Gui.drawRect(panelLeft, descY, panelRight, descY + 28, 0x80000000);
        Option<?> opt = hoveredRow.getOption();
        String title = opt.getLabel().getFormattedText();
        this.fontRenderer.drawString(title, panelLeft + 6, descY + 4, -1);

        String desc = opt.getDescription().getFormattedText();
        int maxWidth = panelRight - panelLeft - 6 * 2;
        List<String> lines = this.fontRenderer.listFormattedStringToWidth(desc, maxWidth);
        int lineY = descY + 16;
        int max = Math.min(lines.size(), (28 - 16) / 10);
        for (int i = 0; i < max; i++) {
            this.fontRenderer.drawString(lines.get(i), panelLeft + 6, lineY, 0xFFCCCCCC);
            lineY += 10;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws java.io.IOException {
        // Check overlays first
        for (OptionRow<?> row : activeRows) {
            if (row.isOverlayOpen() && row.overlayMouseClicked(mouseX, mouseY, button, rowScrollDisplay)) {
                return;
            }
        }
        for (OptionRow<?> row : activeRows) {
            if (row.isOverlayOpen()) row.closeOverlay();
        }

        // Footer buttons
        if (undoBtn.visible && undoBtn.active && undoBtn.isMouseOver(mouseX, mouseY)) {
            undoBtn.onClick();
            return;
        }
        if (applyBtn.visible && applyBtn.active && applyBtn.isMouseOver(mouseX, mouseY)) {
            applyBtn.onClick();
            return;
        }
        if (saveBtn.visible && saveBtn.active && saveBtn.isMouseOver(mouseX, mouseY)) {
            saveBtn.onClick();
            return;
        }
        if (cancelBtn.visible && cancelBtn.active && cancelBtn.isMouseOver(mouseX, mouseY)) {
            cancelBtn.onClick();
            return;
        }

        if (maxRowScroll > 0 && isOnRowScrollbar(mouseX, mouseY)) {
            draggingRowScrollbar = true;
            updateRowScrollFromMouse(mouseY);
            return;
        }
        if (maxTabScroll > 0 && isOnTabScrollbar(mouseX, mouseY)) {
            draggingTabScrollbar = true;
            updateTabScrollFromMouse(mouseX, mouseY);
            return;
        }
        if (mouseX >= tabAreaLeft && mouseX < tabAreaRight && mouseY >= tabAreaTop && mouseY < tabAreaBottom) {
            int adjX = compactTabs ? mouseX + Math.round(tabScrollDisplay) : mouseX;
            int adjY = compactTabs ? mouseY : mouseY + Math.round(tabScrollDisplay);
            for (TabButton tb : tabButtons) {
                if (tb.isMouseOver(adjX, adjY)) {
                    tb.onClick();
                    return;
                }
            }
            return;
        }
        if (mouseX >= rowAreaLeft && mouseX < rowAreaRight && mouseY >= rowAreaTop && mouseY < rowAreaBottom) {
            int adjY = mouseY + Math.round(rowScrollDisplay);
            for (OptionRow<?> row : activeRows) {
                if (row.isHovered(mouseX, adjY)) {
                    row.onClick(mouseX, adjY);
                    draggedRow = row;
                    lastDragX = mouseX;
                    lastDragY = adjY;
                    return;
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (draggingRowScrollbar) {
            updateRowScrollFromMouse(mouseY);
            return;
        }
        if (draggingTabScrollbar) {
            updateTabScrollFromMouse(mouseX, mouseY);
            return;
        }
        if (draggedRow != null) {
            int adjY = mouseY + Math.round(rowScrollDisplay);
            int dx = mouseX - lastDragX;
            int dy = adjY - lastDragY;
            draggedRow.onDrag(mouseX, adjY, dx, dy);
            lastDragX = mouseX;
            lastDragY = adjY;
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (draggingRowScrollbar) {
            draggingRowScrollbar = false;
            return;
        }
        if (draggingTabScrollbar) {
            draggingTabScrollbar = false;
            return;
        }
        if (draggedRow != null) {
            int adjY = mouseY + Math.round(rowScrollDisplay);
            draggedRow.onRelease(mouseX, adjY);
            draggedRow = null;
        }
    }

    @Override
    public void handleMouseInput() throws java.io.IOException {
        super.handleMouseInput();
        int mouseX = Mouse.getEventX() * this.width / this.mc.displayWidth;
        int mouseY = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
        int scrollDelta = Mouse.getDWheel();

        if (scrollDelta == 0) return;

        // Check overlays first
        for (OptionRow<?> row : activeRows) {
            if (row.isOverlayOpen() && row.overlayMouseScrolled(mouseX, mouseY, scrollDelta > 0 ? 1 : -1, rowScrollDisplay)) {
                return;
            }
        }

        if (mouseX >= tabAreaLeft && mouseX < tabAreaRight && mouseY >= tabAreaTop && mouseY < tabAreaBottom) {
            tabScrollOffset = MathHelper.clamp((int) (tabScrollOffset - (scrollDelta > 0 ? 20 : -20)), 0, maxTabScroll);
            return;
        }
        if (mouseX >= rowAreaLeft && mouseX < rowAreaRight && mouseY >= rowAreaTop && mouseY < rowAreaBottom) {
            rowScrollOffset = MathHelper.clamp((int) (rowScrollOffset - (scrollDelta > 0 ? 20 : -20)), 0, maxRowScroll);
        }
    }

    private boolean isOnRowScrollbar(int mouseX, int mouseY) {
        int trackX = rowAreaRight - 4;
        return mouseX >= trackX && mouseX < trackX + 3 && mouseY >= rowAreaTop && mouseY < rowAreaBottom;
    }

    private boolean isOnTabScrollbar(int mouseX, int mouseY) {
        if (compactTabs) {
            int trackY = tabAreaBottom - 4;
            return mouseY >= trackY && mouseY < trackY + 3 && mouseX >= tabAreaLeft && mouseX < tabAreaRight;
        }
        int trackX = tabAreaRight - 4;
        return mouseX >= trackX && mouseX < trackX + 3 && mouseY >= tabAreaTop && mouseY < tabAreaBottom;
    }

    private void updateRowScrollFromMouse(int mouseY) {
        int trackTop = rowAreaTop + 1;
        int trackBot = rowAreaBottom - 1;
        float t = MathHelper.clamp((float)(mouseY - trackTop) / Math.max(1, trackBot - trackTop), 0.0f, 1.0f);
        rowScrollOffset = (int) (t * maxRowScroll);
    }

    private void updateTabScrollFromMouse(int mouseX, int mouseY) {
        if (compactTabs) {
            int trackLeft = tabAreaLeft + 1;
            int trackRight = tabAreaRight - 1;
            float t = MathHelper.clamp((float)(mouseX - trackLeft) / Math.max(1, trackRight - trackLeft), 0.0f, 1.0f);
            tabScrollOffset = (int) (t * maxTabScroll);
            return;
        }
        int trackTop = tabAreaTop + 1;
        int trackBot = tabAreaBottom - 1;
        float t = MathHelper.clamp((float)(mouseY - trackTop) / Math.max(1, trackBot - trackTop), 0.0f, 1.0f);
        tabScrollOffset = (int) (t * maxTabScroll);
    }

    protected void enableScissor(int x1, int y1, int x2, int y2) {
        Minecraft mc = Minecraft.getMinecraft();
        int scaleFactor = 1;
        int guiScale = mc.gameSettings.guiScale;
        if (guiScale == 0) guiScale = 1000;
        while (scaleFactor < guiScale && mc.displayWidth / (scaleFactor + 1) >= 320 && mc.displayHeight / (scaleFactor + 1) >= 240) {
            scaleFactor++;
        }
        int fbX = x1 * scaleFactor;
        int fbY = mc.displayHeight - y2 * scaleFactor;
        int fbW = (x2 - x1) * scaleFactor;
        int fbH = (y2 - y1) * scaleFactor;
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(fbX, fbY, fbW, fbH);
    }

    protected void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws java.io.IOException {
        if (keyCode == 1) { // ESC
            onCancel();
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
