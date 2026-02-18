package net.moraband.chatforge.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

/**
 * Handles the /hex command.
 */
public class HexCommand implements CommandExecutor, TabCompleter {

    private final String adminPermission;
    private final MiniMessage miniMessage;
    private final boolean enableHexCommands;

    public HexCommand(String adminPermission, MiniMessage miniMessage, boolean enableHexCommands) {
        this.adminPermission = adminPermission;
        this.miniMessage = miniMessage;
        this.enableHexCommands = enableHexCommands;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission(adminPermission)) {
            sender.sendMessage("You don't have permission to use this command.");
            return true;
        }
        if (!enableHexCommands) {
            sender.sendMessage("Hex commands are disabled.");
            return true;
        }
        if (args.length >= 1 && args[0].equalsIgnoreCase("generate")) {
            if (args.length < 4) {
                sender.sendMessage("Usage: /hex generate <color1> <color2> <text>");
                return true;
            }
            String color1 = args[1];
            String color2 = args[2];
            String text = String.join(" ", java.util.Arrays.copyOfRange(args, 3, args.length));
            String gradient = "<gradient:" + color1 + ":" + color2 + ">" + text + "</gradient>";
            Component display = Component.text("Generated gradient: ").append(miniMessage.deserialize(gradient)).clickEvent(ClickEvent.copyToClipboard(gradient));
            sender.sendMessage(display);
            return true;
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return List.of("generate");
        }
        return Collections.emptyList();
    }
}
