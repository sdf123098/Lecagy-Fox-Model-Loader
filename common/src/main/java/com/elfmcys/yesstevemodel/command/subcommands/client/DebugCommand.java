package com.elfmcys.yesstevemodel.command.subcommands.client;

import com.elfmcys.yesstevemodel.client.renderer.AnimationDebugOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DebugCommand {

    // /ysmclient debug <target>
    // args[0] = "debug"
    // args[1] = target (entity name or ID)

    public static void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 2) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.world == null) {
            return;
        }

        WorldClient world = mc.world;
        String targetName = args[1];

        // Try to find by player name first
        for (EntityPlayer player : world.playerEntities) {
            if (player.getName().equals(targetName)) {
                AnimationDebugOverlay.tryUpdateFromEntity(player);
                return;
            }
        }

        // Try to parse as entity ID
        try {
            int entityId = Integer.parseInt(targetName);
            Entity entity = world.getEntityByID(entityId);
            if (entity != null) {
                AnimationDebugOverlay.tryUpdateFromEntity(entity);
            }
        } catch (NumberFormatException ignored) {
        }
    }

    public static List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length == 2) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && mc.world != null) {
                List<String> names = new ArrayList<>();
                for (EntityPlayer player : mc.world.playerEntities) {
                    names.add(player.getName());
                }
                return CommandBase.getListOfStringsMatchingLastWord(args, names.toArray(new String[0]));
            }
        }
        return Collections.emptyList();
    }
}
