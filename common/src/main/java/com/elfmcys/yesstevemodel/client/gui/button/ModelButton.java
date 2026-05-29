package com.elfmcys.yesstevemodel.client.gui.button;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.capability.StarModelsCapability;
import com.elfmcys.yesstevemodel.resource.models.Metadata;
import com.elfmcys.yesstevemodel.client.animation.AnimationTracker;
import com.elfmcys.yesstevemodel.client.entity.PlayerPreviewEntity;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.client.gui.ModelMetadataPresenter;
import com.elfmcys.yesstevemodel.client.upload.UploadManager;
import com.elfmcys.yesstevemodel.client.renderer.ModelPreviewRenderer;
import com.elfmcys.yesstevemodel.client.renderer.RendererManager;
import com.elfmcys.yesstevemodel.config.GeneralConfig;
import com.elfmcys.yesstevemodel.geckolib3.core.builder.Animation;
import com.elfmcys.yesstevemodel.client.upload.IResourceLocatable;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.C2SRequestSwitchModelPacket;
import com.elfmcys.yesstevemodel.util.FileTypeUtil;

import net.minecraft.client.renderer.GlStateManager;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.input.Keyboard;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ModelButton extends GuiButton {

    private static final ResourceLocation ICON_TEXTURE = new ResourceLocation(YesSteveModel.MOD_ID, "texture/icon.png");

    private static int nextId = 25000;

    public final boolean isStarred;

    private final int backgroundColor;

    public final ModelAssembly renderContext;

    public final PlayerPreviewEntity modelIdHolder;

    private final String modelId;

    private final String modelName;

    private final String authorName;

    private final double animationDuration;

    private final boolean disablePreviewRotation;

    private final String displayName;

    @Nullable
    private IResourceLocatable backgroundTexture;

    @Nullable
    private IResourceLocatable foregroundTexture;

    @Nullable
    private String cachedLanguage;

    @Nullable
    private List<net.minecraft.util.text.ITextComponent> tooltipLines;

    @Nullable
    private List<net.minecraft.util.text.ITextComponent> detailedTooltipLines;

    private long lastHoverTime;

    public ModelButton(int x, int y, boolean isAuthLocked, PlayerPreviewEntity playerPreviewEntity, ModelAssembly textureRegistry) {
        super(nextId++, x, y, 52, 90, createDisplayName(playerPreviewEntity, textureRegistry));
        this.backgroundTexture = null;
        this.foregroundTexture = null;
        this.tooltipLines = null;
        this.detailedTooltipLines = null;
        this.lastHoverTime = -1L;
        this.isStarred = isAuthLocked;
        this.backgroundColor = isAuthLocked ? 2130706432 : -12369342;
        this.renderContext = textureRegistry;
        this.modelIdHolder = playerPreviewEntity;
        this.disablePreviewRotation = textureRegistry.getModelData().getModelProperties().isDisablePreviewRotation();
        this.displayName = FileTypeUtil.getNameWithoutArchiveExtension(playerPreviewEntity.getModelId());
        this.backgroundTexture = textureRegistry.getTextureRegistry().getGuiBackground() == null ? null : UploadManager.getOrCreateLocatableWithSize(textureRegistry.getTextureRegistry().getGuiBackground(), true, 200);
        this.foregroundTexture = textureRegistry.getTextureRegistry().getGuiForeground() == null ? null : UploadManager.getOrCreateLocatableWithSize(textureRegistry.getTextureRegistry().getGuiForeground(), true, 200);
        Object2ReferenceMap<String, Animation> animMap = textureRegistry.getAnimationBundle().getMainAnimations();
        if (animMap.containsKey("hover")) {
            this.modelId = "hover";
        } else {
            this.modelId = "empty";
        }
        if (animMap.containsKey("hover_fadeout")) {
            this.modelName = "hover_fadeout";
            this.animationDuration = animMap.get("hover_fadeout").animationLength * 50.0f;
        } else {
            this.modelName = "empty";
            this.animationDuration = 0.0d;
        }
        if (animMap.containsKey("focus")) {
            this.authorName = "focus";
        } else {
            this.authorName = "empty";
        }
    }

    private static String createDisplayName(PlayerPreviewEntity previewEntity, ModelAssembly modelAssembly) {
        Metadata metadata = modelAssembly.getModelData().getExtraInfo();
        if (metadata == null || StringUtils.isBlank(metadata.getName())) {
            return FileTypeUtil.getNameWithoutArchiveExtension(previewEntity.getModelId());
        }
        return ModelMetadataPresenter.getLocalizedModelString(modelAssembly, "metadata.name", metadata.getName());
    }

    public String getMessageText() {
        if (GeneralConfig.SHOW_MODEL_ID_FIRST) {
            return this.displayName;
        }
        return this.displayString;
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (this.isStarred) return false;
        if (super.mousePressed(mc, mouseX, mouseY)) {
            EntityPlayerSP localPlayer = mc.player;
            if (localPlayer != null) {
                PlayerCapability.get(localPlayer).ifPresent(cap -> {
                    if (NetworkHandler.isClientConnected()) {
                        if (cap.hasMolangVars(this.modelIdHolder.getModelAssembly().getModelData().getHashId())) {
                            cap.initModelWithTexture(this.modelIdHolder.getModelId(), this.modelIdHolder.getCurrentTextureName());
                            NetworkHandler.sendToServer(new C2SRequestSwitchModelPacket(cap.getModelId(), cap.getCurrentTextureName()));
                        } else {
                            NetworkHandler.sendToServer(new C2SRequestSwitchModelPacket(this.modelIdHolder.getModelId(), this.modelIdHolder.getCurrentTextureName()));
                        }
                    } else {
                        cap.initModelWithTexture(this.modelIdHolder.getModelId(), this.modelIdHolder.getCurrentTextureName());
                    }
                });
            }
            return true;
        }
        return false;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;

        AnimationTracker tracker = this.modelIdHolder.getAnimationStateMachine();
        if (this.hovered) {
            this.lastHoverTime = System.currentTimeMillis();
            tracker.setPreviousAnimation(this.modelId);
        } else if (System.currentTimeMillis() - this.lastHoverTime < this.animationDuration) {
            tracker.setPreviousAnimation(this.modelName);
        } else {
            tracker.setPreviousAnimation("empty");
        }
        // Focus concept not available in 1.12.2 buttons, skip focus animation

        FontRenderer font = mc.fontRenderer;
        int x = this.x;
        int y = this.y;

        // Background
        this.drawGradientRect(x, y, x + this.width, y + this.height, this.backgroundColor, this.backgroundColor);

        // Background texture
        if (this.backgroundTexture != null) {
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            mc.getTextureManager().bindTexture(this.backgroundTexture.getResourceLocation().get());
            Gui.drawModalRectWithCustomSizedTexture(x, y, 0, 0, this.width, this.height, this.width, this.height);
            GlStateManager.disableBlend();
        }

        // Player preview with scissor
        double guiScale = new net.minecraft.client.gui.ScaledResolution(mc).getScaleFactor();
        int scissorX = (int) (x * guiScale);
        int scissorY = (int) (mc.displayHeight - ((y + this.height - 20) * guiScale));
        int scissorW = (int) (this.width * guiScale);
        int scissorH = (int) ((this.height - 20) * guiScale);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        org.lwjgl.opengl.GL11.glScissor(scissorX, scissorY, scissorW, scissorH);
        ModelPreviewRenderer.renderLivingEntityPreview(x + (this.width / 2.0f), y + (this.height / 2.0f) + 20.0f, 30.0f, mc.getRenderPartialTicks(), this.modelIdHolder, RendererManager.getPlayerRenderer(), this.disablePreviewRotation, true);
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

        // Foreground texture
        if (this.foregroundTexture != null) {
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            mc.getTextureManager().bindTexture(this.foregroundTexture.getResourceLocation().get());
            Gui.drawModalRectWithCustomSizedTexture(x, y, 0, 0, this.width, this.height, this.width, this.height);
            GlStateManager.disableBlend();
        }

        // Model name
        String msg = getMessageText();
        List<String> nameLines = font.listFormattedStringToWidth(msg, 45);
        if (nameLines.size() > 1) {
            drawCenteredString(font, nameLines.get(0), x + (this.width / 2), (y + this.height) - 19, 15986656);
            drawCenteredString(font, nameLines.get(1), x + (this.width / 2), (y + this.height) - 10, 15986656);
        } else {
            drawCenteredString(font, msg, x + (this.width / 2), (y + this.height) - 15, 15986656);
        }

        // Hover border
        if (!this.isStarred && this.hovered) {
            this.drawGradientRect(x, y + 1, x + 1, (y + this.height) - 1, -790560, -790560);
            this.drawGradientRect(x, y, x + this.width, y + 1, -790560, -790560);
            this.drawGradientRect((x + this.width) - 1, y + 1, x + this.width, (y + this.height) - 1, -790560, -790560);
            this.drawGradientRect(x, (y + this.height) - 1, x + this.width, y + this.height, -790560, -790560);
        }

        // Starred overlay
        if (this.isStarred) {
            this.drawGradientRect(x, y, x + this.width, y + this.height, -1625152990, -1625152990);
        }

        // Star icon
        if (mc.player != null) {
            final int fx = x;
            final int fy = y;
            StarModelsCapability.get(mc.player).ifPresent(cap -> {
                if (cap.containsModel(this.modelIdHolder.getModelId())) {
                    mc.getTextureManager().bindTexture(ICON_TEXTURE);
                    GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
                    Gui.drawModalRectWithCustomSizedTexture((fx + this.width) - 14, fy, 16.0f, 0.0f, 16, 16, 256, 256);
                }
            });
        }
    }

    public void renderTooltip(Minecraft mc, int mouseX, int mouseY) {
        if (this.hovered) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0f, 0.0f, 4000.0f);
            String selected = mc.getLanguageManager().getCurrentLanguage().getLanguageCode();
            if (!Objects.equals(this.cachedLanguage, selected)) {
                this.cachedLanguage = selected;
                this.detailedTooltipLines = null;
                this.tooltipLines = null;
            }
            if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT)) {
                if (this.detailedTooltipLines == null) {
                    this.detailedTooltipLines = ModelMetadataPresenter.buildModelTooltip(this.renderContext, selected, this.modelIdHolder.getModelId(), true);
                }
                net.minecraftforge.fml.client.config.GuiUtils.drawHoveringText(
                        convertTooltips(this.detailedTooltipLines), mouseX, mouseY, mc.displayWidth, mc.displayHeight, -1, mc.fontRenderer);
            } else {
                if (this.tooltipLines == null) {
                    this.tooltipLines = ModelMetadataPresenter.buildModelTooltip(this.renderContext, selected, this.modelIdHolder.getModelId(), false);
                }
                net.minecraftforge.fml.client.config.GuiUtils.drawHoveringText(
                        convertTooltips(this.tooltipLines), mouseX, mouseY, mc.displayWidth, mc.displayHeight, -1, mc.fontRenderer);
            }
            GlStateManager.popMatrix();
        }
    }

    public boolean clicked(double mouseX, double mouseY) {
        return !this.isStarred && mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
    }

    private static java.util.List<String> convertTooltips(java.util.List<net.minecraft.util.text.ITextComponent> lines) {
        if (lines == null) return null;
        java.util.List<String> result = new java.util.ArrayList<>(lines.size());
        for (net.minecraft.util.text.ITextComponent line : lines) {
            result.add(line.getFormattedText());
        }
        return result;
    }
}
