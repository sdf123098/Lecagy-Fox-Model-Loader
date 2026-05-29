package rip.ysm.gui.components;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.entity.PlayerPreviewEntity;
import com.elfmcys.yesstevemodel.client.gui.ModelMetadataPresenter;
import com.elfmcys.yesstevemodel.client.renderer.ModelPreviewRenderer;
import com.elfmcys.yesstevemodel.client.renderer.RendererManager;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.C2SRequestSwitchModelPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import rip.ysm.gui.ModernPlayerTextureScreen;
import rip.ysm.gui.OptionRow;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

public final class TextureGrid extends OptionRow<Object> {
    private static final int TEX_BTN_W = 54;
    private static final int TEX_BTN_H = 102;
    private static final int TEX_GAP = 4;

    private final ModernPlayerTextureScreen owner;
    private final List<String> textureNames;
    private final PlayerPreviewEntity[] holders;

    public TextureGrid(ModernPlayerTextureScreen owner) {
        super(0, 0, 0, 0, null);
        this.owner = owner;
        this.textureNames = new ArrayList<>(owner.textureMap.size());
        for (int i = 0; i < owner.textureMap.size(); i++) {
            this.textureNames.add(owner.textureMap.getKeyAt(i));
        }
        this.holders = new PlayerPreviewEntity[textureNames.size()];
        for (int i = 0; i < holders.length; i++) {
            holders[i] = new PlayerPreviewEntity();
            holders[i].resetModel();
            holders[i].getAnimationStateMachine().setCurrentAnimation("idle");
            holders[i].initModelWithTexture(owner.modelId, textureNames.get(i));
        }
    }

    private int cols() {
        return Math.max(1, (width + TEX_GAP) / (TEX_BTN_W + TEX_GAP));
    }

    private int rows() {
        return (textureNames.size() + cols() - 1) / cols();
    }

    @Override
    public void setWidth(int w) {
        super.setWidth(w);
        this.height = rows() * (TEX_BTN_H + TEX_GAP) - TEX_GAP;
    }

    public void collectBlurRegions(List<int[]> out, int rowScroll, int areaTop, int areaBottom) {
        // Blur is not available in 1.12.2
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTick) {
        if (!visible) return;
        int c = cols();
        int slotW = TEX_BTN_W + TEX_GAP;
        int slotH = TEX_BTN_H + TEX_GAP;
        for (int i = 0; i < textureNames.size(); i++) {
            int col = i % c;
            int row = i / c;
            int sx = x + col * slotW;
            int sy = y + row * slotH;
            renderSlot(sx, sy, i, mouseX, mouseY, partialTick);
        }
    }

    private void renderSlot(int sx, int sy, int idx, int mx, int my, float pt) {
        String name = textureNames.get(idx);
        PlayerPreviewEntity holder = holders[idx];
        String currentTex = currentTextureName();
        boolean selected = name.equals(currentTex);
        boolean hover = mx >= sx && mx < sx + TEX_BTN_W && my >= sy && my < sy + TEX_BTN_H;
        int bg = selected ? 0x90333333 : (hover ? 0x90171717 : 0x90000000);
        Gui.drawRect(sx, sy, sx + TEX_BTN_W, sy + TEX_BTN_H, bg);
        renderHolderPreview(sx, sy, holder, pt);
        FontRenderer fr = Minecraft.getMinecraft().fontRenderer;
        String label = ModelMetadataPresenter.getLocalizedModelString(owner.renderContext, String.format("files.player.texture.%s", name), name);
        int textY = sy + TEX_BTN_H - 12;
        int tw = fr.getStringWidth(label);
        fr.drawString(label, sx + (TEX_BTN_W - tw) / 2, textY, 0xFFFFFFFF);
        if (selected || hover) {
            int border = selected ? 0xFFFFFFFF : 0xFFAAAAAA;
            Gui.drawRect(sx, sy, sx + TEX_BTN_W, sy + 1, border);
            Gui.drawRect(sx, sy + TEX_BTN_H - 1, sx + TEX_BTN_W, sy + TEX_BTN_H, border);
            Gui.drawRect(sx, sy, sx + 1, sy + TEX_BTN_H, border);
            Gui.drawRect(sx + TEX_BTN_W - 1, sy, sx + TEX_BTN_W, sy + TEX_BTN_H, border);
        }
    }

    private String currentTextureName() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return StringPool.EMPTY;
        return PlayerCapability.get(mc.player).map(PlayerCapability::getCurrentTextureName).orElse(StringPool.EMPTY);
    }

    private void renderHolderPreview(int px, int py, PlayerPreviewEntity holder, float pt) {
        Minecraft mc = Minecraft.getMinecraft();
        int previewH = TEX_BTN_H - 20;
        int scaleFactor = 1;
        int guiScale = mc.gameSettings.guiScale;
        if (guiScale == 0) guiScale = 1000;
        while (scaleFactor < guiScale && mc.displayWidth / (scaleFactor + 1) >= 320 && mc.displayHeight / (scaleFactor + 1) >= 240) {
            scaleFactor++;
        }
        int sx = px * scaleFactor;
        int sy = mc.displayHeight - (py + previewH) * scaleFactor;
        int sw = TEX_BTN_W * scaleFactor;
        int sh = previewH * scaleFactor;
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(sx, sy, sw, sh);
        ModelPreviewRenderer.renderLivingEntityPreview(px + TEX_BTN_W / 2.0f, py + TEX_BTN_H / 2.0f + 24.0f, 35.0f, mc.getRenderPartialTicks(), holder, RendererManager.getPlayerRenderer(), false, true);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    @Override
    protected void renderControl(int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void onClick(int mouseX, int mouseY) {
        int c = cols();
        int slotW = TEX_BTN_W + TEX_GAP;
        int slotH = TEX_BTN_H + TEX_GAP;
        int col = (int) ((mouseX - x) / slotW);
        int row = (int) ((mouseY - y) / slotH);
        if (col < 0 || col >= c) return;
        int idx = row * c + col;
        if (idx < 0 || idx >= textureNames.size()) return;
        double localX = mouseX - x - col * slotW;
        double localY = mouseY - y - row * slotH;
        if (localX >= TEX_BTN_W || localY >= TEX_BTN_H) return;
        String name = textureNames.get(idx);
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;
        PlayerCapability.get(mc.player).ifPresent(cap -> {
            cap.setCurrentTexture(name);
            NetworkHandler.sendToServer(new C2SRequestSwitchModelPacket(owner.modelId, name));
        });
    }
}
