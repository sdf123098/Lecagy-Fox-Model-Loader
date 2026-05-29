package com.elfmcys.yesstevemodel.command.subcommands;

import com.elfmcys.yesstevemodel.event.CommandRegistry;
import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.elfmcys.yesstevemodel.util.YSMMessageFormatter;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentTranslation;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public class ExportCommand {

    // /ysm export <model_id> [extra]
    // args[0] = "export"
    // args[1] = model_id
    // args[2..] = extra (greedy string)

    public static void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(new TextComponentTranslation("commands.yes_steve_model.export.usage"));
            return;
        }

        String modelId = args[1];
        String extra = null;
        if (args.length > 2) {
            StringBuilder sb = new StringBuilder();
            for (int i = 2; i < args.length; i++) {
                if (sb.length() > 0) {
                    sb.append(' ');
                }
                sb.append(args[i]);
            }
            extra = sb.toString();
        }

        handleExport(sender, modelId, extra);
    }

    public static List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length == 2) {
            return net.minecraft.command.CommandBase.getListOfStringsMatchingLastWord(args, CommandRegistry.getModelIdSuggestions());
        }
        return Collections.emptyList();
    }

    private static void handleExport(ICommandSender sender, String modelId, @Nullable String extra) {
        ServerModelManager.nativeExportModel(modelId, extra, exportResult -> {
            if (exportResult.getMessage() != null) {
                YSMMessageFormatter.sendServerMessage(sender, YSMMessageFormatter.withPrefix(exportResult.getMessage()));
            }
            if (exportResult.isSuccess()) {
                YSMMessageFormatter.sendServerMessage(sender, new TextComponentTranslation("commands.yes_steve_model.export.success", exportResult.getFilePath()));
            }
        });
    }
}
