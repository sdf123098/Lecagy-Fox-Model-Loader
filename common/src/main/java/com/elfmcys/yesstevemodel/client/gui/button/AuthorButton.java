package com.elfmcys.yesstevemodel.client.gui.button;

import com.elfmcys.yesstevemodel.resource.models.AuthorInfo;
import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.client.gui.ModelMetadataPresenter;
import com.google.common.collect.Lists;
import net.minecraft.util.text.TextFormatting;
import java.awt.Desktop;
import java.net.URI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class AuthorButton extends GuiButton {

    private static int nextId = 23000;

    private final AuthorInfo authorInfo;
    private final ModelAssembly modelAssembly;
    private final ResourceLocation resourceLocation;
    private final int authorIndex;
    private final List<String> tooltipList;
    private int selectedContactIndex;
    private final GuiScreen parentScreen;

    public AuthorButton(int x, int y, AuthorInfo authorInfo, ModelAssembly modelAssembly, ResourceLocation resourceLocation, int authorIndex, GuiScreen screen) {
        super(nextId++, x, y, 70, 130, "");
        this.selectedContactIndex = -1;
        this.authorInfo = authorInfo;
        this.modelAssembly = modelAssembly;
        this.resourceLocation = resourceLocation;
        this.authorIndex = authorIndex;
        this.tooltipList = new ArrayList<>();
        if (this.authorInfo != null) {
            buildTooltip(false);
        }
        this.parentScreen = screen;
    }

    public static AuthorButton createAuthorButton(int x, int y, GuiScreen screen) {
        return new AuthorButton(x, y, null, null, null, -1, screen);
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
        FontRenderer font = mc.fontRenderer;

        if (this.authorInfo == null || this.modelAssembly == null || this.resourceLocation == null) {
            this.drawGradientRect(this.x, this.y, this.x + this.width, this.y + this.height, -1891417534, -1891417534);
            String dots = "......";
            int tw = font.getStringWidth(dots);
            font.drawString(dots, this.x + (this.width - tw) / 2, this.y + (this.height - 8) / 2, 0xAAAAAA); // GRAY
            return;
        }

        if (this.hovered) {
            this.drawGradientRect(this.x, this.y, this.x + this.width, this.y + this.height, -1892652116, -1892652116);
        } else {
            this.drawGradientRect(this.x, this.y, this.x + this.width, this.y + this.height, -1891417534, -1891417534);
        }

        // Draw avatar
        mc.getTextureManager().bindTexture(this.resourceLocation);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        Gui.drawModalRectWithCustomSizedTexture(this.x + 3, this.y + 3, 0, 0, 64, 64, 64, 64);

        // Draw name
        String name = ModelMetadataPresenter.getLocalizedModelString(this.modelAssembly, String.format("metadata.authors.%d.name", this.authorIndex), this.authorInfo.getName());
        String role = ModelMetadataPresenter.getLocalizedModelString(this.modelAssembly, String.format("metadata.authors.%d.role", this.authorIndex), this.authorInfo.getRole());
        String comment = ModelMetadataPresenter.getLocalizedModelString(this.modelAssembly, String.format("metadata.authors.%d.comment", this.authorIndex), this.authorInfo.getComment());

        // Scrolling name text
        int nameColor = 0xFFAA00; // GOLD
        font.drawString(name, this.x + 2, this.y + 72, nameColor);

        // Role centered
        int roleWidth = font.getStringWidth(role);
        font.drawString(role, this.x + 35 - roleWidth / 2, this.y + 82, 0x55FF55); // GREEN

        // Comment wrapped
        drawWrappedText(font, comment, this.x + 3, this.y + 95, 64, -1);
    }

    public void drawWrappedText(FontRenderer font, String text, int x, int y, int wrapWidth, int color) {
        List<String> lines = font.listFormattedStringToWidth(text, wrapWidth);
        for (String line : lines) {
            font.drawString(line, x, y, color);
            y += 9;
            if (y > this.y + this.height) {
                return;
            }
        }
    }

    public void refreshContactComponents(Minecraft mc, int mouseX, int mouseY) {
        if (this.hovered && !this.tooltipList.isEmpty()) {
            net.minecraftforge.fml.client.config.GuiUtils.drawHoveringText(
                    this.tooltipList, mouseX, mouseY, mc.displayWidth, mc.displayHeight, -1, mc.fontRenderer);
        } else if (this.selectedContactIndex != -1) {
            this.selectedContactIndex = -1;
            buildTooltip(false);
        }
    }

    public void handleScroll(double delta) {
        if (delta > 0.0d) {
            if (this.selectedContactIndex > 0) {
                this.selectedContactIndex--;
                buildTooltip(false);
            }
        } else if (delta < 0.0d) {
            if (this.selectedContactIndex < this.tooltipList.size() - 2) {
                this.selectedContactIndex++;
                buildTooltip(false);
            }
        }
    }

    private void buildTooltip(boolean copied) {
        if (this.authorInfo == null) {
            return;
        }
        this.tooltipList.clear();
        for (int i = 0; i < this.authorInfo.getContact().size(); i++) {
            String contactLine = this.authorInfo.getContact().getKeyAt(i) + ": " + this.authorInfo.getContact().getValueAt(i);
            if (i == this.selectedContactIndex) {
                contactLine += (copied ? " ✓" : " ◀");
            }
            this.tooltipList.add(contactLine);
        }
        if (!this.tooltipList.isEmpty()) {
            this.tooltipList.add(TextFormatting.DARK_GRAY + I18n.format("gui.yes_steve_model.model.info.contact.click_hint"));
        }
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (super.mousePressed(mc, mouseX, mouseY)) {
            onPress(mc);
            return true;
        }
        return false;
    }

    private void onPress(Minecraft mc) {
        String link;
        if (this.authorInfo == null) {
            return;
        }
        int i = this.selectedContactIndex;
        if (i == -1) {
            i = 0;
        }
        if (i < 0 || i >= this.authorInfo.getContact().size() || (link = this.authorInfo.getContact().getValueAt(i)) == null) {
            return;
        }
        if (link.startsWith("http://") || link.startsWith("https://")) {
            try {
                Desktop.getDesktop().browse(new URI(link));
            } catch (Exception e) {
                // Ignore
            }
            return;
        }
        // Copy to clipboard
        GuiScreen.setClipboardString(link);
        if (this.selectedContactIndex == -1) {
            this.selectedContactIndex = 0;
        }
        buildTooltip(true);
    }
}
