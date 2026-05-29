package rip.ysm.gui.components;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.gui.ModelMetadataPresenter;
import com.elfmcys.yesstevemodel.client.upload.IResourceLocatable;
import com.elfmcys.yesstevemodel.resource.models.AuthorInfo;
import com.elfmcys.yesstevemodel.util.data.OrderedStringMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import org.apache.commons.lang3.StringUtils;
import rip.ysm.gui.ModernModelInfoScreen;
import rip.ysm.gui.OptionRow;

import java.util.List;

public final class AuthorRow extends OptionRow<Object> {
    private static final ResourceLocation DEFAULT_AVATAR = new ResourceLocation(YesSteveModel.MOD_ID, "texture/default_avatar.png");
    private static final int AVATAR_SIZE = 48;

    private final ModernModelInfoScreen owner;
    private final AuthorInfo author;
    private final int authorIndex;
    private final IResourceLocatable avatarLocatable;
    private int hoveredContactIndex = -1;

    public AuthorRow(ModernModelInfoScreen owner, AuthorInfo author, int authorIndex, IResourceLocatable avatarLocatable) {
        super(0, 0, 0, AVATAR_SIZE + 8, null);
        this.owner = owner;
        this.author = author;
        this.authorIndex = authorIndex;
        this.avatarLocatable = avatarLocatable;
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTick) {
        if (!visible) return;
        boolean hovered = isHovered(mouseX, mouseY);
        Gui.drawRect(x, y, x + width, y + height, hovered ? 0x90171717 : 0x90000000);
        int ax = x + 4;
        int ay = y + 4;
        ResourceLocation avatar = avatarLocatable != null ? avatarLocatable.getResourceLocation().orElse(DEFAULT_AVATAR) : DEFAULT_AVATAR;
        // Draw avatar texture
        Minecraft.getMinecraft().getTextureManager().bindTexture(avatar);
        net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture(ax, ay, 0, 0, AVATAR_SIZE, AVATAR_SIZE, AVATAR_SIZE, AVATAR_SIZE);

        FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
        String name = ModelMetadataPresenter.getLocalizedModelString(owner.renderContext, String.format("metadata.authors.%d.name", authorIndex), author.getName());
        String role = ModelMetadataPresenter.getLocalizedModelString(owner.renderContext, String.format("metadata.authors.%d.role", authorIndex), author.getRole());
        String comment = ModelMetadataPresenter.getLocalizedModelString(owner.renderContext, String.format("metadata.authors.%d.comment", authorIndex), author.getComment());

        int tx = ax + AVATAR_SIZE + 8;
        int textRight = x + width - 6;
        int maxTextW = Math.max(40, textRight - tx);
        String nameFormatted = TextFormatting.GOLD + "" + TextFormatting.BOLD + name;
        fontRenderer.drawString(nameFormatted, tx, y + 6, -1);
        if (StringUtils.isNotBlank(role)) {
            int nameW = fontRenderer.getStringWidth(name);
            String roleFormatted = TextFormatting.GREEN + role;
            fontRenderer.drawString(roleFormatted, tx + nameW + 8, y + 6, -1);
        }
        int commentY = y + 17;
        if (StringUtils.isNotBlank(comment)) {
            List<String> lines = fontRenderer.listFormattedStringToWidth(comment, maxTextW);
            int max = Math.min(lines.size(), 2);
            for (int i = 0; i < max; i++) {
                fontRenderer.drawString(lines.get(i), tx, commentY, 0xFFCCCCCC);
                commentY += 10;
            }
        }

        hoveredContactIndex = -1;
        OrderedStringMap<String, String> contacts = author.getContact();
        if (contacts != null && contacts.size() > 0) {
            int chipY = y + height - 14;
            int chipX = tx;
            for (int i = 0; i < contacts.size(); i++) {
                String key = contacts.getKeyAt(i);
                int chipW = fontRenderer.getStringWidth(key) + 8;
                if (chipX + chipW > textRight) break;
                boolean chipHover = mouseX >= chipX && mouseX < chipX + chipW && mouseY >= chipY && mouseY < chipY + 12;
                Gui.drawRect(chipX, chipY, chipX + chipW, chipY + 12, chipHover ? 0xC0444444 : 0x80222222);
                String keyFormatted = TextFormatting.YELLOW + key;
                fontRenderer.drawString(keyFormatted, chipX + 4, chipY + 2, -1);
                if (chipHover) hoveredContactIndex = i;
                chipX += chipW + 4;
            }
        }
    }

    @Override
    protected void renderControl(int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void onClick(int mouseX, int mouseY) {
        if (hoveredContactIndex < 0) return;
        OrderedStringMap<String, String> contacts = author.getContact();
        if (contacts == null || hoveredContactIndex >= contacts.size()) return;
        String value = contacts.getValueAt(hoveredContactIndex);
        if (StringUtils.isBlank(value)) return;
        if (value.startsWith("http://") || value.startsWith("https://")) {
            owner.openUrlWithConfirm(value);
        } else {
            net.minecraft.client.gui.GuiScreen.setClipboardString(value);
        }
    }
}
