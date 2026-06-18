package com.scratchdev.sparkchats.listener;

import com.scratchdev.sparkchats.SparkChats;
import com.scratchdev.sparkchats.model.ChatChannel;
import com.scratchdev.sparkchats.util.ColorUtil;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class ChatListener implements Listener {

    private final SparkChats plugin;

    public ChatListener(SparkChats plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        ChatChannel channel = plugin.getChatManager().getToggledChannel(player.getUniqueId());

        if (channel == null) return;

        if (!channel.isEnabled()) {
            plugin.getChatManager().removeToggle(player.getUniqueId());
            return;
        }

        event.setCancelled(true);

        String message = PlainTextComponentSerializer.plainText().serialize(event.message());
        String format = ColorUtil.toMiniMessage(channel.getPrefix()) + " " + player.getName() + ": " + message;

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.hasPermission(channel.getPermission())) {
                online.sendMessage(ColorUtil.parse(format));
            }
        }
    }
}
