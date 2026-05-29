package com.elfmcys.yesstevemodel.util;

import net.minecraft.client.Minecraft;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.relauncher.Side;
import org.jetbrains.annotations.Nullable;

public class YSMMessageFormatter {

    private static final String PREFIX = "§6§l【§aYSM§6§l】§r";

    public static ITextComponent withPrefix(ITextComponent component) {
        return new TextComponentString(PREFIX).appendSibling(component);
    }

    public static boolean isCurrentClientPlayer(Entity entity) {
        if (entity == null) {
            return false;
        }
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            return false;
        }
        Minecraft mc = Minecraft.getMinecraft();
        return mc != null && mc.getSession() != null && entity.getUniqueID().equals(mc.getSession().getPlayerID());
    }

    public static boolean hasPermission(@Nullable Entity entity, int level) {
        if (entity == null) {
            return false;
        }
        return entity.canUseCommand(level, "") || isCurrentClientPlayer(entity);
    }

    public static boolean hasCommandPermission(ICommandSender sender, int level) {
        if (sender.canUseCommand(level, "")) {
            return true;
        }
        Entity entity = sender.getCommandSenderEntity();
        return entity != null && isCurrentClientPlayer(entity);
    }

    public static void sendServerMessage(@Nullable ICommandSender sender, ITextComponent component) {
        if (sender != null) {
            sender.sendMessage(component);
        }
    }
}
