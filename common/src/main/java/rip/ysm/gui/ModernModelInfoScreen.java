package rip.ysm.gui;

import com.elfmcys.yesstevemodel.client.gui.ModelMetadataPresenter;
import com.elfmcys.yesstevemodel.client.gui.PlayerModelScreen;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.client.texture.OuterFileTexture;
import com.elfmcys.yesstevemodel.client.upload.IResourceLocatable;
import com.elfmcys.yesstevemodel.client.upload.UploadManager;
import com.elfmcys.yesstevemodel.model.format.ServerModelInfo;
import com.elfmcys.yesstevemodel.resource.models.AuthorInfo;
import com.elfmcys.yesstevemodel.resource.models.Metadata;
import com.elfmcys.yesstevemodel.util.data.OrderedStringMap;
import com.elfmcys.yesstevemodel.util.data.StringPair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import org.apache.commons.lang3.StringUtils;
import rip.ysm.gui.components.*;
import rip.ysm.gui.components.buttons.FooterButton;
import rip.ysm.gui.components.groups.InfoGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ModernModelInfoScreen extends OptionScreen {

    public final ModelAssembly renderContext;
    private final ServerModelInfo modelData;
    private final List<IResourceLocatable> avatarLocatables = new ArrayList<>();

    public ModernModelInfoScreen(PlayerModelScreen parent, ModelAssembly modelAssembly) {
        super(new TextComponentTranslation("gui.yes_steve_model.model_info.title"), parent);
        this.renderContext = modelAssembly;
        this.modelData = modelAssembly.getModelData();
        resolveAvatarTextures();
    }

    private void resolveAvatarTextures() {
        avatarLocatables.clear();
        List<AuthorInfo> authors = modelData.getExtraInfo().getAuthors();
        Map<String, OuterFileTexture> avatars = renderContext.getTextureRegistry().getAuthorAvatars();
        for (AuthorInfo author : authors) {
            OuterFileTexture avatar = avatars.get(author.getName());
            avatarLocatables.add(avatar != null ? UploadManager.getOrCreateLocatable(avatar, true) : null);
        }
    }

    @Override
    protected int computePanelWidth() {
        return Math.min(this.width - 40, 640);
    }

    @Override
    protected int computePanelHeight() {
        return Math.min(this.height - 40, 380);
    }

    @Override
    protected boolean showTabs() {
        return false;
    }

    @Override
    protected void registerGroups() {
        Metadata meta = modelData.getExtraInfo();
        if (meta == null) return;

        InfoGroup page = new InfoGroup("page");

        String name = ModelMetadataPresenter.getLocalizedModelString(renderContext, "metadata.name", meta.getName());
        if (StringUtils.isNotBlank(name)) {
            page.add(new HeaderRow(name));
        }
        StringPair license = meta.getLicense();
        if (license != null && StringUtils.isNotBlank(license.getFirst())) {
            String licenseValue = StringUtils.isNotBlank(license.getSecond()) ? license.getFirst() + "  —  " + license.getSecond() : license.getFirst();
            page.add(new LabelValueRow("gui.yes_steve_model.model_info.license", licenseValue));
        }
        String tips = ModelMetadataPresenter.getLocalizedModelString(renderContext, "metadata.tips", meta.getTips());
        if (StringUtils.isNotBlank(tips)) {
            page.add(new TipsRow(tips));
        }

        OrderedStringMap<String, String> links = meta.getLink();
        if (links != null && !links.isEmpty()) {
            for (int i = 0; i < links.size(); i++) {
                page.add(new LinkRow(this, links.getKeyAt(i), links.getValueAt(i)));
            }
        }

        List<AuthorInfo> authors = meta.getAuthors();
        for (int i = 0; i < authors.size(); i++) {
            page.add(new AuthorRow(this, authors.get(i), i, avatarLocatables.get(i)));
        }

        if (!page.getRows().isEmpty()) groups.add(page);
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
    }

    @Override
    public void onGuiClosed() {
        // No-op: return to parent handled by save button
    }

    @Override
    protected void collectBlurRegions(List<int[]> out) {
        // Blur is not available in 1.12.2
    }

    public void openUrlWithConfirm(String url) {
        if (StringUtils.isBlank(url)) return;
        try { java.awt.Desktop.getDesktop().browse(new java.net.URI(url)); } catch (Exception ignored) {}
    }
}
