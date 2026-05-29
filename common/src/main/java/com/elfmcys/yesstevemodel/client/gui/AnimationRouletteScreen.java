package com.elfmcys.yesstevemodel.client.gui;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.event.AnimationLockEvent;
import com.elfmcys.yesstevemodel.client.gui.button.AnimationSlider;
import com.elfmcys.yesstevemodel.client.gui.button.ConfigCheckBox;
import com.elfmcys.yesstevemodel.client.gui.button.FlatColorButton;
import com.elfmcys.yesstevemodel.client.gui.button.FlatIconButton;
import com.elfmcys.yesstevemodel.client.gui.custom.AbstractConfig;
import com.elfmcys.yesstevemodel.client.gui.custom.ExtraAnimationButtons;
import com.elfmcys.yesstevemodel.client.gui.custom.configs.CheckboxConfig;
import com.elfmcys.yesstevemodel.client.gui.custom.configs.RadioConfig;
import com.elfmcys.yesstevemodel.client.gui.custom.configs.RangeConfig;
import com.elfmcys.yesstevemodel.client.input.AnimationRouletteKey;
import com.elfmcys.yesstevemodel.client.input.ExtraAnimationKey;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.config.GeneralConfig;
import com.elfmcys.yesstevemodel.config.ServerConfig;
import com.elfmcys.yesstevemodel.geckolib3.core.AnimatableEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.geckolib3.resource.GeckoLibCache;
import com.elfmcys.yesstevemodel.molang.parser.ParseException;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.C2SPlayAnimationPacket;
import com.elfmcys.yesstevemodel.network.message.C2SRequestExecuteMolangPacket;
import com.elfmcys.yesstevemodel.resource.models.ModelProperties;
import com.elfmcys.yesstevemodel.util.data.OrderedStringMap;
import com.google.common.collect.Lists;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.*;
import java.util.function.Consumer;

public class AnimationRouletteScreen extends GuiScreen {

    private static final String SUBMENU_PREFIX = "#";
    private static final String RETURN_KEY = "#return";
    private static final String CONFIG_TITLE_FORMAT = "properties.extra_animation_buttons.%s.config_forms.%d.title";
    private static final String CONFIG_DESC_FORMAT = "properties.extra_animation_buttons.%s.config_forms.%d.description";
    private static final String CONFIG_LABEL_FORMAT = "properties.extra_animation_buttons.%s.config_forms.%d.labels.%d";

    private static final LinkedList<Pair<String, Integer>> navigationStack = Lists.newLinkedList();
    private static String lastModelId = StringPool.EMPTY;

    private int centerX;
    private int centerY;
    private int hoveredIndex;
    private int hoveredConfigIndex;
    private ExtraAnimationButtons currentConfigGroup;
    private Pair<String, Integer> currentNavEntry;
    private int configScrollOffset;
    private int maxConfigScroll;

    @Nullable
    private FlatColorButton scrollUpButton;
    @Nullable
    private FlatColorButton scrollDownButton;

    private final OrderedStringMap<String, String> currentProperties;
    private final Map<String, ExtraAnimationButtons> renderGroups;
    private final Map<String, OrderedStringMap<String, String>> textProperties;
    private final ModelProperties timingConfig;
    private final AnimatableEntity<?> animatableModel;
    private final ModelAssembly renderContext;

    // Track special widgets (ISpecialWidget) separately for scissored rendering
    private final List<GuiButton> specialWidgets = new ArrayList<>();
    private final List<GuiButton> normalWidgets = new ArrayList<>();

    public AnimationRouletteScreen(Map<String, ExtraAnimationButtons> map, Map<String, OrderedStringMap<String, String>> map2, ModelAssembly modelAssembly, AnimatableEntity<?> animatableEntity) {
        this.hoveredIndex = -1;
        this.hoveredConfigIndex = -1;
        this.currentConfigGroup = null;
        this.configScrollOffset = 0;
        this.maxConfigScroll = 0;
        this.renderContext = modelAssembly;
        this.timingConfig = modelAssembly.getModelData().getModelProperties();
        this.animatableModel = animatableEntity;
        this.textProperties = map2;
        this.renderGroups = map;
        this.currentNavEntry = navigationStack.peekLast();
        if (this.currentNavEntry != null && this.textProperties.containsKey(this.currentNavEntry.getLeft())) {
            this.currentProperties = this.textProperties.get(this.currentNavEntry.getLeft());
            return;
        }
        this.currentProperties = this.timingConfig.getExtraAnimation();
        navigationStack.clear();
        navigationStack.add(MutablePair.of(StringPool.EMPTY, Integer.valueOf(this.currentNavEntry == null ? 0 : this.currentNavEntry.getRight().intValue())));
        this.currentNavEntry = navigationStack.peekLast();
    }

    public AnimationRouletteScreen(String str, ModelAssembly modelAssembly, AnimatableEntity<?> animatableEntity) {
        this.hoveredIndex = -1;
        this.hoveredConfigIndex = -1;
        this.currentConfigGroup = null;
        this.configScrollOffset = 0;
        this.maxConfigScroll = 0;
        this.renderContext = modelAssembly;
        this.timingConfig = modelAssembly.getModelData().getModelProperties();
        this.animatableModel = animatableEntity;
        this.textProperties = this.timingConfig.getExtraAnimationClassify();
        this.renderGroups = this.timingConfig.getExtraAnimationButtons();
        if (!lastModelId.equals(str)) {
            navigationStack.clear();
            lastModelId = str;
        }
        if (navigationStack.isEmpty()) {
            navigationStack.add(MutablePair.of(StringPool.EMPTY, 0));
        }
        this.currentNavEntry = navigationStack.peekLast();
        if (this.textProperties.containsKey(this.currentNavEntry.getLeft())) {
            this.currentProperties = this.textProperties.get(this.currentNavEntry.getLeft());
            return;
        }
        this.currentProperties = this.timingConfig.getExtraAnimation();
        navigationStack.clear();
        navigationStack.add(MutablePair.of(StringPool.EMPTY, this.currentNavEntry.getRight()));
        this.currentNavEntry = navigationStack.peekLast();
    }

    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        this.specialWidgets.clear();
        this.normalWidgets.clear();

        this.centerX = (this.width / 2) - 70;
        this.centerY = (this.height / 2) - 8;

        if (this.currentProperties.size() < (this.currentNavEntry.getRight().intValue() * 8) + 1) {
            this.currentNavEntry.setValue(0);
        }
        if (this.currentProperties.size() <= this.hoveredIndex) {
            this.hoveredIndex = 0;
        }

        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (player instanceof EntityPlayer) {
            addButtonNormal(new FlatColorButton(this.centerX - 20, this.centerY - 10, 40, 20,
                    AnimationLockEvent.isLocked() ? I18n.format("gui.yes_steve_model.roulette.lock_on") : I18n.format("gui.yes_steve_model.roulette.lock_off"),
                    AnimationLockEvent::toggleLock));
        } else {
            addButtonNormal(new FlatColorButton(this.centerX - 20, this.centerY - 10, 40, 20,
                    I18n.format("gui.yes_steve_model.roulette.stop"), () -> {
                NetworkHandler.sendToServer(C2SPlayAnimationPacket.createWithIndex(this.animatableModel.getEntity().getEntityId()));
                onGuiClosed();
            }));
        }

        addButtonNormal(new FlatColorButton(this.centerX + 125, this.centerY - 102, 30, 30, "<", this::previousPage));
        addButtonNormal(new FlatColorButton(this.centerX + 240, this.centerY - 102, 30, 30, ">", this::nextPage));
        addButtonNormal(new FlatColorButton(this.centerX + 125, this.centerY - 70, 145, 22,
                I18n.format("gui.yes_steve_model.model.return"), this::navigateBack));

        if (this.currentConfigGroup != null) {
            this.scrollUpButton = new FlatColorButton(this.centerX + 242, this.centerY - 46, 28, 60, "↑", () -> {
                scrollConfigUp(50);
                if (this.configScrollOffset == 0 && this.scrollUpButton != null) {
                    this.scrollUpButton.enabled = false;
                }
                if (this.scrollDownButton != null) {
                    this.scrollDownButton.enabled = true;
                }
            });
            this.scrollDownButton = new FlatColorButton(this.centerX + 242, this.centerY + 50, 28, 60, "↓", () -> {
                scrollConfigDown(50);
                if (this.configScrollOffset == this.maxConfigScroll && this.scrollDownButton != null) {
                    this.scrollDownButton.enabled = false;
                }
                if (this.scrollUpButton != null) {
                    this.scrollUpButton.enabled = true;
                }
            });
            addButtonSpecial(this.scrollUpButton);
            addButtonSpecial(this.scrollDownButton);

            int[] iArr = {-46};
            int[] iArr2 = {0};
            for (AbstractConfig config : this.currentConfigGroup.getConfigForms()) {
                renderConfigFormItem(config, iArr, iArr2);
            }
        }
    }

    private void addButtonNormal(GuiButton button) {
        this.buttonList.add(button);
        this.normalWidgets.add(button);
    }

    private void addButtonSpecial(GuiButton button) {
        this.buttonList.add(button);
        this.specialWidgets.add(button);
    }

    private void renderConfigFormItem(AbstractConfig abstractConfig, int[] iArr, int[] iArr2) {
        if (abstractConfig instanceof CheckboxConfig) {
            CheckboxConfig config = (CheckboxConfig) abstractConfig;
            executeExpression(abstractConfig.getValue(), str -> {
                Minecraft.getMinecraft().addScheduledTask(() -> {
                    addButtonSpecial(createCheckbox(config, str, iArr, iArr2));
                    iArr[0] = iArr[0] + 14;
                    iArr2[0] = iArr2[0] + 1;
                    this.maxConfigScroll = Math.max(0, iArr[0] - 110);
                });
            });
        }
        if (abstractConfig instanceof RangeConfig) {
            RangeConfig config = (RangeConfig) abstractConfig;
            executeExpression(abstractConfig.getValue(), str2 -> {
                Minecraft.getMinecraft().addScheduledTask(() -> {
                    addButtonSpecial(createSlider(config, str2, iArr, iArr2));
                    iArr[0] = iArr[0] + 17;
                    iArr2[0] = iArr2[0] + 1;
                    this.maxConfigScroll = Math.max(0, iArr[0] - 110);
                });
            });
        }
        if (abstractConfig instanceof RadioConfig) {
            RadioConfig config = (RadioConfig) abstractConfig;
            executeExpression(abstractConfig.getValue(), str3 -> {
                Minecraft.getMinecraft().addScheduledTask(() -> {
                    renderRadioGroup(config, str3, iArr, iArr2);
                });
            });
        }
    }

    private void renderRadioGroup(RadioConfig radioConfig, String str, int[] iArr, int[] iArr2) {
        FontRenderer font = this.fontRenderer;
        int iRound = Math.round(parseFloatValue(str));
        OrderedStringMap<String, String> orderedStringMap = radioConfig.getLabels();
        if (iRound < 0 || orderedStringMap.size() < iRound) {
            iRound = 0;
        }
        int iMax = 0;
        int i = 0;
        Iterator<String> it = orderedStringMap.getKeys().iterator();
        while (it.hasNext()) {
            iMax = Math.max(iMax, font.getStringWidth(ModelMetadataPresenter.getLocalizedModelString(this.renderContext, String.format(CONFIG_LABEL_FORMAT, this.currentConfigGroup.getId(), Integer.valueOf(iArr2[0]), Integer.valueOf(i)), it.next())) + 16);
            i++;
        }
        if (iMax == 0) {
            iMax = 115;
        }
        int iMax2 = Math.max(1, 115 / iMax);
        String title = ModelMetadataPresenter.getLocalizedModelString(this.renderContext, String.format(CONFIG_TITLE_FORMAT, this.currentConfigGroup.getId(), Integer.valueOf(iArr2[0])), radioConfig.getTitle());
        String desc = ModelMetadataPresenter.getLocalizedModelString(this.renderContext, String.format(CONFIG_DESC_FORMAT, this.currentConfigGroup.getId(), Integer.valueOf(iArr2[0])), radioConfig.getDescription());

        int size = ((((orderedStringMap.size() - 1) / iMax2) + 1) * 14) + 14;
        FlatIconButton iconButton = new FlatIconButton(this.centerX + 125, this.centerY + iArr[0], size, title);
        addButtonSpecial(iconButton);

        int rowY = iArr[0] + 14;
        int idx = 0;
        while (idx < orderedStringMap.size()) {
            String label = ModelMetadataPresenter.getLocalizedModelString(this.renderContext, String.format(CONFIG_LABEL_FORMAT, this.currentConfigGroup.getId(), Integer.valueOf(iArr2[0]), Integer.valueOf(idx)), orderedStringMap.getKeyAt(idx));
            String str4 = orderedStringMap.getValueAt(idx);
            boolean isSelected = iRound == idx;
            int iRound2 = Math.round(110.0f / iMax2);
            ConfigCheckBox configCheckBox = new ConfigCheckBox(this.centerX + 127 + (iRound2 * (idx % iMax2)), this.centerY + rowY, iRound2, label, bool -> {
                executeExpression(str4, null);
                if (!GeckoLibCache.isRoamingVariableAssignment(str4) && NetworkHandler.isClientConnected() && !ServerConfig.LOW_BANDWIDTH_USAGE) {
                    NetworkHandler.sendToServer(new C2SRequestExecuteMolangPacket(str4, this.animatableModel.getEntity().getEntityId()));
                }
                initGui();
            });
            configCheckBox.setStateTriggered(isSelected);
            addButtonSpecial(configCheckBox);
            if (idx % iMax2 == iMax2 - 1) {
                rowY += 14;
            }
            idx++;
        }
        iArr[0] = iArr[0] + size + 3;
        iArr2[0] = iArr2[0] + 1;
        this.maxConfigScroll = Math.max(0, iArr[0] - 110);
    }

    @NotNull
    private AnimationSlider createSlider(RangeConfig rangeConfig, String str, int[] iArr, int[] iArr2) {
        String title = ModelMetadataPresenter.getLocalizedModelString(this.renderContext, String.format(CONFIG_TITLE_FORMAT, this.currentConfigGroup.getId(), Integer.valueOf(iArr2[0])), rangeConfig.getTitle());
        String desc = ModelMetadataPresenter.getLocalizedModelString(this.renderContext, String.format(CONFIG_DESC_FORMAT, this.currentConfigGroup.getId(), Integer.valueOf(iArr2[0])), rangeConfig.getDescription());
        AnimationSlider animationSlider = new AnimationSlider(this.centerX + 125, this.centerY + iArr[0], title, parseFloatValue(str), this.animatableModel, rangeConfig.getValue(), rangeConfig.getStep(), rangeConfig.getMin(), rangeConfig.getMax());
        return animationSlider;
    }

    @NotNull
    private ConfigCheckBox createCheckbox(CheckboxConfig checkboxConfig, String str, int[] iArr, int[] iArr2) {
        String title = ModelMetadataPresenter.getLocalizedModelString(this.renderContext, String.format(CONFIG_TITLE_FORMAT, this.currentConfigGroup.getId(), Integer.valueOf(iArr2[0])), checkboxConfig.getTitle());
        String desc = ModelMetadataPresenter.getLocalizedModelString(this.renderContext, String.format(CONFIG_DESC_FORMAT, this.currentConfigGroup.getId(), Integer.valueOf(iArr2[0])), checkboxConfig.getDescription());
        float parsedValue = parseFloatValue(str);
        ConfigCheckBox configCheckBox = new ConfigCheckBox(this.centerX + 125, this.centerY + iArr[0], title, bool -> {
            String str2 = checkboxConfig.getValue() + "=" + (bool.booleanValue() ? "1" : "0");
            executeExpression(str2, null);
            if (!GeckoLibCache.isRoamingVariableAssignment(str2) && NetworkHandler.isClientConnected() && !ServerConfig.LOW_BANDWIDTH_USAGE) {
                NetworkHandler.sendToServer(new C2SRequestExecuteMolangPacket(str2, this.animatableModel.getEntity().getEntityId()));
            }
        });
        configCheckBox.setStateTriggered(parsedValue > 0.0f);
        return configCheckBox;
    }

    private float parseFloatValue(String str) {
        float value;
        if ("null".equals(str)) {
            value = 0.0f;
        } else if (NumberUtils.isParsable(str)) {
            value = Float.parseFloat(str);
        } else if (BooleanUtils.toBooleanObject(str) != null) {
            value = BooleanUtils.toBoolean(str) ? 1.0f : 0.0f;
        } else {
            value = 0.0f;
        }
        return value;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        FontRenderer font = this.fontRenderer;

        // Navigation path
        String pathStr = StringUtils.joinWith(" > ", navigationStack.stream().map(Pair::getLeft).toArray());
        String pathText = I18n.format("gui.yes_steve_model.roulette.path", pathStr);
        int pathWidth = font.getStringWidth(pathText);
        font.drawString(pathText, this.centerX + 195 - pathWidth / 2, this.centerY - 100, 16777215);

        renderRadialBackground(mouseX, mouseY);
        renderRadialButtons();
        renderPageInfo();

        // Draw normal widgets
        for (GuiButton button : this.normalWidgets) {
            button.drawButton(Minecraft.getMinecraft(), mouseX, mouseY, partialTick);
        }

        // Draw special widgets (scissored, with scroll offset)
        int scrolledMouseY;
        enableScissor(0, this.centerY - 46, this.width, this.centerY + 110);
        if (mouseY < this.centerY - 46 || this.centerY + 110 < mouseY) {
            scrolledMouseY = -1000;
        } else {
            scrolledMouseY = mouseY + this.configScrollOffset;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0f, -this.configScrollOffset, 0.0f);
        for (GuiButton button : this.specialWidgets) {
            button.drawButton(Minecraft.getMinecraft(), mouseX, scrolledMouseY, partialTick);
        }
        GlStateManager.popMatrix();
        disableScissor();

        renderHoverTooltip(mouseX, scrolledMouseY);
    }

    private void enableScissor(int x, int y, int x2, int y2) {
        Minecraft mc = Minecraft.getMinecraft();
        int scaleFactor = new net.minecraft.client.gui.ScaledResolution(mc).getScaleFactor();
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        org.lwjgl.opengl.GL11.glScissor(x * scaleFactor, mc.displayHeight - y2 * scaleFactor, (x2 - x) * scaleFactor, (y2 - y) * scaleFactor);
    }

    private void disableScissor() {
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
    }

    private void renderHoverTooltip(int mouseX, int mouseY) {
        if (-1 < this.hoveredIndex && this.hoveredIndex < this.currentProperties.size()) {
            String str = ModelMetadataPresenter.getLocalizedModelString(this.renderContext, String.format("properties.extra_animation.%s.desc", this.currentProperties.getKeyAt(this.hoveredIndex)), StringPool.EMPTY);
            if (StringUtils.isNotBlank(str)) {
                List<String> lines = this.fontRenderer.listFormattedStringToWidth(str, 240);
                net.minecraftforge.fml.client.config.GuiUtils.drawHoveringText(
                        lines, mouseX, mouseY, this.width, this.height, -1, this.fontRenderer);
            }
        }
    }

    private void executeExpression(String str, @Nullable Consumer<String> consumer) {
        try {
            this.animatableModel.executeExpression(GeckoLibCache.parseSimpleExpression(str), true, false, consumer);
        } catch (ParseException e) {
            YesSteveModel.LOGGER.error(e);
        }
    }

    private void renderPageInfo() {
        Gui.drawRect(this.centerX + 157, this.centerY - 87, this.centerX + 238, this.centerY - 72, -822083584);
        String pageText = String.format("%d/%d", Integer.valueOf(this.currentNavEntry.getRight().intValue() + 1), Integer.valueOf(((this.currentProperties.size() - 1) / 8) + 1));
        int pageWidth = this.fontRenderer.getStringWidth(pageText);
        this.fontRenderer.drawString(pageText, this.centerX + 197 - pageWidth / 2, this.centerY - 83, 0x55FF); // AQUA color
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int delta = Mouse.getEventDWheel();
        if (delta != 0) {
            int mouseX = Mouse.getEventX() * this.width / Minecraft.getMinecraft().displayWidth;
            int mouseY = this.height - Mouse.getEventY() * this.height / Minecraft.getMinecraft().displayHeight - 1;
            if (delta < 0) {
                if (mouseX < this.centerX + 110) {
                    nextPage();
                    return;
                }
                scrollConfigDown(20);
            } else if (delta > 0) {
                if (mouseX < this.centerX + 110) {
                    previousPage();
                    return;
                }
                scrollConfigUp(20);
            }
        }
    }

    private void previousPage() {
        this.currentNavEntry.setValue(Integer.valueOf(Math.max(0, this.currentNavEntry.getRight().intValue() - 1)));
        initGui();
    }

    private void nextPage() {
        if (this.currentProperties.size() > (this.currentNavEntry.getRight().intValue() + 1) * 8) {
            this.currentNavEntry.setValue(Integer.valueOf(this.currentNavEntry.getRight().intValue() + 1));
            initGui();
        }
    }

    private void scrollConfigUp(int i) {
        this.configScrollOffset = Math.max(0, this.configScrollOffset - i);
    }

    private void scrollConfigDown(int i) {
        this.configScrollOffset = Math.min(this.maxConfigScroll, this.configScrollOffset + i);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (-1 < this.hoveredIndex && this.hoveredIndex < this.currentProperties.size()) {
            Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            String str = this.currentProperties.getKeyAt(this.hoveredIndex);
            if (RETURN_KEY.equals(str)) {
                navigateBack();
            } else if (str.startsWith(SUBMENU_PREFIX)) {
                navigateToSubmenu(str);
            } else {
                playAnimation(str);
            }
        } else if (-1 < this.hoveredConfigIndex && this.hoveredConfigIndex < this.currentProperties.size()) {
            Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            String str2 = this.currentProperties.getValueAt(this.hoveredConfigIndex);
            if (str2.startsWith(SUBMENU_PREFIX)) {
                String subId = str2.substring(SUBMENU_PREFIX.length());
                if (this.renderGroups.containsKey(subId)) {
                    if (GeneralConfig.ROULETTE_SETTINGS_MODE == GeneralConfig.RouletteSettingsMode.CLASSIC) {
                        showConfigGroup(subId);
                    } else {
                        Minecraft.getMinecraft().displayGuiScreen(new rip.ysm.gui.ModelSettingsScreen(this.renderContext, this.animatableModel, this, subId));
                    }
                }
            }
        }

        // Handle button clicks with scroll offset for special widgets
        for (GuiButton btn : this.buttonList) {
            int btnMouseY = mouseY;
            if (this.specialWidgets.contains(btn)) {
                btnMouseY = mouseY + this.configScrollOffset;
            }
            if (btn.mousePressed(Minecraft.getMinecraft(), mouseX, btnMouseY)) {
                // Button was pressed
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == AnimationRouletteKey.KEY_ROULETTE.getKeyCode()) {
            onGuiClosed();
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    private void showConfigGroup(String str) {
        this.currentConfigGroup = this.renderGroups.get(str);
        this.configScrollOffset = 0;
        this.maxConfigScroll = 0;
        initGui();
    }

    private void playAnimation(String str) {
        EntityPlayerSP localPlayer = Minecraft.getMinecraft().player;
        if (NetworkHandler.isClientConnected()) {
            Pair<String, Integer> pairPeekLast = navigationStack.peekLast();
            String category = StringPool.EMPTY;
            if (pairPeekLast != null && StringUtils.isNotBlank(pairPeekLast.getLeft())) {
                category = pairPeekLast.getLeft();
            }
            Entity entity = this.animatableModel.getEntity();
            if (entity instanceof EntityPlayer) {
                NetworkHandler.sendToServer(new C2SPlayAnimationPacket(this.hoveredIndex, category));
            } else {
                NetworkHandler.sendToServer(new C2SPlayAnimationPacket(this.hoveredIndex, category, entity.getEntityId()));
            }
        } else if (localPlayer != null) {
            PlayerCapability.get(localPlayer).ifPresent(cap -> cap.requestModelSwitch(str));
        }
        if (localPlayer != null && GeneralConfig.PRINT_ANIMATION_ROULETTE_MSG) {
            localPlayer.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.animation_roulette.play", str));
        }
        Minecraft.getMinecraft().displayGuiScreen(null);
    }

    private void navigateToSubmenu(String str) {
        if (navigationStack.size() > 5) {
            EntityPlayerSP localPlayer = Minecraft.getMinecraft().player;
            if (localPlayer != null) {
                localPlayer.sendMessage(new TextComponentTranslation("gui.yes_steve_model.roulette.too_long"));
            }
            return;
        }
        String subId = str.substring(SUBMENU_PREFIX.length());
        if (this.textProperties.get(subId) != null) {
            navigationStack.addLast(MutablePair.of(subId, 0));
            Minecraft.getMinecraft().displayGuiScreen(new AnimationRouletteScreen(this.renderGroups, this.textProperties, this.renderContext, this.animatableModel));
        }
    }

    private void navigateBack() {
        if (navigationStack.size() > 1) {
            navigationStack.removeLast();
            Minecraft.getMinecraft().displayGuiScreen(new AnimationRouletteScreen(this.renderGroups, this.textProperties, this.renderContext, this.animatableModel));
            return;
        }
        Minecraft.getMinecraft().displayGuiScreen(null);
    }

    public static void setInitialSubmenu(String str) {
        navigationStack.clear();
        navigationStack.addLast(MutablePair.of(StringPool.EMPTY, 0));
        navigationStack.addLast(MutablePair.of(str, 0));
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private void renderRadialButtons() {
        FontRenderer font = this.fontRenderer;
        float angle = 0.3926991f;
        int size = this.currentProperties.size() - (this.currentNavEntry.getRight().intValue() * 8);
        for (int i = 0; i < Math.min(8, size); i++) {
            int iIntValue = i + (this.currentNavEntry.getRight().intValue() * 8);
            int iCos = (int) (this.centerX + (65 * MathHelper.cos(angle)));
            float fSin = this.centerY + (65 * MathHelper.sin(angle));
            int labelY = (int) (fSin - (9.0f / 2.0f));
            String str = this.currentProperties.getValueAt(iIntValue);
            boolean zStartsWith = this.currentProperties.getKeyAt(iIntValue).startsWith(SUBMENU_PREFIX);
            if (str.startsWith(SUBMENU_PREFIX)) {
                String subId = str.substring(SUBMENU_PREFIX.length());
                if (this.renderGroups.containsKey(subId)) {
                    str = this.renderGroups.get(subId).getName();
                    int iCos2 = (int) (this.centerX + (35 * MathHelper.cos(angle)));
                    float fSin2 = this.centerY + (35 * MathHelper.sin(angle));
                    String gearText = "⚙";
                    int gearWidth = font.getStringWidth(gearText);
                    font.drawString(gearText, iCos2 - gearWidth / 2, (int) (fSin2 - (9.0f / 2.0f)), 0xFFD700);
                }
            }
            if (StringUtils.isNoneBlank(str)) {
                renderWrappedLabel(ModelMetadataPresenter.getLocalizedModelString(this.renderContext, String.format("properties.extra_animation.%s", this.currentProperties.getKeyAt(iIntValue)), str), iCos, labelY, zStartsWith);
            } else {
                String fallback = ModelMetadataPresenter.getLocalizedModelString(this.renderContext, String.format("properties.extra_animation.%s", this.currentProperties.getKeyAt(iIntValue)), String.valueOf(iIntValue));
                int fallbackWidth = font.getStringWidth(fallback);
                font.drawString(fallback, iCos - fallbackWidth / 2, labelY - 8, 15986656);
            }
            if (this.currentNavEntry.getRight().intValue() == 0 && navigationStack.size() == 1) {
                renderKeyBindings(iIntValue, iCos, labelY);
            }
            angle += 0.7853982f;
        }
    }

    private void renderKeyBindings(int slotIndex, int x, int y) {
        FontRenderer font = this.fontRenderer;
        String keyText = "[ ";
        KeyBinding keyBinding = ExtraAnimationKey.KEY_BINDINGS.get(slotIndex);
        if (keyBinding.getKeyCode() == 0) {
            keyText += I18n.format("key.yes_steve_model.extra_animation.none");
        } else {
            keyText += keyBinding.getDisplayName();
        }
        keyText += " ]";
        int keyWidth = font.getStringWidth(keyText);
        font.drawString(keyText, x - keyWidth / 2, y + 4, 15986656);
    }

    private void renderWrappedLabel(String text, int x, int y, boolean isSubmenu) {
        FontRenderer font = this.fontRenderer;
        if (isSubmenu) {
            text = TextFormatting.RED + text;
        }
        List<String> lines = font.listFormattedStringToWidth(text, 50);
        int lineY = (y - (lines.size() * 9)) + 2;
        if (this.currentNavEntry.getRight().intValue() != 0 || navigationStack.size() > 1) {
            lineY += 9;
        }
        for (String line : lines) {
            int lineWidth = font.getStringWidth(line);
            font.drawString(line, x - lineWidth / 2, lineY, 15986656);
            lineY += 9;
        }
    }

    private void renderRadialBackground(int mouseX, int mouseY) {
        if (this.currentProperties.isEmpty()) {
            return;
        }
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

        Tessellator tesselator = Tessellator.getInstance();
        BufferBuilder builder = tesselator.getBuffer();
        builder.begin(7, DefaultVertexFormats.POSITION_COLOR);

        float pointerAngle = (float) MathHelper.atan2(mouseY - this.centerY, mouseX - this.centerX);
        if (pointerAngle < 0.0f) {
            pointerAngle = 6.2831855f + pointerAngle;
        }
        float pointerRadius = MathHelper.sqrt((float) ((mouseY - this.centerY) * (mouseY - this.centerY) + (mouseX - this.centerX) * (mouseX - this.centerX)));
        boolean hoveredAny = false;
        boolean hoveredConfig = false;

        for (int i = 0; i < Math.min(8, this.currentProperties.size() - (this.currentNavEntry.getRight().intValue() * 8)); i++) {
            float startAngle = ((6.2831855f / 8) * i) + 0.034906585f;
            float endAngle = ((6.2831855f / 8) * (i + 1)) - 0.034906585f;
            int iIntValue = i + (this.currentNavEntry.getRight().intValue() * 8);
            boolean isSubmenu = this.currentProperties.getValueAt(iIntValue).startsWith(SUBMENU_PREFIX);
            hoveredAny = checkRadialHover(startAngle, pointerAngle, endAngle, pointerRadius, hoveredAny, isSubmenu, i, builder);
            boolean isConfigSliceHovered = startAngle < pointerAngle && pointerAngle < endAngle && 20.0f < pointerRadius && pointerRadius < 50.0f;
            if (isSubmenu) {
                if (isConfigSliceHovered) {
                    drawRadialSegment(builder, 15.0f, 50.0f, startAngle, endAngle, -268382465);
                    hoveredConfig = true;
                    this.hoveredConfigIndex = iIntValue;
                } else {
                    drawRadialSegment(builder, 25.0f, 50.0f, startAngle, endAngle, 1879101183);
                }
            }
        }
        if (!hoveredAny) {
            this.hoveredIndex = -1;
        }
        if (!hoveredConfig) {
            this.hoveredConfigIndex = -1;
        }
        tesselator.draw();
        GlStateManager.disableBlend();
    }

    private boolean checkRadialHover(float startAngle, float pointerAngle, float endAngle, float pointerRadius, boolean alreadyHovered, boolean isSubmenu, int index, BufferBuilder bufferBuilder) {
        boolean isHovered = startAngle < pointerAngle && pointerAngle < endAngle && 50.0f < pointerRadius && pointerRadius < 100.0f;
        if (isHovered) {
            alreadyHovered = true;
            this.hoveredIndex = index + (this.currentNavEntry.getRight().intValue() * 8);
        }
        if (isHovered && index < this.currentProperties.size()) {
            if (isSubmenu) {
                drawRadialSegment(bufferBuilder, 50.0f, 115.0f, startAngle, endAngle, -251678464);
                drawRadialSegment(bufferBuilder, 25.0f, 50.0f, startAngle, endAngle, -1879048192);
            } else {
                drawRadialSegment(bufferBuilder, 25.0f, 115.0f, startAngle, endAngle, -251678464);
            }
        } else {
            drawRadialSegment(bufferBuilder, 25.0f, 105.0f, startAngle, endAngle, -1879048192);
        }
        return alreadyHovered;
    }

    private void drawRadialSegment(BufferBuilder bufferBuilder, float innerRadius, float outerRadius, float startAngle, float endAngle, int color) {
        float alpha = ((color >> 24) & 255) / 255.0f;
        float red = ((color >> 16) & 255) / 255.0f;
        float green = ((color >> 8) & 255) / 255.0f;
        float blue = (color & 255) / 255.0f;
        bufferBuilder.pos(this.centerX + (outerRadius * MathHelper.cos(startAngle)), this.centerY + (outerRadius * MathHelper.sin(startAngle)), 0.0f).color(red, green, blue, alpha).endVertex();
        bufferBuilder.pos(this.centerX + (innerRadius * MathHelper.cos(startAngle)), this.centerY + (innerRadius * MathHelper.sin(startAngle)), 0.0f).color(red, green, blue, alpha).endVertex();
        bufferBuilder.pos(this.centerX + (innerRadius * MathHelper.cos(endAngle)), this.centerY + (innerRadius * MathHelper.sin(endAngle)), 0.0f).color(red, green, blue, alpha).endVertex();
        bufferBuilder.pos(this.centerX + (outerRadius * MathHelper.cos(endAngle)), this.centerY + (outerRadius * MathHelper.sin(endAngle)), 0.0f).color(red, green, blue, alpha).endVertex();
    }
}
