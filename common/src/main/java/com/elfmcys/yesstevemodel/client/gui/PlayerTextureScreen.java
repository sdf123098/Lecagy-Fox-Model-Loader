package com.elfmcys.yesstevemodel.client.gui;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.entity.PlayerPreviewEntity;
import com.elfmcys.yesstevemodel.client.gui.button.FlatColorButton;
import com.elfmcys.yesstevemodel.client.gui.button.IconButton;
import com.elfmcys.yesstevemodel.client.gui.button.TextureButton;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.client.renderer.ModelPreviewRenderer;
import com.elfmcys.yesstevemodel.client.renderer.RendererManager;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.util.data.OrderedStringMap;
import com.google.common.collect.Lists;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PlayerTextureScreen extends GuiScreen {

    private static final String HIDDEN_PREFIX = "——";
    private static final float MAX_ZOOM = 360.0f;
    private static final float MIN_ZOOM = 18.0f;
    private static final float MAX_PITCH = 90.0f;
    private static final float MIN_PITCH = -90.0f;
    private static final PlayerPreviewEntity[] texturePreviewHolders = new PlayerPreviewEntity[4];
    private static final int LEFT_MOUSE_BUTTON = 0;
    private static final int RIGHT_MOUSE_BUTTON = 1;

    public final PlayerPreviewEntity modelHolder;
    public final ModelAssembly renderContext;
    private final PlayerModelScreen parentScreen;
    private final String modelId;
    private final OrderedStringMap<String, ? extends AbstractTexture> textureMap;
    private final List<String> animationKeys;
    private String currentAnimation;

    private int textureMaxPage;
    private int textureCurrentPage;
    private int animationMaxPage;
    private int animationCurrentPage;

    public int guiLeft;
    public int guiTop;
    public float offsetX;
    public float offsetY;
    public float zoom;
    public float yaw;
    public float pitch;
    public boolean showGround;

    private int prevMouseX;
    private int prevMouseY;
    private boolean dragging;

    static {
        for (int i = 0; i < texturePreviewHolders.length; i++) {
            texturePreviewHolders[i] = new PlayerPreviewEntity();
        }
    }

    public PlayerTextureScreen(PlayerModelScreen modelScreen, String str, ModelAssembly modelAssembly) {
        this.currentAnimation = StringPool.EMPTY;
        this.offsetX = 0.0f;
        this.offsetY = -60.0f;
        this.zoom = 80.0f;
        this.yaw = 165.0f;
        this.pitch = -5.0f;
        this.showGround = true;
        this.modelHolder = new PlayerPreviewEntity();
        for (PlayerPreviewEntity holder : texturePreviewHolders) {
            holder.resetModel();
            holder.getAnimationStateMachine().setCurrentAnimation("idle");
        }
        this.parentScreen = modelScreen;
        this.modelId = str;
        this.renderContext = modelAssembly;
        this.textureMap = modelAssembly.getAnimationBundle().getTextures();
        this.animationKeys = new ArrayList<>(modelAssembly.getAnimationBundle().getMainAnimations().keySet());
        this.animationKeys.removeIf(k -> k.startsWith(HIDDEN_PREFIX));
        this.animationKeys.sort(String::compareTo);
    }

    public TextureButton createTextureButton(int x, int y, PlayerPreviewEntity previewEntity, int textureIndex) {
        return new TextureButton(x, y, previewEntity, this.renderContext);
    }

    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        this.guiLeft = (this.width - 420) / 2;
        this.guiTop = (this.height - 235) / 2;
        this.textureMaxPage = (this.textureMap.size() - 1) / 4;
        this.animationMaxPage = (this.animationKeys.size() - 1) / 11;
        if (this.textureCurrentPage > this.textureMaxPage) this.textureCurrentPage = 0;
        if (this.animationCurrentPage > this.animationMaxPage) this.animationCurrentPage = 0;

        this.buttonList.add(new FlatColorButton(this.guiLeft + 5, this.guiTop, 80, 18, I18n.format("gui.yes_steve_model.model.return"), () -> Minecraft.getMinecraft().displayGuiScreen(this.parentScreen)));
        this.buttonList.add(new IconButton(this.guiLeft + 281, this.guiTop + 2, 16, 16, 64, 16, () -> this.currentAnimation = "idle").setTooltipText("gui.yes_steve_model.model.stop"));
        this.buttonList.add(new IconButton(this.guiLeft + 263, this.guiTop + 2, 16, 16, 48, 16, () -> {
            this.offsetX = 0.0f; this.offsetY = -60.0f; this.zoom = 80.0f; this.yaw = 165.0f; this.pitch = -5.0f;
        }).setTooltipText("gui.yes_steve_model.model.reset"));
        this.buttonList.add(new IconButton(this.guiLeft + 245, this.guiTop + 2, 16, 16, 64, 0, () -> this.showGround = !this.showGround).setTooltipText("gui.yes_steve_model.model.ground"));

        this.buttonList.add(new FlatColorButton(this.guiLeft + 321, this.guiTop + 213, 18, 18, "<", () -> {
            if (this.textureCurrentPage > 0) { this.textureCurrentPage--; initGui(); }
        }));
        this.buttonList.add(new FlatColorButton(this.guiLeft + 383, this.guiTop + 213, 18, 18, ">", () -> {
            if (this.textureCurrentPage < this.textureMaxPage) { this.textureCurrentPage++; initGui(); }
        }));
        this.buttonList.add(new FlatColorButton(this.guiLeft + 11, this.guiTop + 214, 16, 16, "<", () -> {
            if (this.animationCurrentPage > 0) { this.animationCurrentPage--; initGui(); }
        }));
        this.buttonList.add(new FlatColorButton(this.guiLeft + 63, this.guiTop + 214, 16, 16, ">", () -> {
            if (this.animationCurrentPage < this.animationMaxPage) { this.animationCurrentPage++; initGui(); }
        }));

        for (int animSlot = 0; animSlot < 11; animSlot++) {
            int animIndex = animSlot + (this.animationCurrentPage * 11);
            if (animIndex >= this.animationKeys.size()) break;
            String animKey = this.animationKeys.get(animIndex);
            int animButtonY = this.guiTop + 27 + (17 * animSlot);
            String translationKey = String.format("gui.yes_steve_model.texture.button.%s", animKey.replaceAll("\\:", "."));
            String descKey = String.format("gui.yes_steve_model.texture.button.%s.desc", animKey.replaceAll("\\:", "."));

            String label = I18n.format(translationKey);
            if (label.equals(translationKey)) label = animKey; // Fallback if not translated

            FlatColorButton colorButton = new FlatColorButton(this.guiLeft + 5, animButtonY, 80, 16, label, () -> this.currentAnimation = animKey);
            String desc = I18n.format(descKey);
            if (!desc.equals(descKey)) {
                colorButton.setTooltipLines(Lists.newArrayList(
                        TextFormatting.GOLD + desc,
                        TextFormatting.GRAY + I18n.format("gui.yes_steve_model.texture.button.animation_name", animKey)));
            }
            this.buttonList.add(colorButton);
        }

        for (int texSlot = 0; texSlot < 4; texSlot++) {
            int texIndex = texSlot + (this.textureCurrentPage * 4);
            if (texIndex >= this.textureMap.size()) break;
            int texButtonX = this.guiLeft + 306 + (56 * (texSlot % 2));
            int texButtonY = this.guiTop + 5 + (104 * (texSlot / 2));
            PlayerPreviewEntity previewEntity = texturePreviewHolders[texSlot];
            previewEntity.initModelWithTexture(this.modelId, this.textureMap.getKeyAt(texIndex));
            this.buttonList.add(createTextureButton(texButtonX, texButtonY, previewEntity, texIndex));
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        if (Minecraft.getMinecraft().player == null) return;
        FontRenderer font = this.fontRenderer;
        this.drawDefaultBackground();

        this.drawGradientRect(this.guiLeft, this.guiTop + 22, this.guiLeft + 90, this.guiTop + 235, -14540254, -14540254);
        this.drawGradientRect(this.guiLeft + 93, this.guiTop, this.guiLeft + 299, this.guiTop + 235, -14540254, -14540254);
        this.drawGradientRect(this.guiLeft + 302, this.guiTop, this.guiLeft + 420, this.guiTop + 235, -14540254, -14540254);

        Minecraft mc = Minecraft.getMinecraft();
        double guiScale = new net.minecraft.client.gui.ScaledResolution(mc).getScaleFactor();
        int scissorX = (int) ((this.guiLeft + 93) * guiScale);
        int scissorY = (int) (mc.displayHeight - ((this.guiTop + 235) * guiScale));
        int scissorW = (int) (206.0d * guiScale);
        int scissorH = (int) (235.0d * guiScale);

        if (!this.modelHolder.getAnimationStateMachine().isCurrentAnimation(this.currentAnimation)) {
            this.modelHolder.getAnimationStateMachine().setCurrentAnimation(this.currentAnimation);
        }
        renderTexturePreview(scissorX, scissorY, scissorW, scissorH, mc.getRenderPartialTicks());

        String texPageStr = String.format("%d/%d", this.textureCurrentPage + 1, this.textureMaxPage + 1);
        int texPageWidth = font.getStringWidth(texPageStr);
        font.drawString(texPageStr, this.guiLeft + 302 + ((118 - texPageWidth) / 2), this.guiTop + 219, 15986656);

        String animPageStr = String.format("%d/%d", this.animationCurrentPage + 1, this.animationMaxPage + 1);
        font.drawString(animPageStr, this.guiLeft + 5 + ((80 - font.getStringWidth(animPageStr)) / 2), this.guiTop + 218, 15986656);

        super.drawScreen(mouseX, mouseY, partialTick);

        for (GuiButton btn : this.buttonList) {
            if (btn instanceof FlatColorButton) {
                ((FlatColorButton) btn).renderTooltip(mouseX, mouseY);
            }
        }
    }

    public void renderTexturePreview(int scissorX, int scissorY, int scissorWidth, int scissorHeight, float partialTick) {
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        org.lwjgl.opengl.GL11.glScissor(scissorX, scissorY, scissorWidth, scissorHeight);
        Minecraft mc = Minecraft.getMinecraft();
        PlayerCapability.get(mc.player).ifPresent(cap -> {
            this.modelHolder.initModelWithTexture(this.modelId, cap.getCurrentTextureName());
            ModelPreviewRenderer.renderEntityPreview(this.guiLeft + 149.5f + 40.0f + this.offsetX, this.guiTop + 117.5f + 80.0f + this.offsetY, this.zoom, this.pitch, this.yaw, partialTick, this.modelHolder, RendererManager.getPlayerRenderer(), this.showGround);
        });
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (!isInPreviewArea(mouseX, mouseY)) return;
        if (clickedMouseButton == LEFT_MOUSE_BUTTON) {
            this.yaw += 1.5d * (mouseX - this.prevMouseX);
            adjustPitch(-(mouseY - this.prevMouseY));
        }
        if (clickedMouseButton == RIGHT_MOUSE_BUTTON) {
            this.offsetX += (mouseX - this.prevMouseX);
            this.offsetY += (mouseY - this.prevMouseY);
        }
        this.prevMouseX = mouseX;
        this.prevMouseY = mouseY;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        this.prevMouseX = mouseX;
        this.prevMouseY = mouseY;
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int delta = Mouse.getEventDWheel();
        if (delta != 0) {
            int mouseX = Mouse.getEventX() * this.width / Minecraft.getMinecraft().displayWidth;
            int mouseY = this.height - Mouse.getEventY() * this.height / Minecraft.getMinecraft().displayHeight - 1;
            if (isInPreviewArea(mouseX, mouseY)) {
                adjustZoom(((float) delta) * 0.07f);
            } else if (isInAnimationArea(mouseX, mouseY)) {
                if (delta > 0 && this.animationCurrentPage > 0) {
                    this.animationCurrentPage--;
                    Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                    initGui();
                } else if (delta < 0 && this.animationCurrentPage < this.animationMaxPage) {
                    this.animationCurrentPage++;
                    Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                    initGui();
                }
            } else if (isInTextureArea(mouseX, mouseY)) {
                if (delta > 0 && this.textureCurrentPage > 0) {
                    this.textureCurrentPage--;
                    Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                    initGui();
                } else if (delta < 0 && this.textureCurrentPage < this.textureMaxPage) {
                    this.textureCurrentPage++;
                    Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                    initGui();
                }
            }
        }
    }

    private boolean isInPreviewArea(int mouseX, int mouseY) {
        return mouseX > (this.guiLeft + 93) && mouseX < (this.guiLeft + 299) && mouseY > this.guiTop && mouseY < (this.guiTop + 235);
    }

    private boolean isInAnimationArea(int mouseX, int mouseY) {
        return mouseX > this.guiLeft && mouseX < (this.guiLeft + 90) && mouseY > (this.guiTop + 22) && mouseY < (this.guiTop + 235);
    }

    private boolean isInTextureArea(int mouseX, int mouseY) {
        return mouseX > (this.guiLeft + 302) && mouseX < (this.guiLeft + 420) && mouseY > this.guiTop && mouseY < (this.guiTop + 235);
    }

    private void adjustPitch(float deltaY) {
        this.pitch = MathHelper.clamp(this.pitch - deltaY, MIN_PITCH, MAX_PITCH);
    }

    private void adjustZoom(float zoomDelta) {
        this.zoom = MathHelper.clamp(this.zoom + (zoomDelta * this.zoom), MIN_ZOOM, MAX_ZOOM);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
