package com.elfmcys.yesstevemodel.command.subcommands.client;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.animation.molang.MolangWatchRegistry;
import com.elfmcys.yesstevemodel.client.entity.GeoEntity;
import com.elfmcys.yesstevemodel.client.renderer.AnimationDebugOverlay;
import com.elfmcys.yesstevemodel.command.RootClientCommand;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.value.IValue;
import com.elfmcys.yesstevemodel.geckolib3.resource.GeckoLibCache;
import com.elfmcys.yesstevemodel.molang.parser.ParseException;
import net.minecraft.client.Minecraft;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MoLangCommand {

    // /ysmclient molang watch add pre|post <exp_name> <exp>
    // /ysmclient molang watch remove <exp_name>
    // /ysmclient molang watch clear
    // /ysmclient molang execute <exp>
    //
    // args passed from RootClientCommand (after stripping "ysmclient"):
    // args[0] = "molang"
    // args[1] = "watch" | "execute"
    // For watch add: args[2]="add", args[3]="pre"|"post", args[4]=exp_name, args[5..]=exp
    // For watch remove: args[2]="remove", args[3]=exp_name
    // For watch clear: args[2]="clear"
    // For execute: args[2..]=exp (greedy)

    public static void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 2) {
            return;
        }

        switch (args[1]) {
            case "watch":
                executeWatch(sender, args);
                break;
            case "execute":
                executeExpression(sender, args);
                break;
            default:
                break;
        }
    }

    public static List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args) {
        // args[0] = "molang"
        if (args.length == 2) {
            List<String> subs = new ArrayList<>();
            subs.add("watch");
            subs.add("execute");
            return filterStartsWith(subs, args[1]);
        }
        if (args.length > 2) {
            switch (args[1]) {
                case "watch":
                    return getWatchTabCompletions(args);
                case "execute":
                    return filterStartsWith(RootClientCommand.getVarsSuggestions(args.length > 2 ? args[args.length - 1] : ""), args.length > 2 ? args[args.length - 1] : "");
                default:
                    break;
            }
        }
        return Collections.emptyList();
    }

    // --- Watch subcommand ---

    private static void executeWatch(ICommandSender sender, String[] args) {
        if (args.length < 3) {
            return;
        }

        switch (args[2]) {
            case "add":
                executeWatchAdd(sender, args);
                break;
            case "remove":
                executeWatchRemove(sender, args);
                break;
            case "clear":
                executeWatchClear();
                break;
            default:
                break;
        }
    }

    private static void executeWatchAdd(ICommandSender sender, String[] args) {
        // args[2]="add", args[3]="pre"|"post", args[4]=exp_name, args[5..]=exp
        if (args.length < 6) {
            return;
        }
        if (!isClientSide()) {
            return;
        }

        String phase = args[3];
        MolangWatchRegistry.EvaluationPhase evalPhase;
        if ("pre".equals(phase)) {
            evalPhase = MolangWatchRegistry.EvaluationPhase.PRE_ANIMATION;
        } else if ("post".equals(phase)) {
            evalPhase = MolangWatchRegistry.EvaluationPhase.POST_ANIMATION;
        } else {
            return;
        }

        String expName = args[4];
        StringBuilder sb = new StringBuilder();
        for (int i = 5; i < args.length; i++) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(args[i]);
        }
        String exp = sb.toString();

        try {
            IValue value = GeckoLibCache.parseSimpleExpression(exp);
            Minecraft.getMinecraft().addScheduledTask(() -> {
                PlayerCapability.get(Minecraft.getMinecraft().player).ifPresent(cap -> {
                    AnimationDebugOverlay.getMolangWatch().addWatch(evalPhase, expName, value);
                });
            });
        } catch (ParseException e) {
            sender.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.debug_animation.parser_error", e.getMessage()));
        }
    }

    private static void executeWatchRemove(ICommandSender sender, String[] args) {
        // args[2]="remove", args[3]=exp_name
        if (args.length < 4) {
            return;
        }
        if (!isClientSide()) {
            return;
        }

        String expName = args[3];
        Minecraft.getMinecraft().addScheduledTask(() -> {
            PlayerCapability.get(Minecraft.getMinecraft().player).ifPresent(cap -> {
                AnimationDebugOverlay.getMolangWatch().removeWatch(expName);
            });
        });
    }

    private static void executeWatchClear() {
        if (!isClientSide()) {
            return;
        }
        Minecraft.getMinecraft().addScheduledTask(() -> {
            PlayerCapability.get(Minecraft.getMinecraft().player).ifPresent(cap -> {
                AnimationDebugOverlay.getMolangWatch().clearAll();
            });
        });
    }

    // --- Execute expression ---

    private static void executeExpression(ICommandSender sender, String[] args) {
        // args[1]="execute", args[2..]=exp (greedy)
        if (args.length < 3) {
            return;
        }
        if (!isClientSide()) {
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 2; i < args.length; i++) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(args[i]);
        }
        String exp = sb.toString();

        try {
            IValue value = GeckoLibCache.parseSimpleExpression(exp);
            GeoEntity<?> geoEntity = AnimationDebugOverlay.getActiveModel();
            if (geoEntity == null) {
                geoEntity = PlayerCapability.get(Minecraft.getMinecraft().player).orElse(null);
            }
            if (geoEntity != null) {
                geoEntity.executeExpression(value, true, false, str ->
                        Minecraft.getMinecraft().player.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.debug_animation.result", str)));
            }
        } catch (ParseException e) {
            sender.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.debug_animation.parser_error", e.getMessage()));
        }
    }

    // --- Tab completions for "watch" ---

    private static List<String> getWatchTabCompletions(String[] args) {
        if (args.length == 3) {
            return filterStartsWith(java.util.Arrays.asList("add", "remove", "clear"), args[2]);
        }
        if (args.length > 3) {
            switch (args[2]) {
                case "add":
                    if (args.length == 4) {
                        return filterStartsWith(java.util.Arrays.asList("pre", "post"), args[3]);
                    }
                    // args[4] = exp_name (free text)
                    // args[5..] = exp (greedy, suggest vars)
                    if (args.length >= 6) {
                        return filterStartsWith(RootClientCommand.getVarsSuggestions(args[args.length - 1]), args[args.length - 1]);
                    }
                    break;
                case "remove":
                    // args[3] = exp_name
                    break;
                default:
                    break;
            }
        }
        return Collections.emptyList();
    }

    // --- Helpers ---

    private static List<String> filterStartsWith(List<String> candidates, String prefix) {
        List<String> result = new ArrayList<>();
        for (String s : candidates) {
            if (s.startsWith(prefix)) {
                result.add(s);
            }
        }
        return result;
    }

    private static boolean isClientSide() {
        return Minecraft.getMinecraft() != null && Minecraft.getMinecraft().player != null;
    }
}
