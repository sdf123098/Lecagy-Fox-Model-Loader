package com.elfmcys.yesstevemodel.client.gui.button;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.client.gui.ISpecialWidget;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

import java.util.function.Consumer;

@SideOnly(Side.CLIENT)
public class ConfigCheckBox extends GuiButton implements ISpecialWidget {

    private static final ResourceLocation LOCATION = new ResourceLocation(YesSteveModel.MOD_ID, "texture/roulette.png");

    private static int nextId = 22000;

    private final Consumer<Boolean> consumer;
    private final String labelText;
    private boolean toggled;

    public ConfigCheckBox(int x, int y, int width, String text, Consumer<Boolean> consumer) {
        super(nextId++, x, y, width, 12, "");
        this.labelText = text;
        this.consumer = consumer;
    }

    public ConfigCheckBox(int x, int y, String text, Consumer<Boolean> consumer) {
        this(x, y, 115, text, consumer);
    }

    public void setStateTriggered(boolean state) {
        this.toggled = state;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) return;
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;

        // Draw checkbox texture
        mc.getTextureManager().bindTexture(LOCATION);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        int texU = this.toggled ? 128 : 0;
        Gui.drawModalRectWithCustomSizedTexture(this.x, this.y, texU, 0, 12, 12, 256, 256);

        // Draw label text
        FontRenderer font = mc.fontRenderer;
        font.drawString(this.labelText, this.x + 14, this.y + 2, -1);
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (super.mousePressed(mc, mouseX, mouseY)) {
            this.toggled = !this.toggled;
            if (this.consumer != null) {
                this.consumer.accept(this.toggled);
            }
            return true;
        }
        return false;
    }
}
