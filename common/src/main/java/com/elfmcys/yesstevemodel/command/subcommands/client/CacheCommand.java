package com.elfmcys.yesstevemodel.command.subcommands.client;

import com.elfmcys.yesstevemodel.client.ClientModelManager;
import com.elfmcys.yesstevemodel.util.YSMMessageFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.Collections;
import java.util.List;

public class CacheCommand {

    // /openysm cache dump
    // args[0] = "cache"
    // args[1] = "dump"

    public static void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 2 || !"dump".equals(args[1])) {
            return;
        }

        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (player == null) {
            return;
        }

        player.sendMessage(YSMMessageFormatter.withPrefix(new TextComponentString("开始解析并导出客户端缓存模型...")));

        ClientModelManager.exportAllCachedModels(null, exportResult -> {
            if (exportResult.getMessage() != null) {
                player.sendMessage(YSMMessageFormatter.withPrefix(exportResult.getMessage()));
            }
            if (exportResult.isSuccess()) {
                player.sendMessage(new TextComponentTranslation("commands.yes_steve_model.export.success", exportResult.getFilePath()));
            }
        });
    }

    public static List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args) {
        // args[0] = "cache"
        if (args.length == 2) {
            return CommandBase.getListOfStringsMatchingLastWord(args, "dump");
        }
        return Collections.emptyList();
    }
}
