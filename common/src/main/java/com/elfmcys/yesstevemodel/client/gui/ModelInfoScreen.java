package com.elfmcys.yesstevemodel.client.gui;

import com.elfmcys.yesstevemodel.client.gui.button.AuthorButton;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.client.texture.OuterFileTexture;
import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.upload.UploadManager;
import com.elfmcys.yesstevemodel.resource.models.AuthorInfo;
import com.elfmcys.yesstevemodel.resource.models.Metadata;
import com.elfmcys.yesstevemodel.client.gui.button.FlatColorButton;
import com.elfmcys.yesstevemodel.model.format.ServerModelInfo;
import com.elfmcys.yesstevemodel.client.upload.IResourceLocatable;
import com.google.common.collect.ImmutableMap;
import java.awt.Desktop;
import java.net.URI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.ITextComponent;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.*;

public class ModelInfoScreen extends GuiScreen {

    private static final ResourceLocation DEFAULT_AVATAR = new ResourceLocation(YesSteveModel.MOD_ID, "texture/default_avatar.png");

    private final List<IResourceLocatable> textureList;
    private final PlayerModelScreen parentScreen;
    private final ModelAssembly renderContext;
    private final ServerModelInfo modelData;
    private int selectedTextureIndex;
    private int guiLeft;
    private int guiTop;

    // Store AuthorButtons for tooltip rendering
    private final List<AuthorButton> authorButtons = new ArrayList<>();

    public ModelInfoScreen(PlayerModelScreen playerModelScreen, ModelAssembly modelAssembly) {
        this.textureList = new ArrayList();
        this.selectedTextureIndex = 0;
        this.parentScreen = playerModelScreen;
        this.renderContext = modelAssembly;
        this.modelData = modelAssembly.getModelData();
        initWidgets();
    }

    private void initWidgets() {
        TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
        this.textureList.clear();
        List<AuthorInfo> authorInfo = this.modelData.getExtraInfo().getAuthors();
        Map<String, OuterFileTexture> avatars = this.renderContext.getTextureRegistry().getAuthorAvatars();
        for (int i = 0; i < authorInfo.size(); i++) {
            OuterFileTexture avatar = avatars.get(authorInfo.get(i).getName());
            if (avatar != null) {
                textureManager.loadTexture(new ResourceLocation(YesSteveModel.MOD_ID, "avatars/" + i), avatar);
                this.textureList.add(UploadManager.getOrCreateLocatable(avatar, true));
            } else {
                this.textureList.add(null);
            }
        }
    }

    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        this.authorButtons.clear();
        this.guiLeft = (this.width - 420) / 2;
        this.guiTop = (this.height - 235) / 2;
        Metadata metadata = this.modelData.getExtraInfo();
        List<AuthorInfo> authorInfos = metadata.getAuthors();
        if (authorInfos.size() <= this.selectedTextureIndex) {
            this.selectedTextureIndex = 0;
        }
        int slot = 0;
        while (slot < 5) {
            int authorIndex = this.selectedTextureIndex + slot;
            if (authorIndex >= authorInfos.size()) {
                while (slot < 5) {
                    AuthorButton ab = AuthorButton.createAuthorButton(this.guiLeft + 25 + (75 * slot), this.guiTop + 15, this);
                    this.buttonList.add(ab);
                    slot++;
                }
            } else {
                AuthorInfo authorInfo = authorInfos.get(authorIndex);
                IResourceLocatable resourceLocatable = this.textureList.get(authorIndex);
                AuthorButton ab = new AuthorButton(this.guiLeft + 25 + (75 * slot), this.guiTop + 15, authorInfo, this.renderContext, resourceLocatable != null ? resourceLocatable.getResourceLocation().get() : DEFAULT_AVATAR, authorIndex, this);
                this.buttonList.add(ab);
                this.authorButtons.add(ab);
            }
            slot++;
        }
        this.buttonList.add(new FlatColorButton(this.guiLeft + 2, this.guiTop + 25, 18, 100, "<", () -> {
            this.selectedTextureIndex = Math.max(0, this.selectedTextureIndex - 5);
            initGui();
        }).setTooltipText("gui.yes_steve_model.pre_page"));
        this.buttonList.add(new FlatColorButton(this.guiLeft + 25 + 375, this.guiTop + 25, 18, 100, ">", () -> {
            this.selectedTextureIndex += 5;
            initGui();
        }).setTooltipText("gui.yes_steve_model.next_page"));

        int linkY = this.guiTop + 150;
        Metadata metadata2 = this.modelData.getExtraInfo();
        for (int linkIndex = 0; linkIndex < Math.min(metadata2.getLink().size(), 2); linkIndex++) {
            String key = metadata2.getLink().getKeyAt(linkIndex);
            String url = metadata2.getLink().getValueAt(linkIndex);
            String label = I18n.format("gui.yes_steve_model.url." + key, key);
            this.buttonList.add(new FlatColorButton(this.guiLeft + 310, linkY, 85, 20, label, () -> openUrl(url)));
            linkY += 25;
        }
        this.buttonList.add(new FlatColorButton(this.guiLeft + 310, linkY, 85, 20, I18n.format("gui.yes_steve_model.model.return"), () -> {
            Minecraft.getMinecraft().displayGuiScreen(this.parentScreen);
        }));
    }

    private void openUrl(@Nullable String str) {
        if (str != null && StringUtils.isNoneBlank(str)) {
            try {
                Desktop.getDesktop().browse(new URI(str));
            } catch (Exception e) {
                // Ignore
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        this.drawDefaultBackground();
        this.drawGradientRect(this.guiLeft + 25, this.guiTop + 150, this.guiLeft + 305, this.guiTop + 220, -1889838245, -1889838245);

        Metadata metadata2 = this.modelData.getExtraInfo();
        if (metadata2 != null) {
            FontRenderer font = this.fontRenderer;
            int lineOffset = 0;
            List<String> tipLines = font.listFormattedStringToWidth(
                    ModelMetadataPresenter.getLocalizedModelString(this.renderContext, "metadata.tips", metadata2.getTips()), 270);
            for (String line : tipLines) {
                font.drawString(line, this.guiLeft + 30, this.guiTop + 154 + lineOffset, -1);
                lineOffset += 9;
                if (lineOffset > 9 * 7) {
                    break;
                }
            }
        }
        super.drawScreen(mouseX, mouseY, partialTick);

        // Render author tooltips
        for (AuthorButton ab : this.authorButtons) {
            ab.refreshContactComponents(Minecraft.getMinecraft(), mouseX, mouseY);
        }

        // Render other button tooltips
        for (GuiButton btn : this.buttonList) {
            if (btn instanceof FlatColorButton) {
                ((FlatColorButton) btn).renderTooltip(mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
