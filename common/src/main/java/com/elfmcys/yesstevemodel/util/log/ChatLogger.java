package com.elfmcys.yesstevemodel.util.log;

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

public class ChatLogger implements ILogger {

    public static final ChatLogger INSTANCE = new ChatLogger();

    private ChatLogger() {
    }

    @Override
    public void logFormatted(String str, Object... objArr) {
        logComponent(new TextComponentString(String.format(str, objArr)));
    }

    @Override
    public void logComponent(ITextComponent component) {
        if (Minecraft.getMinecraft().player == null) {
            return;
        }
        Minecraft.getMinecraft().addScheduledTask(() -> {
            Minecraft.getMinecraft().player.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.debug_animation.output").appendSibling(component));
        });
    }
}
