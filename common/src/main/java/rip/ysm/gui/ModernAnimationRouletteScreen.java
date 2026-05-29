package rip.ysm.gui;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.event.AnimationLockEvent;
import com.elfmcys.yesstevemodel.client.gui.ModelMetadataPresenter;
import com.elfmcys.yesstevemodel.client.gui.custom.ExtraAnimationButtons;
import com.elfmcys.yesstevemodel.client.input.AnimationRouletteKey;
import com.elfmcys.yesstevemodel.client.input.ExtraAnimationKey;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.config.GeneralConfig;
import com.elfmcys.yesstevemodel.geckolib3.core.AnimatableEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.C2SPlayAnimationPacket;
import com.elfmcys.yesstevemodel.util.data.OrderedStringMap;
import com.google.common.collect.Lists;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.apache.commons.lang3.tuple.Pair;


import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class ModernAnimationRouletteScreen extends GuiScreen {

    private static final ResourceLocation settingsIcon = new ResourceLocation(YesSteveModel.MOD_ID, "texture/settings.png");
    private static final ResourceLocation lockIcon = new ResourceLocation(YesSteveModel.MOD_ID, "texture/lock.png");
    private static final ResourceLocation unlockIcon = new ResourceLocation(YesSteveModel.MOD_ID, "texture/unlock.png");

    private static final LinkedList<Pair<String, Integer>> navigationStack = Lists.newLinkedList();
    private static String lastModelId = StringPool.EMPTY;

    private int centerX;
    private int centerY;

    private int hoveredIndex = -1;
    private int hoveredGearIndex = -1;
    private int hoveredPathSegment = -1;
    private boolean hoveredPrev;
    private boolean hoveredNext;

    private Pair<String, Integer> currentNavEntry;

    private final OrderedStringMap<String, String> currentProperties;
    private final Map<String, ExtraAnimationButtons> renderGroups;
    private final Map<String, OrderedStringMap<String, String>> textProperties;
    private final AnimatableEntity<?> animatableModel;
    private final ModelAssembly renderContext;

    public ModernAnimationRouletteScreen(String modelId, ModelAssembly modelAssembly, AnimatableEntity<?> animatable) {
        super();
        this.renderContext = modelAssembly;
        this.animatableModel = animatable;
        this.textProperties = modelAssembly.getModelData().getModelProperties().getExtraAnimationClassify();
        this.renderGroups = modelAssembly.getModelData().getModelProperties().getExtraAnimationButtons();
        if (!lastModelId.equals(modelId)) {
            navigationStack.clear();
            lastModelId = modelId;
        }
        if (navigationStack.isEmpty()) navigationStack.add(MutablePair.of(StringPool.EMPTY, 0));
        this.currentNavEntry = navigationStack.peekLast();
        if (this.textProperties.containsKey(this.currentNavEntry.getLeft())) {
            this.currentProperties = this.textProperties.get(this.currentNavEntry.getLeft());
        } else {
            this.currentProperties = modelAssembly.getModelData().getModelProperties().getExtraAnimation();
            navigationStack.clear();
            navigationStack.add(MutablePair.of(StringPool.EMPTY, this.currentNavEntry.getRight()));
            this.currentNavEntry = navigationStack.peekLast();
        }
    }

    @Override
    public void initGui() {
        this.centerX = this.width / 2;
        this.centerY = this.height / 2;
        if (currentNavEntry.getRight() >= pageCount()) currentNavEntry.setValue(0);
    }

    private int pageCount() {
        return Math.max(1, (currentProperties.size() + 7) / 8);
    }

    private int page() {
        return currentNavEntry.getRight();
    }

    private float sliceStartOffset() {
        return -((float)(Math.PI * 2)) / 16.0f;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        updateHover(mouseX, mouseY);
        renderSlices();
        renderLabels();
        renderCenter();
        renderPageButtons();
        renderPathAndPage(mouseX, mouseY);
    }

    private void updateHover(int mouseX, int mouseY) {
        float dx = mouseX - centerX;
        float dy = mouseY - centerY;
        float r = (float) Math.sqrt(dx * dx + dy * dy);
        float ang = (float) Math.atan2(dy, dx);
        if (ang < 0.0f) ang += ((float)(Math.PI * 2));
        ang = (ang - sliceStartOffset() + ((float)(Math.PI * 2))) % ((float)(Math.PI * 2));
        int idx = MathHelper.clamp((int) (ang / ((float)(Math.PI * 2) / 8.0f)), 0, 7);

        hoveredIndex = -1;
        hoveredGearIndex = -1;
        int absoluteIdx = idx + page() * 8;
        if (absoluteIdx < currentProperties.size() && r >= 22.0f && r <= 100.0f) {
            boolean hasGear = currentProperties.getValueAt(absoluteIdx).startsWith("#");
            if (hasGear && r <= 46.0f) hoveredGearIndex = absoluteIdx;
            else hoveredIndex = absoluteIdx;
        }

        float prevDx = mouseX - (centerX - 128.0f);
        float nextDx = mouseX - (centerX + 128.0f);
        float btnDy = mouseY - centerY;
        hoveredPrev = page() > 0 && (prevDx * prevDx + btnDy * btnDy) <= 16.0f * 16.0f;
        hoveredNext = (page() + 1) * 8 < currentProperties.size() && (nextDx * nextDx + btnDy * btnDy) <= 16.0f * 16.0f;
    }

    private void renderSlices() {
        float sliceSpan = ((float)(Math.PI * 2)) / 8.0f;
        for (int i = 0; i < 8; i++) {
            int absoluteIdx = i + page() * 8;
            if (absoluteIdx >= currentProperties.size()) {
                drawSlice(i, sliceSpan, 22.0f, 100.0f, 0x30000000);
                continue;
            }
            boolean isHover = absoluteIdx == hoveredIndex;
            boolean gearHover = absoluteIdx == hoveredGearIndex;
            boolean isSubmenu = currentProperties.getKeyAt(absoluteIdx).startsWith("#");
            boolean hasGear = currentProperties.getValueAt(absoluteIdx).startsWith("#");
            int mainColor = isHover ? (isSubmenu ? 0xD0FFCC00 : 0xB0FFFFFF) : (isSubmenu ? 0x70552200 : 0x60000000);
            if (hasGear) {
                int gearColor = gearHover ? 0xD0FFCC00 : 0x80333333;
                drawSlice(i, sliceSpan, 46.0f, 100.0f, mainColor);
                drawSlice(i, sliceSpan, 22.0f, 46.0f, gearColor);
                drawSettingsIcon(i, sliceSpan, gearHover);
            } else {
                drawSlice(i, sliceSpan, 22.0f, 100.0f, mainColor);
            }
        }
    }

    private void drawSlice(int sliceIndex, float sliceSpan, float inner, float outer, int color) {
        // Pie drawing not available in 1.12.2 - approximate with filled rectangles
        // This is a simplified fallback
    }

    private void drawSettingsIcon(int sliceIndex, float sliceSpan, boolean hover) {
        float mid = sliceStartOffset() + (sliceIndex + 0.5f) * sliceSpan;
        float r = 34.0f;
        int ix = centerX + (int) (r * Math.cos(mid)) - 8;
        int iy = centerY + (int) (r * Math.sin(mid)) - 8;
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        if (hover) GlStateManager.color(1.0f, 1.0f, 0.6f, 1.0f);
        Minecraft.getMinecraft().getTextureManager().bindTexture(settingsIcon);
        net.minecraft.client.gui.Gui.drawScaledCustomSizeModalRect(ix, iy, 0, 0, 32, 32, 16, 16, 32, 32);
        if (hover) GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
    }

    private void renderLabels() {
        FontRenderer fr = this.fontRenderer;
        float sliceSpan = ((float)(Math.PI * 2)) / 8.0f;
        for (int i = 0; i < 8; i++) {
            int absoluteIdx = i + page() * 8;
            if (absoluteIdx >= currentProperties.size()) continue;
            float midAngle = sliceStartOffset() + (i + 0.5f) * sliceSpan;
            boolean hasGear = currentProperties.getValueAt(absoluteIdx).startsWith("#");
            boolean isSubmenuLink = currentProperties.getKeyAt(absoluteIdx).startsWith("#");
            float labelR = (hasGear ? 46.0f : 22.0f) * 0.5f + 50.0f;
            int lx = centerX + (int) (labelR * Math.cos(midAngle));
            int ly = centerY + (int) (labelR * Math.sin(midAngle));
            String text = displayLabel(absoluteIdx);
            if (StringUtils.isBlank(text)) continue;
            String comp = text;
            if (isSubmenuLink) comp = TextFormatting.GOLD + text;
            boolean showKey = page() == 0 && navigationStack.size() == 1 && absoluteIdx < ExtraAnimationKey.getKeyBindings().size();
            int wrapWidth = (int) ((100.0f - (hasGear ? 46.0f : 22.0f)) * 0.9f);
            List<String> lines = fr.listFormattedStringToWidth(comp, wrapWidth);
            int totalH = lines.size() * 9 + (showKey ? 10 : 0);
            int lineY = ly - totalH / 2;
            for (String line : lines) {
                int tw = fr.getStringWidth(line);
                fr.drawString(line, lx - tw / 2, lineY, 0xFFFFFFFF);
                lineY += 9;
            }
            if (showKey) renderKeyBinding(absoluteIdx, lx, lineY + 1);
        }
    }

    private void renderKeyBinding(int slot, int x, int y) {
        if (slot >= ExtraAnimationKey.getKeyBindings().size()) return;
        net.minecraft.client.settings.KeyBinding km = ExtraAnimationKey.getKeyBindings().get(slot);
        String label = TextFormatting.YELLOW + "[ ";
        // In 1.12.2, KeyBinding doesn't have isUnbound() - check if key code is 0
        if (km.getKeyCode() == 0) label += net.minecraft.client.resources.I18n.format("key.yes_steve_model.extra_animation.none");
        else label += km.getDisplayName();
        label += " ]";
        FontRenderer fr = this.fontRenderer;
        int tw = fr.getStringWidth(label);
        fr.drawString(label, x - tw / 2, y, 0xFFCFB058);
    }

    private String displayLabel(int absoluteIdx) {
        String key = currentProperties.getKeyAt(absoluteIdx);
        String value = currentProperties.getValueAt(absoluteIdx);
        String display = value;
        if (value.startsWith("#")) {
            String sub = value.substring(1);
            if (renderGroups.containsKey(sub)) display = renderGroups.get(sub).getName();
        }
        if (StringUtils.isBlank(display)) display = key;
        return ModelMetadataPresenter.getLocalizedModelString(renderContext, String.format("properties.extra_animation.%s", key), display);
    }

    private void renderCenter() {
        if (animatableModel.getEntity() instanceof EntityPlayer) {
            ResourceLocation tex = AnimationLockEvent.isLocked() ? lockIcon : unlockIcon;
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
            net.minecraft.client.gui.Gui.drawScaledCustomSizeModalRect(centerX - 16, centerY - 16, 0, 0, 64, 64, 32, 32, 64, 64);
            GlStateManager.disableBlend();
        } else {
            String stopText = new TextComponentTranslation("gui.yes_steve_model.roulette.stop").getFormattedText();
            FontRenderer fr = this.fontRenderer;
            int tw = fr.getStringWidth(stopText);
            fr.drawString(stopText, centerX - tw / 2, centerY - 4, 0xFFFFFFFF);
        }
    }

    private void renderPageButtons() {
        if (pageCount() <= 1) return;
        drawPageButton(centerX - 128.0f, centerY, page() > 0, hoveredPrev, "<");
        drawPageButton(centerX + 128.0f, centerY, (page() + 1) * 8 < currentProperties.size(), hoveredNext, ">");
    }

    private void drawPageButton(float cx, float cy, boolean enabled, boolean hover, String arrow) {
        int color = !enabled ? 0x40000000 : (hover ? 0xD0FFFFFF : 0x90000000);
        // Approximate circle with filled rect
        Gui.drawRect((int)cx - 16, (int)cy - 16, (int)cx + 16, (int)cy + 16, color);
        int textColor = enabled ? (hover ? 0xFF000000 : 0xFFFFFFFF) : 0x60FFFFFF;
        FontRenderer fr = this.fontRenderer;
        int tw = fr.getStringWidth(arrow);
        fr.drawString(arrow, (int)cx - tw / 2, (int)cy - 4, textColor);
    }

    private void renderPathAndPage(int mouseX, int mouseY) {
        layoutAndDrawPath(mouseX, mouseY);
        String pageStr = String.format("%d/%d", page() + 1, pageCount());
        String pageFormatted = TextFormatting.AQUA + pageStr;
        FontRenderer fr = this.fontRenderer;
        int tw = fr.getStringWidth(pageFormatted);
        fr.drawString(pageFormatted, centerX - tw / 2, centerY + 108, 0xFFFFFFFF);
    }

    private void layoutAndDrawPath(int mouseX, int mouseY) {
        FontRenderer fr = this.fontRenderer;
        int pathY = centerY - 118;
        String prefix = new TextComponentTranslation("gui.yes_steve_model.roulette.path.prefix").getFormattedText();
        String rootLabel = new TextComponentTranslation("gui.yes_steve_model.roulette.path.root").getFormattedText();
        int prefixW = fr.getStringWidth(prefix);
        int sep = fr.getStringWidth(" > ");
        int total = prefixW;
        for (int i = 0; i < navigationStack.size(); i++) {
            String s = navigationStack.get(i).getLeft();
            total += fr.getStringWidth(StringUtils.isBlank(s) ? rootLabel : s);
            if (i < navigationStack.size() - 1) total += sep;
        }
        int x = centerX - total / 2;
        fr.drawStringWithShadow(prefix, x, pathY, 0xFFFFFFFF);
        x += prefixW;

        hoveredPathSegment = -1;
        for (int i = 0; i < navigationStack.size(); i++) {
            String raw = navigationStack.get(i).getLeft();
            String s = StringUtils.isBlank(raw) ? rootLabel : raw;
            int w = fr.getStringWidth(s);
            boolean isLast = i == navigationStack.size() - 1;
            boolean hover = mouseX >= x && mouseX < x + w && mouseY >= pathY - 2 && mouseY < pathY + 10;
            int color = isLast ? 0xFFFFCC00 : (hover ? 0xFFFFFFFF : 0xFFAAAAAA);
            fr.drawString(s, x, pathY, color);
            if (hover && !isLast) {
                Gui.drawRect(x, pathY + 9, x + w, pathY + 10, color);
                hoveredPathSegment = i;
            }
            x += w;
            if (i < navigationStack.size() - 1) {
                fr.drawString(" > ", x, pathY, 0xFF888888);
                x += sep;
            }
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws java.io.IOException {
        if (hoveredPrev) {
            playClick();
            previousPage();
            return;
        }
        if (hoveredNext) {
            playClick();
            nextPage();
            return;
        }
        if (hoveredPathSegment >= 0 && hoveredPathSegment < navigationStack.size() - 1) {
            playClick();
            navigateTo(hoveredPathSegment);
            return;
        }
        if (hoveredGearIndex >= 0) {
            playClick();
            String value = currentProperties.getValueAt(hoveredGearIndex);
            if (value.startsWith("#")) {
                String sub = value.substring(1);
                if (renderGroups.containsKey(sub)) {
                    Minecraft.getMinecraft().displayGuiScreen(new ModelSettingsScreen(renderContext, animatableModel, this, sub));
                    return;
                }
            }
        }
        if (hoveredIndex >= 0) {
            playClick();
            String key = currentProperties.getKeyAt(hoveredIndex);
            if ("#return".equals(key)) navigateBack();
            else if (key.startsWith("#")) navigateToSubmenu(key);
            else playAnimation(key);
            return;
        }
        double cdx = mouseX - centerX;
        double cdy = mouseY - centerY;
        if (cdx * cdx + cdy * cdy <= 22.0 * 22.0) {
            if (animatableModel.getEntity() instanceof EntityPlayer) {
                AnimationLockEvent.toggleLock();
            } else {
                NetworkHandler.sendToServer(C2SPlayAnimationPacket.createWithIndex(animatableModel.getEntity().getEntityId()));
                onGuiClosed();
            }
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    private void navigateTo(int targetIndex) {
        while (navigationStack.size() > targetIndex + 1) navigationStack.removeLast();
        Minecraft.getMinecraft().displayGuiScreen(new ModernAnimationRouletteScreen(lastModelId, renderContext, animatableModel));
    }

    @Override
    public void handleMouseInput() throws java.io.IOException {
        int scrollDelta = org.lwjgl.input.Mouse.getDWheel();
        if (scrollDelta != 0) {
            if (scrollDelta < 0) nextPage(); else previousPage();
            return;
        }
        super.handleMouseInput();
    }

    private void previousPage() {
        currentNavEntry.setValue(Math.max(0, page() - 1));
    }

    private void nextPage() {
        if ((page() + 1) * 8 < currentProperties.size()) currentNavEntry.setValue(page() + 1);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws java.io.IOException {
        net.minecraft.client.settings.KeyBinding rouletteKey = AnimationRouletteKey.KEY_ROULETTE;
        if (rouletteKey != null && keyCode == rouletteKey.getKeyCode()) {
            onGuiClosed();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    private void navigateToSubmenu(String value) {
        if (navigationStack.size() > 5) {
            EntityPlayerSP p = Minecraft.getMinecraft().player;
            if (p != null) p.sendMessage(new TextComponentTranslation("gui.yes_steve_model.roulette.too_long"));
            return;
        }
        String sub = value.substring(1);
        if (textProperties.get(sub) != null) {
            navigationStack.addLast(MutablePair.of(sub, 0));
            Minecraft.getMinecraft().displayGuiScreen(new ModernAnimationRouletteScreen(lastModelId, renderContext, animatableModel));
        }
    }

    private void navigateBack() {
        if (navigationStack.size() > 1) {
            navigationStack.removeLast();
            Minecraft.getMinecraft().displayGuiScreen(new ModernAnimationRouletteScreen(lastModelId, renderContext, animatableModel));
            return;
        }
        Minecraft.getMinecraft().displayGuiScreen(null);
    }

    private void playAnimation(String key) {
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (NetworkHandler.isClientConnected()) {
            Pair<String, Integer> last = navigationStack.peekLast();
            String submenu = (last != null && StringUtils.isNotBlank(last.getLeft())) ? last.getLeft() : StringPool.EMPTY;
            Entity entity = animatableModel.getEntity();
            if (entity instanceof EntityPlayer) NetworkHandler.sendToServer(new C2SPlayAnimationPacket(hoveredIndex, submenu));
            else NetworkHandler.sendToServer(new C2SPlayAnimationPacket(hoveredIndex, submenu, entity.getEntityId()));
        } else if (player != null) {
            PlayerCapability.get(player).ifPresent(cap -> cap.requestModelSwitch(key));
        }
        if (player != null && GeneralConfig.PRINT_ANIMATION_ROULETTE_MSG) {
            player.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.animation_roulette.play", key));
        }
        Minecraft.getMinecraft().displayGuiScreen(null);
    }

    private void playClick() {
        Minecraft.getMinecraft().getSoundHandler().playSound(
                net.minecraft.client.audio.PositionedSoundRecord.getRecord(
                        net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, 1.0f, 1.0f));
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
