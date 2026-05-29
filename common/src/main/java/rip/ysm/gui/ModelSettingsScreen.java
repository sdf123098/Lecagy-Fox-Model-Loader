package rip.ysm.gui;

import com.elfmcys.yesstevemodel.client.entity.LivingAnimatable;
import com.elfmcys.yesstevemodel.client.gui.ModelMetadataPresenter;
import com.elfmcys.yesstevemodel.client.gui.custom.AbstractConfig;
import com.elfmcys.yesstevemodel.client.gui.custom.ExtraAnimationButtons;
import com.elfmcys.yesstevemodel.client.gui.custom.configs.CheckboxConfig;
import com.elfmcys.yesstevemodel.client.gui.custom.configs.RadioConfig;
import com.elfmcys.yesstevemodel.client.gui.custom.configs.RangeConfig;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.client.renderer.ModelPreviewRenderer;
import com.elfmcys.yesstevemodel.client.renderer.RendererManager;
import com.elfmcys.yesstevemodel.geckolib3.core.AnimatableEntity;
import com.elfmcys.yesstevemodel.geckolib3.geo.GeoReplacedEntityRenderer;
import com.elfmcys.yesstevemodel.util.data.OrderedStringMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;
import rip.ysm.gui.components.BooleanOptionRow;
import rip.ysm.gui.components.RadioOptionRow;
import rip.ysm.gui.components.SliderOptionRow;
import rip.ysm.gui.components.groups.IdentifiedGroup;
import rip.ysm.gui.molang.MolangOption;

import java.util.ArrayList;
import java.util.List;

public class ModelSettingsScreen extends OptionScreen {

    private final ModelAssembly modelAssembly;

    private final AnimatableEntity<?> animatable;

    @Nullable
    private final String initialGroupId;

    private int previewLeft, previewTop, previewRight, previewBottom;

    private float yaw = 200.0f;

    private float pitch = 0.0f;

    private float zoom = 90.0f;

    private float offsetX = 0.0f;

    private float offsetY = 0.0f;

    private boolean draggingPreview;

    private int draggingButton = -1;

    private int lastMouseX;
    private int lastMouseY;

    public ModelSettingsScreen(ModelAssembly modelAssembly, AnimatableEntity<?> animatable, @Nullable GuiScreen parent, @Nullable String initialGroupId) {
        super(new TextComponentTranslation("gui.yes_steve_model.model_settings.title"), parent);
        this.modelAssembly = modelAssembly;
        this.animatable = animatable;
        this.initialGroupId = initialGroupId;
    }

    @Override
    protected int computePanelWidth() {
        return Math.min(this.width - 40, 640);
    }

    @Override
    protected int computePanelHeight() {
        return Math.min(this.height - 40, 360);
    }

    @Override
    protected boolean shouldUseCompactTabs() {
        return this.width < 620;
    }

    @Override
    protected int computeRowAreaRight() {
        return panelRight - previewWidth() - 4;
    }

    private int previewWidth() {
        if (compactTabs) {
            int panelW = panelRight - panelLeft;
            return MathHelper.clamp(panelW / 3, 110, 180);
        }
        return 200;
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
        if (initialGroupId != null) {
            for (OptionGroup g : groups) {
                if (g instanceof IdentifiedGroup && initialGroupId.equals(((IdentifiedGroup) g).id)) {
                    selectGroup(g);
                    break;
                }
            }
        }
    }

    @Override
    public void onGuiClosed() {
        // No-op
    }

    @Override
    protected void collectBlurRegions(List<int[]> out) {
        super.collectBlurRegions(out);
        // Blur is not available in 1.12.2
    }

    @Override
    protected void registerGroups() {
        List<ExtraAnimationButtons> ordered = new ArrayList<>(modelAssembly.getModelData().getModelProperties().getExtraAnimationButtons().values());
        ordered.sort((a, b) -> a.getId().compareTo(b.getId()));
        for (ExtraAnimationButtons cfgGroup : ordered) {
            IdentifiedGroup g = new IdentifiedGroup(cfgGroup.getId(), groupLabel(cfgGroup));
            int formIndex = 0;
            for (AbstractConfig form : cfgGroup.getConfigForms()) {
                OptionRow<?> row = buildRow(cfgGroup.getId(), formIndex, form);
                if (row != null) g.add(row);
                formIndex++;
            }
            groups.add(g);
        }
    }

    private String groupLabel(ExtraAnimationButtons group) {
        String fallback = group.getName() == null || group.getName().isEmpty() ? group.getId() : group.getName();
        return ModelMetadataPresenter.getLocalizedModelString(modelAssembly, String.format("properties.extra_animation_buttons.%s.name", group.getId()), fallback);
    }

    @Nullable
    private OptionRow<?> buildRow(String groupId, int formIndex, AbstractConfig form) {
        String title = ModelMetadataPresenter.getLocalizedModelString(modelAssembly, String.format("properties.extra_animation_buttons.%s.config_forms.%d.title", groupId, formIndex), form.getTitle());
        String desc = ModelMetadataPresenter.getLocalizedModelString(modelAssembly, String.format("properties.extra_animation_buttons.%s.config_forms.%d.description", groupId, formIndex), form.getDescription());
        if (form instanceof CheckboxConfig) {
            CheckboxConfig cfg = (CheckboxConfig) form;
            return new BooleanOptionRow(0, 0, 0, 22, MolangOption.ofBoolean(title, desc, animatable, cfg.getValue()));
        }
        if (form instanceof RangeConfig) {
            RangeConfig cfg = (RangeConfig) form;
            return new SliderOptionRow(0, 0, 0, 22, MolangOption.ofDouble(title, desc, animatable, cfg.getValue()), cfg.getMin(), cfg.getMax(), cfg.getStep(), "");
        }
        if (form instanceof RadioConfig) {
            RadioConfig cfg = (RadioConfig) form;
            OrderedStringMap<String, String> labels = cfg.getLabels();
            List<String> texts = new ArrayList<>(labels.size());
            String[] writeExprs = new String[labels.size()];
            for (int i = 0; i < labels.size(); i++) {
                texts.add(ModelMetadataPresenter.getLocalizedModelString(modelAssembly, String.format("properties.extra_animation_buttons.%s.config_forms.%d.labels.%d", groupId, formIndex, i), labels.getKeyAt(i)));
                writeExprs[i] = labels.getValueAt(i);
            }
            return new RadioOptionRow(0, 0, 0, 22, MolangOption.ofIndex(title, desc, animatable, cfg.getValue(), writeExprs), texts);
        }
        return null;
    }

    @Override
    protected void renderExtras(int mouseX, int mouseY, float partialTick) {
        Gui.drawRect(previewLeft, previewTop, previewRight, previewBottom, 0x66000000);
        renderPreview(partialTick);
    }

    private void renderPreview(float partialTick) {
        if (this.mc == null || this.mc.player == null) return;
        if (!(animatable instanceof LivingAnimatable<?>)) return;
        LivingAnimatable<?> la = (LivingAnimatable<?>) animatable;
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
        float cx = (previewLeft + previewRight) / 2.0f + offsetX;
        float cy = previewTop + (previewBottom - previewTop) * 0.65f + offsetY;
        renderPlayerForSettings(cx, cy, zoom, pitch, yaw, partialTick, la, RendererManager.getPlayerRenderer());
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void renderPlayerForSettings(float x, float y, float scale, float pitch, float yaw, float partialTick, LivingAnimatable animatable, GeoReplacedEntityRenderer renderer) {
        ModelPreviewRenderer.setPreviewMode(true);
        EntityLivingBase livingEntity = (EntityLivingBase) animatable.getEntity();
        Minecraft mc = Minecraft.getMinecraft();

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 1250.0f);
        GlStateManager.scale(1.0f, 1.0f, -1.0f);

        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0d, 0.0d, 1000.0d);
        GlStateManager.scale(scale, scale, scale);
        GlStateManager.translate(0.0d, 0.8d, 0.0d);

        GlStateManager.rotate(180.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.rotate(-10.0f + pitch, 1.0f, 0.0f, 0.0f);

        float oldBodyRot = livingEntity.renderYawOffset;
        float oldBodyRotO = livingEntity.prevRenderYawOffset;
        float oldYRot = livingEntity.rotationYaw;
        float oldYRotO = livingEntity.prevRotationYaw;
        float oldXRot = livingEntity.rotationPitch;
        float oldXRotO = livingEntity.prevRotationPitch;
        float oldHeadRot = livingEntity.rotationYawHead;
        float oldHeadRotO = livingEntity.prevRotationYawHead;

        livingEntity.renderYawOffset = -yaw;
        livingEntity.prevRenderYawOffset = -yaw;
        livingEntity.rotationYaw = 180.0f;
        livingEntity.prevRotationYaw = 180.0f;
        livingEntity.rotationPitch = 0.0f;
        livingEntity.prevRotationPitch = 0.0f;
        livingEntity.rotationYawHead = -yaw;
        livingEntity.prevRotationYawHead = -yaw;

        try {
            net.minecraft.client.renderer.RenderHelper.enableStandardItemLighting();
            mc.getRenderManager().renderEntity(livingEntity, 0.0d, 0.0d, 0.0d, 0.0f, partialTick, false);
        } finally {
            net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();
            livingEntity.renderYawOffset = oldBodyRot;
            livingEntity.prevRenderYawOffset = oldBodyRotO;
            livingEntity.rotationYaw = oldYRot;
            livingEntity.prevRotationYaw = oldYRotO;
            livingEntity.rotationPitch = oldXRot;
            livingEntity.prevRotationPitch = oldXRotO;
            livingEntity.rotationYawHead = oldHeadRot;
            livingEntity.prevRotationYawHead = oldHeadRotO;
            GlStateManager.popMatrix();
            GlStateManager.popMatrix();
            ModelPreviewRenderer.setPreviewMode(false);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws java.io.IOException {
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
                pitch = MathHelper.clamp((float) (pitch - dragY * 0.8), -85.0f, 85.0f);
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
            zoom = MathHelper.clamp((float) (zoom * (1.0 + (scrollDelta > 0 ? 0.1 : -0.1))), 30.0f, 400.0f);
            return;
        }
        super.handleMouseInput();
    }

    private boolean isInPreview(int mouseX, int mouseY) {
        return mouseX >= previewLeft && mouseX < previewRight && mouseY >= previewTop && mouseY < previewBottom;
    }

}
