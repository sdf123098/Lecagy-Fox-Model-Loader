package rip.ysm.gui;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.entity.PlayerPreviewEntity;
import com.elfmcys.yesstevemodel.client.gui.PlayerModelScreen;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.client.renderer.ModelPreviewRenderer;
import com.elfmcys.yesstevemodel.client.renderer.RendererManager;
import com.elfmcys.yesstevemodel.geckolib3.core.builder.Animation;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.util.data.OrderedStringMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import org.lwjgl.opengl.GL11;
import rip.ysm.gui.components.AnimationRow;
import rip.ysm.gui.components.TextureGrid;
import rip.ysm.gui.components.buttons.FooterButton;
import rip.ysm.gui.components.buttons.IconButton;
import rip.ysm.gui.components.buttons.TabButton;
import rip.ysm.gui.components.groups.CategoryGroup;
import rip.ysm.gui.components.groups.TextureGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModernPlayerTextureScreen extends OptionScreen {

    private static final ResourceLocation ICON_TEXTURE = new ResourceLocation(YesSteveModel.MOD_ID, "texture/icon.png");
    private static final List<String> CATEGORY_ORDER = Arrays.asList("_textures", "main", "extra", "arm", "fp_arm", "tac", "carryon", "parcool", "swem", "slashblade", "tlm", "immersive_melodies", "irons_spell_books", "arrow");

    public final ModelAssembly renderContext;
    public final String modelId;
    public final OrderedStringMap<String, ? extends AbstractTexture> textureMap;
    private final PlayerPreviewEntity modelHolder;
    private final List<IconButton> icons = new ArrayList<>();
    private IconButton hoveredIcon;
    private GuiTextField searchBox;
    private String currentAnimation = StringPool.EMPTY;

    private int previewLeft, previewTop, previewRight, previewBottom;

    private float yaw = 165.0f;
    private float pitch = -5.0f;
    private float zoom = 80.0f;
    private float offsetX = 0.0f;
    private float offsetY = -60.0f;
    private boolean showGround = true;

    private boolean draggingPreview;
    private int draggingButton = -1;
    private int lastMouseX;
    private int lastMouseY;

    public ModernPlayerTextureScreen(PlayerModelScreen parent, String modelId, ModelAssembly modelAssembly) {
        super(new TextComponentTranslation("gui.yes_steve_model.texture_screen.title"), parent);
        this.renderContext = modelAssembly;
        this.modelId = modelId;
        this.textureMap = modelAssembly.getAnimationBundle().getTextures();
        this.modelHolder = new PlayerPreviewEntity();
    }

    @Override
    protected int computePanelWidth() {
        return Math.min(this.width - 40, 780);
    }

    @Override
    protected int computePanelHeight() {
        return Math.min(this.height - 40, 380);
    }

    @Override
    protected boolean shouldUseCompactTabs() {
        return this.width < 640;
    }

    @Override
    protected int computeRowAreaRight() {
        return panelRight - previewWidth() - 6;
    }

    private int previewWidth() {
        return compactTabs ? 200 : 280;
    }

    @Override
    protected void registerGroups() {
        if (!textureMap.isEmpty()) {
            TextureGroup tg = new TextureGroup();
            tg.add(new TextureGrid(this));
            groups.add(tg);
        }
        Object2ReferenceMap<String, Animation> mainAnims = renderContext.getAnimationBundle().getMainAnimations();
        Map<String, List<String>> buckets = new LinkedHashMap<>();
        for (Map.Entry<String, Animation> e : mainAnims.entrySet()) {
            String name = e.getKey();
            if (name.startsWith("——")) continue;
            String key = e.getValue().sourceKey;
            if (key == null) key = "misc";
            buckets.computeIfAbsent(key, k -> new ArrayList<>()).add(name);
        }
        List<String> sortedCats = new ArrayList<>(buckets.keySet());
        sortedCats.sort((a, b) -> {
            int ia = CATEGORY_ORDER.indexOf(a);
            int ib = CATEGORY_ORDER.indexOf(b);
            if (ia < 0) ia = Integer.MAX_VALUE;
            if (ib < 0) ib = Integer.MAX_VALUE;
            if (ia != ib) return Integer.compare(ia, ib);
            return a.compareTo(b);
        });
        for (String cat : sortedCats) {
            CategoryGroup g = new CategoryGroup(cat);
            for (String name : buckets.get(cat)) {
                g.add(new AnimationRow(0, 0, 0, 18, name, this));
            }
            groups.add(g);
        }
    }

    @Override
    public void initGui() {
        super.initGui();
        applyBtn.visible = false;
        undoBtn.visible = false;
        cancelBtn.visible = false;
        applyBtn.active = false;
        undoBtn.active = false;
        saveBtn.setMessage(new TextComponentTranslation("gui.yes_steve_model.config.done").getFormattedText());
        saveBtn.setX(panelRight - saveBtn.getWidth());

        previewLeft = panelRight - previewWidth();
        previewTop = rowAreaTop;
        previewRight = panelRight;
        previewBottom = panelBottom - 60;

        icons.clear();
        int iconY = panelTop;
        int iconX = panelRight - 18;
        icons.add(new IconButton(iconX, iconY, 18, 64, 16, () -> this.currentAnimation = "idle", new TextComponentTranslation("gui.yes_steve_model.model.stop").getFormattedText()));
        iconX -= 20;
        icons.add(new IconButton(iconX, iconY, 18, 48, 16, this::resetView, new TextComponentTranslation("gui.yes_steve_model.model.reset").getFormattedText()));
        iconX -= 20;
        icons.add(new IconButton(iconX, iconY, 18, 64, 0, () -> this.showGround = !this.showGround, new TextComponentTranslation("gui.yes_steve_model.model.ground").getFormattedText()));

        int searchW = MathHelper.clamp(panelRight - panelLeft - 3 * 18 - 2 * 2 - 200, 80, 140);
        int searchX = iconX - 2 - searchW;
        String oldQuery = searchBox != null ? searchBox.getText() : "";
        searchBox = new GuiTextField(0, this.fontRenderer, searchX, iconY, searchW, 18);
        searchBox.setTextColor(0xFFFFFF);
        searchBox.setMaxStringLength(64);
        searchBox.setText(oldQuery);
    }

    @Override
    protected void selectGroup(OptionGroup group) {
        super.selectGroup(group);
        applySearchFilter();
    }

    private void applySearchFilter() {
        if (activeGroup == null) return;
        String s = searchBox != null ? searchBox.getText().toLowerCase().trim() : "";
        for (OptionRow<?> r : activeRows) r.closeOverlay();
        activeRows.clear();
        int rowY = rowAreaTop;
        int rowW = rowAreaRight - rowAreaLeft;
        for (OptionRow<?> template : activeGroup.getRows()) {
            if (!s.isEmpty() && template instanceof AnimationRow && !((AnimationRow) template).matches(s)) continue;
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

    private void resetView() {
        offsetX = 0.0f;
        offsetY = -60.0f;
        zoom = 80.0f;
        yaw = 165.0f;
        pitch = -5.0f;
    }

    public void selectAnimation(String name) {
        this.currentAnimation = name;
        if (!modelHolder.getAnimationStateMachine().isCurrentAnimation(name)) {
            modelHolder.getAnimationStateMachine().setCurrentAnimation(name);
        }
    }

    public String currentAnimation() {
        return currentAnimation;
    }

    @Override
    public void onGuiClosed() {
        // No-op
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws java.io.IOException {
        if (searchBox != null && searchBox.isFocused()) {
            searchBox.textboxKeyTyped(typedChar, keyCode);
            applySearchFilter();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        hoveredIcon = null;
        for (IconButton btn : icons) {
            if (btn.contains(mouseX, mouseY)) {
                hoveredIcon = btn;
                break;
            }
        }
        super.drawScreen(mouseX, mouseY, partialTick);
        for (IconButton btn : icons) drawIcon(btn);

        // Render search box
        if (searchBox != null) {
            searchBox.drawTextBox();
        }
    }

    private void drawIcon(IconButton btn) {
        boolean hover = btn == hoveredIcon;
        int bg = hover ? 0x90171717 : 0x90000000;
        Gui.drawRect(btn.x, btn.y, btn.x + btn.size, btn.y + btn.size, bg);
        int ix = btn.x + (btn.size - 16) / 2;
        int iy = btn.y + (btn.size - 16) / 2;
        Minecraft.getMinecraft().getTextureManager().bindTexture(ICON_TEXTURE);
        net.minecraft.client.gui.Gui.drawScaledCustomSizeModalRect(ix, iy, btn.u, btn.v, 16, 16, 16, 16, 256, 256);
    }

    @Override
    protected void collectBlurRegions(List<int[]> out) {
        // Blur is not available in 1.12.2
    }

    @Override
    protected void renderExtras(int mouseX, int mouseY, float partialTick) {
        Gui.drawRect(previewLeft, previewTop, previewRight, previewBottom, 0x66000000);
        renderPreview(partialTick);
    }

    @Override
    protected void renderDescription(int descY) {
        if (hoveredIcon != null) {
            Gui.drawRect(panelLeft, descY, panelRight, descY + 28, 0x80000000);
            this.fontRenderer.drawString(hoveredIcon.tooltip, panelLeft + 6, descY + 10, -1);
            return;
        }
        if (hoveredRow instanceof AnimationRow) {
            AnimationRow row = (AnimationRow) hoveredRow;
            Gui.drawRect(panelLeft, descY, panelRight, descY + 28, 0x80000000);
            this.fontRenderer.drawString(row.getMessage(), panelLeft + 6, descY + 4, -1);
            String animKeyFormatted = TextFormatting.GRAY + row.animKey;
            this.fontRenderer.drawString(animKeyFormatted, panelLeft + 6, descY + 16, 0xFFAAAAAA);
        }
    }

    private void renderPreview(float partialTick) {
        if (this.mc == null || this.mc.player == null) return;
        if (!modelHolder.getAnimationStateMachine().isCurrentAnimation(currentAnimation)) {
            modelHolder.getAnimationStateMachine().setCurrentAnimation(currentAnimation);
        }
        int scaleFactor = 1;
        int guiScale = mc.gameSettings.guiScale;
        if (guiScale == 0) guiScale = 1000;
        while (scaleFactor < guiScale && mc.displayWidth / (scaleFactor + 1) >= 320 && mc.displayHeight / (scaleFactor + 1) >= 240) {
            scaleFactor++;
        }
        int sx = previewLeft * scaleFactor;
        int sy = mc.displayHeight - previewBottom * scaleFactor;
        int sw = (previewRight - previewLeft) * scaleFactor;
        int sh = (previewBottom - previewTop) * scaleFactor;
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(sx, sy, sw, sh);
        PlayerCapability.get(this.mc.player).ifPresent(cap -> {
            modelHolder.initModelWithTexture(modelId, cap.getCurrentTextureName());
            float cx = (previewLeft + previewRight) / 2.0f + offsetX;
            float cy = previewTop + (previewBottom - previewTop) * 0.65f + offsetY;
            ModelPreviewRenderer.renderEntityPreview(cx, cy, zoom, pitch, yaw, partialTick, modelHolder, RendererManager.getPlayerRenderer(), showGround);
        });
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws java.io.IOException {
        if (button == 0) {
            for (IconButton btn : icons) {
                if (btn.contains(mouseX, mouseY)) {
                    btn.onPress.run();
                    return;
                }
            }
        }
        // Handle search box click
        if (searchBox != null) {
            searchBox.mouseClicked(mouseX, mouseY, button);
            if (searchBox.isFocused()) return;
        }
        if (isInPreview(mouseX, mouseY)) {
            draggingPreview = true;
            draggingButton = button;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int button) {
        if (draggingPreview && button == draggingButton) {
            draggingPreview = false;
            draggingButton = -1;
            return;
        }
        super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (draggingPreview && button == draggingButton) {
            int dragX = mouseX - lastMouseX;
            int dragY = mouseY - lastMouseY;
            if (button == 0) {
                yaw = (float) (yaw + dragX * 1.2);
                pitch = MathHelper.clamp((float) (pitch - dragY * 0.8), -90.0f, 90.0f);
            } else if (button == 1) {
                offsetX = (float) (offsetX + dragX);
                offsetY = (float) (offsetY + dragY);
            }
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return;
        }
        super.mouseClickMove(mouseX, mouseY, button, timeSinceLastClick);
    }

    @Override
    public void handleMouseInput() throws java.io.IOException {
        int mouseX = org.lwjgl.input.Mouse.getEventX() * this.width / this.mc.displayWidth;
        int mouseY = this.height - org.lwjgl.input.Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
        int scrollDelta = org.lwjgl.input.Mouse.getDWheel();
        if (scrollDelta != 0 && isInPreview(mouseX, mouseY)) {
            zoom = MathHelper.clamp((float) (zoom * (1.0 + (scrollDelta > 0 ? 0.1 : -0.1))), 18.0f, 360.0f);
            return;
        }
        super.handleMouseInput();
    }

    private boolean isInPreview(int mouseX, int mouseY) {
        return mouseX >= previewLeft && mouseX < previewRight && mouseY >= previewTop && mouseY < previewBottom;
    }
}
