package com.elfmcys.yesstevemodel.command.subcommands;

import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.S2CVersionCheckPacket;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Loader;

import java.util.Collections;
import java.util.List;

public class PingCommand {

    // /ysm ping
    // args[0] = "ping" (no additional args)

    public static void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (!(sender instanceof EntityPlayerMP)) {
            return;
        }

        EntityPlayerMP player = (EntityPlayerMP) sender;
        String version = Loader.instance().getIndexedModList().get(YesSteveModel.MOD_ID).getVersion();
        player.sendMessage(new TextComponentTranslation("message.yes_steve_model.client.ping_result", version));

        if (!NetworkHandler.isPlayerConnected(player)) {
            NetworkHandler.sendToClientPlayer(new S2CVersionCheckPacket(), player);
        }
    }

    public static List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args) {
        return Collections.emptyList();
    }
}
