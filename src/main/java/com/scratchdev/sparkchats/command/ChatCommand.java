package com.scratchdev.sparkchats.command;

import com.scratchdev.sparkchats.SparkChats;
import com.scratchdev.sparkchats.model.ChatChannel;
import com.scratchdev.sparkchats.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class ChatCommand implements CommandExecutor {

    private final SparkChats plugin;

    public ChatCommand(SparkChats plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        ChatChannel channel = plugin.getChatManager().getChannelByCommand(command.getName());
        if (channel == null) return true;

        if (!channel.isEnabled()) {
            plugin.getMessageManager().send(player, "chat-disabled-error");
            return true;
        }

        if (!player.hasPermission(channel.getPermission())) {
            plugin.getMessageManager().send(player, "no-permission");
            return true;
        }

        if (args.length == 0) {
            toggleChannel(player, channel);
        } else {
            sendMessage(player, channel, String.join(" ", args));
        }

        return true;
    }

    private void toggleChannel(Player player, ChatChannel channel) {
        ChatChannel current = plugin.getChatManager().getToggledChannel(player.getUniqueId());

        if (current != null && current.getName().equals(channel.getName())) {
            plugin.getChatManager().removeToggle(player.getUniqueId());
            plugin.getMessageManager().send(player, "chat-disabled", Map.of("chat", channel.getName()));
        } else {
            plugin.getChatManager().setToggledChannel(player.getUniqueId(), channel);
            plugin.getMessageManager().send(player, "chat-enabled", Map.of("chat", channel.getName()));
        }
    }

    private void sendMessage(Player player, ChatChannel channel, String message) {
        String format = ColorUtil.toMiniMessage(channel.getPrefix()) + " " + player.getName() + ": " + message;

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.hasPermission(channel.getPermission())) {
                online.sendMessage(ColorUtil.parse(format));
            }
        }
    }
}
