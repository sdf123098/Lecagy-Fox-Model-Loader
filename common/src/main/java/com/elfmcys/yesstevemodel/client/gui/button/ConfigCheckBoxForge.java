package com.elfmcys.yesstevemodel.client.gui.button;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Forge config checkbox for 1.12.2.
 * Uses Supplier/Consumer instead of ForgeConfigSpec (not available in 1.12.2).
 */
public class ConfigCheckBoxForge extends GuiButton {

    private static int nextId = 28000;

    private final Supplier<Boolean> getter;
    private final Consumer<Boolean> setter;
    private final String translationKey;
    private boolean toggled;

    public ConfigCheckBoxForge(int x, int y, String translationKey, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        super(nextId++, x, y, 400, 20, "");
        this.getter = getter;
        this.setter = setter;
        this.translationKey = translationKey;
        this.toggled = getter.get();
        updateDisplayString();
    }

    private void updateDisplayString() {
        String text = I18n.format("gui.yes_steve_model.config." + this.translationKey);
        this.displayString = (this.toggled ? "§a[x] " : "[ ] ") + text;
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (super.mousePressed(mc, mouseX, mouseY)) {
            this.toggled = !this.toggled;
            this.setter.accept(this.toggled);
            updateDisplayString();
            return true;
        }
        return false;
    }
}
