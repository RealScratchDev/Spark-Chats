package com.scratchdev.sparkchats.command;

import com.scratchdev.sparkchats.SparkChats;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class ReloadCommand implements CommandExecutor {

    private final SparkChats plugin;

    public ReloadCommand(SparkChats plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("spark.command.chatsreload")) {
            plugin.getMessageManager().send(sender, "no-permission");
            return true;
        }

        plugin.reload();
        plugin.getMessageManager().send(sender, "reload-success");
        return true;
    }
}
