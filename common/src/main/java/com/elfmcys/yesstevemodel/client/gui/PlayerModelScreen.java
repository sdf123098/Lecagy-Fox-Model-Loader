package com.elfmcys.yesstevemodel.client.gui;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.capability.AuthModelsCapability;
import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.capability.StarModelsCapability;
import com.elfmcys.yesstevemodel.client.ClientModelManager;
import com.elfmcys.yesstevemodel.client.entity.PlayerPreviewEntity;
import com.elfmcys.yesstevemodel.client.gui.button.*;
import com.elfmcys.yesstevemodel.client.input.PlayerModelToggleKey;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.client.renderer.ModelPreviewRenderer;
import com.elfmcys.yesstevemodel.client.renderer.RendererManager;
import com.elfmcys.yesstevemodel.config.GeneralConfig;
import com.elfmcys.yesstevemodel.config.ServerConfig;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.resource.models.AuthorInfo;
import com.elfmcys.yesstevemodel.resource.models.Metadata;
import com.elfmcys.yesstevemodel.resource.models.ModelPackData;
import com.elfmcys.yesstevemodel.util.FileTypeUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.common.Loader;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.client.resources.I18n;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.*;

public class PlayerModelScreen extends GuiScreen implements IGuiWidget {

    private static final String AUTHOR_SEARCH_PREFIX = "@";
    private static final String TAG_SEARCH_PREFIX = "#";

    private final HashSet<String> hiddenModels;
    private Map<String, ModelPackData> modelPackMap;
    private Map<String, ModelAssembly> filteredModels;
    private Map<String, ModelPackData> filteredPacks;
    private List<String> sortedModelKeys;
    private List<String> sortedPackKeys;

    public int guiLeft;
    public int guiTop;
    private int maxPage;

    private GuiTextField searchBox;

    private Category category;

    private static final PlayerPreviewEntity[] previewHolders = new PlayerPreviewEntity[10];
    private static final Object2IntMap<String> pageIndexMap = new Object2IntOpenHashMap();
    private static String currentPath = StringPool.EMPTY;

    static {
        for (int i = 0; i < previewHolders.length; i++) {
            previewHolders[i] = new PlayerPreviewEntity();
        }
    }

    public PlayerModelScreen() {
        this.hiddenModels = Sets.newHashSet();
        this.filteredModels = Maps.newHashMap();
        this.filteredPacks = Maps.newHashMap();
        this.category = Category.ALL;
        if (NetworkHandler.isClientConnected()) {
            this.hiddenModels.addAll(ServerConfig.CLIENT_NOT_DISPLAY_MODELS);
        }
        ClientModelManager.registerGuiWidget(this);
        this.modelPackMap = new Object2ReferenceOpenHashMap<>(ClientModelManager.getModelPackMap());
    }

    public ModelButton createModelButton(int x, int y, boolean isAuthLocked, PlayerPreviewEntity previewEntity, ModelAssembly modelAssembly) {
        return new ModelButton(x, y, isAuthLocked, previewEntity, modelAssembly);
    }

    public GuiScreen createTextureScreen(PlayerModelScreen other, String str, ModelAssembly modelAssembly) {
        if (GeneralConfig.TEXTURE_SCREEN_MODE == GeneralConfig.TextureScreenMode.MODERN) {
            return new rip.ysm.gui.ModernPlayerTextureScreen(other, str, modelAssembly);
        }
        return new PlayerTextureScreen(other, str, modelAssembly);
    }

    public GuiScreen createModelInfoScreen(PlayerModelScreen other, ModelAssembly modelAssembly) {
        if (GeneralConfig.MODEL_INFO_SCREEN_MODE == GeneralConfig.ModelInfoScreenMode.MODERN) {
            return new rip.ysm.gui.ModernModelInfoScreen(other, modelAssembly);
        }
        return new ModelInfoScreen(other, modelAssembly);
    }

    private Map<String, ModelAssembly> buildFilteredModelMap() {
        HashMap<String, ModelAssembly> map = Maps.newHashMap();
        if (StringUtils.isBlank(currentPath)) {
            map.putAll(ClientModelManager.getModelAssemblyMap());
        }
        ClientModelManager.getModelAssemblyMap().forEach((str, modelAssembly) -> {
            if (str.startsWith(currentPath)) {
                map.put(str, modelAssembly);
            }
            String str2 = FileTypeUtil.splitFileNameAndParentDir(str).getRight();
            if (StringUtils.isNotBlank(str2)) {
                ensurePackHierarchy(str2, this.modelPackMap);
            }
        });
        return map;
    }

    private static void ensurePackHierarchy(String str, Map<String, ModelPackData> map) {
        if (StringUtils.isBlank(str) || !str.contains("/")) {
            return;
        }
        String[] parts = str.split("/");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                sb.append(part).append("/");
                String key = sb.toString();
                map.putIfAbsent(key, new ModelPackData(key, FileTypeUtil.getFinalPathSegment(key), StringPool.EMPTY, null, null));
            }
        }
    }

    private Map<String, ModelPackData> buildFilteredPackMap() {
        HashMap<String, ModelPackData> map = Maps.newHashMap();
        if (StringUtils.isBlank(currentPath)) {
            return Maps.newHashMap(this.modelPackMap);
        }
        this.modelPackMap.forEach((str, data) -> {
            if (str.startsWith(currentPath)) {
                map.put(str, data);
            }
        });
        return map;
    }

    private void refreshModelList() {
        ClientModelManager.runPendingModelCallback();
        ClientModelManager.flushPendingModels();
        this.modelPackMap = new Object2ReferenceOpenHashMap<>(ClientModelManager.getModelPackMap());
        this.filteredModels = Maps.newHashMap();
        this.filteredPacks = Maps.newHashMap();
        EntityPlayerSP localPlayer = Minecraft.getMinecraft().player;
        if (localPlayer == null) return;

        if (this.category == Category.ALL) {
            this.filteredModels = buildFilteredModelMap();
            this.filteredPacks = buildFilteredPackMap();
        }
        if (this.category == Category.AUTH) {
            AuthModelsCapability.get(localPlayer).ifPresent(cap -> {
                for (Map.Entry<String, ModelAssembly> entry : ClientModelManager.getModelAssemblyMap().entrySet()) {
                    if (cap.containsModel(entry.getKey()) || !entry.getValue().getTextureRegistry().isAuthModel()) {
                        this.filteredModels.put(entry.getKey(), entry.getValue());
                    }
                }
            });
        }
        if (this.category == Category.STAR) {
            StarModelsCapability.get(localPlayer).ifPresent(cap2 -> {
                for (Map.Entry<String, ModelAssembly> entry : ClientModelManager.getModelAssemblyMap().entrySet()) {
                    if (cap2.containsModel(entry.getKey())) {
                        this.filteredModels.put(entry.getKey(), entry.getValue());
                    }
                }
            });
        }

        String lowerCase = (this.searchBox != null) ? this.searchBox.getText().toLowerCase(Locale.ENGLISH) : StringPool.EMPTY;
        if (StringUtils.isBlank(lowerCase)) {
            this.filteredModels.entrySet().removeIf(entry -> {
                String fileName = FileTypeUtil.splitFileNameAndParentDir(entry.getKey()).getLeft();
                String parentDir = FileTypeUtil.splitFileNameAndParentDir(entry.getKey()).getRight();
                return this.hiddenModels.contains(fileName) || !parentDir.equals(currentPath);
            });
            this.filteredPacks.entrySet().removeIf(entry2 -> !isDirectChild(currentPath, entry2.getKey()));
        } else {
            this.filteredModels.entrySet().removeIf(entry3 -> shouldFilterModel(FileTypeUtil.splitFileNameAndParentDir(entry3.getKey()).getLeft(), entry3.getValue(), lowerCase));
            this.filteredPacks.entrySet().removeIf(entry4 -> shouldFilterPack(FileTypeUtil.splitFileNameAndParentDir(entry4.getKey()).getLeft(), entry4.getValue(), lowerCase));
        }
        this.sortedModelKeys = Lists.newArrayList(this.filteredModels.keySet());
        this.sortedModelKeys.sort(String::compareTo);
        this.sortedPackKeys = Lists.newArrayList(this.filteredPacks.keySet());
        this.sortedPackKeys.sort(String::compareTo);
        this.maxPage = ((this.filteredModels.size() + this.filteredPacks.size()) - 1) / 10;
    }

    private boolean isDirectChild(String parent, String child) {
        if (parent.equals(child)) return false;
        if (!StringUtils.isBlank(parent)) {
            if (!child.startsWith(parent)) return false;
            String remainder = child.substring(parent.length());
            int slashIdx = remainder.indexOf('/');
            return slashIdx == remainder.length() - 1 && remainder.lastIndexOf('/') == slashIdx;
        }
        int slashIdx = child.indexOf('/');
        return slashIdx == child.length() - 1 && child.lastIndexOf('/') == slashIdx;
    }

    private boolean shouldFilterPack(String name, ModelPackData packData, String query) {
        if (StringUtils.isBlank(query)) return false;
        if (query.startsWith(TAG_SEARCH_PREFIX)) query = query.substring(TAG_SEARCH_PREFIX.length());
        if (name.toLowerCase(Locale.ENGLISH).contains(query)) return false;
        if (packData.getTranslations() != null) {
            if (ModelMetadataPresenter.getLocalizedString(packData, "name", packData.getName()).toLowerCase(Locale.ENGLISH).contains(query)) return false;
            String desc = packData.getDescription();
            return desc == null || !ModelMetadataPresenter.getLocalizedString(packData, "description", desc).toLowerCase(Locale.ENGLISH).contains(query);
        }
        return true;
    }

    private boolean shouldFilterModel(String name, ModelAssembly modelAssembly, String query) {
        if (this.hiddenModels.contains(name)) return true;
        if (StringUtils.isBlank(query)) return false;
        if (query.startsWith(TAG_SEARCH_PREFIX)) return true;
        if (query.startsWith(AUTHOR_SEARCH_PREFIX)) {
            String authorQuery = query.substring(AUTHOR_SEARCH_PREFIX.length());
            if (modelAssembly.getModelData() == null) return true;
            Metadata metadata = modelAssembly.getModelData().getExtraInfo();
            if (metadata != null) return matchesAuthorSearch(modelAssembly, authorQuery, metadata);
            return true;
        }
        if (name.toLowerCase(Locale.ENGLISH).contains(query)) return false;
        if (modelAssembly.getModelData() == null) return true;
        Metadata metadata = modelAssembly.getModelData().getExtraInfo();
        if (metadata != null) {
            if (ModelMetadataPresenter.getLocalizedModelString(modelAssembly, "metadata.name", metadata.getName()).toLowerCase(Locale.ENGLISH).contains(query) ||
                ModelMetadataPresenter.getLocalizedModelString(modelAssembly, "metadata.tips", metadata.getTips()).toLowerCase(Locale.ENGLISH).contains(query)) return false;
            return matchesAuthorSearch(modelAssembly, query, metadata);
        }
        return true;
    }

    public String getParentPath(String path) {
        if (path == null || path.isEmpty()) return StringPool.EMPTY;
        String p = path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        int idx = p.lastIndexOf('/');
        if (idx < 0) return StringPool.EMPTY;
        return p.substring(0, idx + 1);
    }

    private boolean matchesAuthorSearch(ModelAssembly modelAssembly, String query, Metadata metadata) {
        int i = 0;
        for (AuthorInfo author : metadata.getAuthors()) {
            if (ModelMetadataPresenter.getLocalizedModelString(modelAssembly, String.format("metadata.authors.%d.name", i), author.getName()).toLowerCase(Locale.ENGLISH).contains(query)) return false;
            i++;
        }
        return true;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        refreshModelList();
        if (getCurrentPage() > this.maxPage) resetCurrentPage();

        this.guiLeft = (this.width - 420) / 2;
        this.guiTop = (this.height - 235) / 2;

        String value = StringPool.EMPTY;
        boolean wasFocused = false;
        if (this.searchBox != null) {
            value = this.searchBox.getText();
            wasFocused = this.searchBox.isFocused();
        }
        this.searchBox = new GuiTextField(999, this.fontRenderer, this.guiLeft + 144, this.guiTop + 6, 140, 16);
        this.searchBox.setText(value);
        this.searchBox.setTextColor(15986656);
        this.searchBox.setFocused(wasFocused);
        this.searchBox.setCursorPositionEnd();

        this.buttonList.add(new IconButton(this.guiLeft + 5, this.guiTop + 5, 20, 20, 80, 16, () -> {
            if (Minecraft.getMinecraft().player != null) {
                PlayerCapability.get(Minecraft.getMinecraft().player).ifPresent(cap -> {
                    ModelAssembly ma = cap.getModelAssembly();
                    if (ma != null && ma.getModelData() != null && ma.getModelData().getExtraInfo() != null) {
                        Minecraft.getMinecraft().displayGuiScreen(createModelInfoScreen(this, ma));
                    }
                });
            }
        }).setTooltipText("gui.yes_steve_model.model.info"));

        this.buttonList.add(new IconButton(this.guiLeft + 28, this.guiTop + 5, 79, 20, 32, 16, () -> {
            if (Minecraft.getMinecraft().player != null) {
                PlayerCapability.get(Minecraft.getMinecraft().player).ifPresent(cap -> {
                    ModelAssembly ma = cap.getModelAssembly();
                    if (ma != null) {
                        Minecraft.getMinecraft().displayGuiScreen(createTextureScreen(this, cap.getModelId(), ma));
                    }
                });
            }
        }).setTooltipText("gui.yes_steve_model.model.texture"));

        this.buttonList.add(new ModIconButton(this.guiLeft + 110, this.guiTop + 5));

        if (StringUtils.isNotBlank(currentPath)) {
            this.buttonList.add(new IconButton(this.guiLeft + 110, this.guiTop + 27, 20, 20, 0, 32, this::navigateUp).setTooltipText("gui.back"));
        }

        this.buttonList.add(new IconButton(this.guiLeft + 328, this.guiTop + 5, 18, 18, 32, 0, () -> {
            if (this.category != Category.ALL) { this.category = Category.ALL; resetCurrentPage(); initGui(); }
        }).setTooltipText("gui.yes_steve_model.all_models"));

        this.buttonList.add(new IconButton(this.guiLeft + 308, this.guiTop + 5, 18, 18, 48, 0, () -> {
            if (this.category != Category.AUTH) { this.category = Category.AUTH; resetCurrentPage(); initGui(); }
        }).setTooltipText("gui.yes_steve_model.auth_models"));

        this.buttonList.add(new IconButton(this.guiLeft + 288, this.guiTop + 5, 18, 18, 0, 0, () -> {
            if (this.category != Category.STAR) { this.category = Category.STAR; resetCurrentPage(); initGui(); }
        }).setTooltipText("gui.yes_steve_model.star_models"));

        this.buttonList.add(new IconButton(this.guiLeft + 397, this.guiTop + 5, 18, 18, 16, 16, () -> {
            Minecraft.getMinecraft().displayGuiScreen(new ExtraPlayerConfigScreen(this));
        }).setTooltipText("gui.yes_steve_model.config"));

        boolean canUpload = ClientModelManager.isAllowUpload() && ClientModelManager.isOysmServer();
        IconButton uploadButton = new IconButton(this.guiLeft + 377, this.guiTop + 5, 18, 18, 0, 16, () -> {
            Minecraft.getMinecraft().displayGuiScreen(new ModelUploadScreen(this));
        });
        uploadButton.enabled = canUpload;
        uploadButton.setTooltipLines(Collections.singletonList(canUpload ? "Upload model to server" : "Server has uploads disabled, or this is not an OpenYSM server"));
        this.buttonList.add(uploadButton);

        this.buttonList.add(new IconButton(this.guiLeft + 357, this.guiTop + 5, 18, 18, 80, 0, () -> {
            Minecraft.getMinecraft().displayGuiScreen(new OpenModelFolderScreen(this));
        }).setTooltipText("gui.yes_steve_model.open_model_folder.open"));

        this.buttonList.add(new FlatColorButton(this.guiLeft + 198, this.guiTop + 215, 52, 14, I18n.format("gui.yes_steve_model.pre_page"), () -> {
            int cp = getCurrentPage();
            if (cp > 0) { setCurrentPage(cp - 1); initGui(); }
        }));
        this.buttonList.add(new FlatColorButton(this.guiLeft + 308, this.guiTop + 215, 52, 14, I18n.format("gui.yes_steve_model.next_page"), () -> {
            int cp = getCurrentPage();
            if (cp < this.maxPage) { setCurrentPage(cp + 1); initGui(); }
        }));

        EntityPlayerSP mcPlayer = Minecraft.getMinecraft().player;
        if (mcPlayer == null) return;
        Optional<AuthModelsCapability> capability = AuthModelsCapability.get(mcPlayer);
        for (int i = 0; i < 10; i++) {
            int slotIndex = i + (getCurrentPage() * 10);
            int slotX = this.guiLeft + 143 + (55 * (i % 5));
            int slotY = this.guiTop + 28 + (93 * (i / 5));
            if (slotIndex < this.sortedPackKeys.size()) {
                String packKey = this.sortedPackKeys.get(slotIndex);
                getPackData(packKey).ifPresent(packData -> {
                    this.buttonList.add(new PackIconButton(slotX, slotY, 52, 90, packData, () -> {
                        currentPath = packKey;
                        resetCurrentPage();
                        initGui();
                    }));
                });
            }
            int modelSlotIndex = slotIndex - this.sortedPackKeys.size();
            if (0 <= modelSlotIndex && modelSlotIndex < this.sortedModelKeys.size()) {
                String modelKey = this.sortedModelKeys.get(modelSlotIndex);
                PlayerPreviewEntity previewEntity = previewHolders[i];
                previewEntity.resetModel();
                ModelAssembly ma = this.filteredModels.get(modelKey);
                boolean isAuthLocked = ma.getTextureRegistry().isAuthModel() &&
                        (!capability.isPresent() || !capability.get().containsModel(modelKey));
                previewEntity.initModelWithTexture(modelKey, ma.getAnimationBundle().getDefaultTextureName());
                if (ma.getModelData() != null && ma.getModelData().getModelProperties() != null) {
                    previewEntity.getAnimationStateMachine().setCurrentAnimation(ma.getModelData().getModelProperties().getPreviewAnimation());
                }
                this.buttonList.add(createModelButton(slotX, slotY, isAuthLocked, previewEntity, ma));
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        FontRenderer font = this.fontRenderer;
        this.drawDefaultBackground();

        this.drawGradientRect(this.guiLeft, this.guiTop, this.guiLeft + 135, this.guiTop + 235, -14540254, -14540254);
        this.drawGradientRect(this.guiLeft + 138, this.guiTop, this.guiLeft + 420, this.guiTop + 235, -14540254, -14540254);
        this.drawGradientRect(this.guiLeft + 351, this.guiTop + 7, this.guiLeft + 352, this.guiTop + 21, -790560, -790560);

        this.searchBox.drawTextBox();

        renderModelPreview(mouseX, mouseY);

        if (this.searchBox.getText().isEmpty() && !this.searchBox.isFocused()) {
            font.drawString(TextFormatting.ITALIC + I18n.format("gui.yes_steve_model.search"), this.guiLeft + 148, this.guiTop + 10, 7829367);
        }

        String pageStr = String.format("%d/%d", getCurrentPage() + 1, this.maxPage + 1);
        int pageWidth = font.getStringWidth(pageStr);
        font.drawString(pageStr, this.guiLeft + 138 + ((282 - pageWidth) / 2), this.guiTop + 219, 15986656);

        String renderer = GeneralConfig.USE_COMPATIBILITY_RENDERER ? "Fallback" : "SIMD";
        String versionStr = Loader.instance().getIndexedModList().get(YesSteveModel.MOD_ID).getVersion();
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0f, 0.0f, 1000.0f);
        font.drawString(versionStr + " (" + renderer + ")", this.guiLeft + 2, this.guiTop + 226, 0x555555);
        GlStateManager.popMatrix();

        if (StringUtils.isNotBlank(currentPath)) {
            List<String> pathLines = font.listFormattedStringToWidth(currentPath, 270);
            int lineIndex = 0;
            for (String line : pathLines) {
                font.drawString(TextFormatting.GRAY + line, this.guiLeft + 142, this.guiTop + (((-(pathLines.size() - lineIndex)) * 10) - 2), 15986656);
                lineIndex++;
            }
        }

        renderSyncStatus();
        super.drawScreen(mouseX, mouseY, partialTick);

        for (GuiButton btn : this.buttonList) {
            if (btn instanceof IconButton) {
                ((IconButton) btn).renderTooltip(mouseX, mouseY);
            } else if (btn instanceof ModelButton) {
                ((ModelButton) btn).renderTooltip(Minecraft.getMinecraft(), mouseX, mouseY);
            } else if (btn instanceof PackIconButton) {
                ((PackIconButton) btn).renderDescription(Minecraft.getMinecraft(), mouseX, mouseY);
            } else if (btn instanceof FlatColorButton) {
                ((FlatColorButton) btn).renderTooltip(mouseX, mouseY);
            }
        }

        if (isHovering(mouseX, mouseY, this.guiLeft + 144, this.guiTop + 6, 140, 16)) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0f, 0.0f, 4000.0f);
            String tip = TextFormatting.GRAY + I18n.format("gui.yes_steve_model.search.tip");
            List<String> tipLines = font.listFormattedStringToWidth(tip, 320);
            net.minecraftforge.fml.client.config.GuiUtils.drawHoveringText(tipLines, mouseX, mouseY, this.width, this.height, -1, font);
            GlStateManager.popMatrix();
        }
    }

    private boolean isHovering(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void renderSyncStatus() {
        FontRenderer font = this.fontRenderer;
        ClientModelManager.SyncStatus currentState = ClientModelManager.getSyncStatus();
        String text;
        switch (currentState.getCurrentState()) {
            case WAITING: text = I18n.format("gui.yes_steve_model.sync_hint.waiting"); break;
            case LOADING: text = I18n.format("gui.yes_steve_model.sync_hint.loading"); break;
            case PREPARING: text = I18n.format("gui.yes_steve_model.sync_hint.preparing"); break;
            case SYNCING:
                text = (currentState.getSyncedModels() == 0) ?
                    I18n.format("gui.yes_steve_model.sync_hint.syncing") :
                    String.format("%s/%s", currentState.getSyncedModels(), currentState.getTotalModels());
                break;
            default: return;
        }
        int textWidth = font.getStringWidth(text);
        font.drawString(text, (this.guiLeft + 414) - textWidth, this.guiTop + 219, 0x555555);
    }

    public void renderModelPreview(int mouseX, int mouseY) {
        EntityPlayerSP localPlayer = Minecraft.getMinecraft().player;
        if (localPlayer == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        double guiScale = new net.minecraft.client.gui.ScaledResolution(mc).getScaleFactor();
        int scissorX = (int) ((this.guiLeft + 5) * guiScale);
        int scissorY = (int) (mc.displayHeight - ((this.guiTop + 200) * guiScale));
        int scissorW = (int) (125.0d * guiScale);
        int scissorH = (int) (171.0d * guiScale);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        org.lwjgl.opengl.GL11.glScissor(scissorX, scissorY, scissorW, scissorH);
        Optional<PlayerCapability> capability = PlayerCapability.get(localPlayer);
        if (capability.isPresent() && capability.get().isModelActive()) {
            ModelPreviewRenderer.renderLivingEntityPreview(this.guiLeft + 67.0f, this.guiTop + 190.0f, 70.0f, mc.getRenderPartialTicks(), capability.get(), RendererManager.getPlayerRenderer(), false, false);
        } else {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0f, 0.0f, 100.0f);
            GuiInventory.drawEntityOnScreen(this.guiLeft + 67, this.guiTop + 190, 70, (this.guiLeft + 67) - mouseX, ((this.guiTop + 180) - 95) - mouseY, localPlayer);
            GlStateManager.popMatrix();
        }
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

        capability.ifPresent(cap -> {
            String name = ClientModelManager.getModelContext(cap.getModelId()).map(it -> {
                if (it.getModelData() == null) return StringPool.EMPTY;
                Metadata meta = it.getModelData().getExtraInfo();
                if (meta != null) return ModelMetadataPresenter.getLocalizedModelString(it, "metadata.name", meta.getName());
                return StringPool.EMPTY;
            }).filter(StringUtils::isNoneBlank).orElse(FileTypeUtil.getNameWithoutArchiveExtension(cap.getModelId()));

            List<String> lines = this.fontRenderer.listFormattedStringToWidth(name, 125);
            int lineY = this.guiTop + 205;
            for (String line : lines) {
                int lw = this.fontRenderer.getStringWidth(line);
                this.fontRenderer.drawString(line, this.guiLeft + ((135 - lw) / 2), lineY, 15986656);
                lineY += 10;
            }
        });
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int delta = Mouse.getEventDWheel();
        if (delta != 0) {
            int mouseX = Mouse.getEventX() * this.width / Minecraft.getMinecraft().displayWidth;
            int mouseY = this.height - Mouse.getEventY() * this.height / Minecraft.getMinecraft().displayHeight - 1;
            if (isInModelArea(mouseX, mouseY)) {
                int currentPage = getCurrentPage();
                if (delta > 0 && currentPage > 0) {
                    setCurrentPage(currentPage - 1);
                    Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                    initGui();
                }
                if (delta < 0 && currentPage < this.maxPage) {
                    setCurrentPage(currentPage + 1);
                    Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0f));
                    initGui();
                }
            }
        }
    }

    private boolean isInModelArea(double mouseX, double mouseY) {
        return mouseX > (this.guiLeft + 143) && mouseX < (this.guiLeft + 430) && mouseY > (this.guiTop + 25) && mouseY < (this.guiTop + 235);
    }

    private void navigateUp() {
        String parent = getParentPath(currentPath);
        if (!currentPath.equals(parent)) {
            String old = currentPath;
            currentPath = parent;
            pageIndexMap.removeInt(old);
            initGui();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (this.searchBox.mouseClicked(mouseX, mouseY, mouseButton)) {
            this.searchBox.setFocused(true);
        } else {
            this.searchBox.setFocused(false);
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton == 1 && StringUtils.isNotBlank(currentPath)) {
            Minecraft.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            navigateUp();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == PlayerModelToggleKey.KEY_BINDING.getKeyCode() && !this.searchBox.isFocused()) {
            onGuiClosed();
            return;
        }
        String oldValue = this.searchBox.getText();
        boolean consumed = this.searchBox.textboxKeyTyped(typedChar, keyCode);
        if (!consumed) {
            super.keyTyped(typedChar, keyCode);
            return;
        }
        if (!Objects.equals(oldValue, this.searchBox.getText())) {
            resetCurrentPage();
            initGui();
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (this.searchBox != null) this.searchBox.updateCursorCounter();
    }

    public int getCurrentPage() {
        return pageIndexMap.getOrDefault(currentPath, 0);
    }

    public void setCurrentPage(int i) {
        pageIndexMap.put(currentPath, i);
    }

    public void resetCurrentPage() {
        pageIndexMap.put(currentPath, 0);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void onModelsLoaded(Map<String, ModelAssembly> map) {
        initGui();
    }

    @Override
    public void onModelsUpdated(Map<String, ModelAssembly> map) {
        initGui();
    }

    private Optional<ModelPackData> getPackData(String str) {
        return Optional.ofNullable(this.modelPackMap.get(str));
    }

    private enum Category {
        ALL, AUTH, STAR
    }
}
