package com.elfmcys.yesstevemodel.command.subcommands.client;

import com.elfmcys.yesstevemodel.capability.PlayerCapability;
import com.elfmcys.yesstevemodel.client.animation.molang.MolangWatchRegistry;
import com.elfmcys.yesstevemodel.client.renderer.AnimationDebugOverlay;
import com.elfmcys.yesstevemodel.command.RootClientCommand;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.value.IValue;
import com.elfmcys.yesstevemodel.geckolib3.resource.GeckoLibCache;
import com.elfmcys.yesstevemodel.molang.parser.ParseException;
import net.minecraft.client.Minecraft;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentTranslation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class WatchCommand {

    // /ysmclient watch var <exp>
    // /ysmclient watch state <controller>
    // /ysmclient watch clear
    //
    // args passed from RootClientCommand (after stripping "ysmclient"):
    // args[0] = "watch"
    // args[1] = "var" | "state" | "clear"
    // For var: args[2..] = exp (greedy)
    // For state: args[2..] = controller (greedy)

    public static void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 2) {
            return;
        }

        switch (args[1]) {
            case "var":
                executeWatchVar(sender, args);
                break;
            case "state":
                executeWatchState(sender, args);
                break;
            case "clear":
                executeWatchClear();
                break;
            default:
                break;
        }
    }

    public static List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args) {
        // args[0] = "watch"
        if (args.length == 2) {
            return filterStartsWith(Arrays.asList("var", "state", "clear"), args[1]);
        }
        if (args.length > 2) {
            switch (args[1]) {
                case "var":
                    return filterStartsWith(RootClientCommand.getVarsSuggestions(args[args.length - 1]), args[args.length - 1]);
                case "state":
                    return filterStartsWith(RootClientCommand.getControllersSuggestions(args[args.length - 1]), args[args.length - 1]);
                default:
                    break;
            }
        }
        return Collections.emptyList();
    }

    private static void executeWatchVar(ICommandSender sender, String[] args) {
        // args[1]="var", args[2..]=exp (greedy)
        if (args.length < 3 || !isClientSide()) {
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
            Minecraft mc = Minecraft.getMinecraft();
            mc.addScheduledTask(() -> {
                PlayerCapability.get(mc.player).ifPresent(cap -> {
                    AnimationDebugOverlay.getMolangWatch().addWatch(MolangWatchRegistry.EvaluationPhase.POST_ANIMATION, exp, value);
                    if (!AnimationDebugOverlay.isDebugActive()) {
                        AnimationDebugOverlay.tryUpdateFromLocalPlayer();
                    }
                });
            });
        } catch (ParseException e) {
            sender.sendMessage(new TextComponentTranslation("message.yes_steve_model.model.debug_animation.parser_error", e.getMessage()));
        }
    }

    private static void executeWatchClear() {
        if (!isClientSide()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            PlayerCapability.get(mc.player).ifPresent(cap -> AnimationDebugOverlay.getMolangWatch().clearAll());
        });
        AnimationDebugOverlay.clearDebugLines();
    }

    private static void executeWatchState(ICommandSender sender, String[] args) {
        // args[1]="state", args[2..]=controller (greedy)
        if (args.length < 3 || !isClientSide()) {
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 2; i < args.length; i++) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(args[i]);
        }
        String controller = sb.toString();

        AnimationDebugOverlay.addDebugLine(controller);
        if (!AnimationDebugOverlay.isDebugActive()) {
            AnimationDebugOverlay.tryUpdateFromLocalPlayer();
        }
    }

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
