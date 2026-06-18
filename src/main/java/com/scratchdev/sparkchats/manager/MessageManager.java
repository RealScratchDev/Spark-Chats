package com.scratchdev.sparkchats.manager;

import com.scratchdev.sparkchats.util.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Collections;
import java.util.Map;

public class MessageManager {

    private final JavaPlugin plugin;
    private FileConfiguration messages;

    public MessageManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        this.messages = YamlConfiguration.loadConfiguration(file);
    }

    public Component get(String key) {
        return get(key, Collections.emptyMap());
    }

    public Component get(String key, Map<String, String> placeholders) {
        String raw = messages.getString(key);
        if (raw == null) {
            return Component.text("Missing message: " + key);
        }
        return ColorUtil.parse(raw, placeholders);
    }

    public void send(CommandSender recipient, String key) {
        recipient.sendMessage(get(key));
    }

    public void send(CommandSender recipient, String key, Map<String, String> placeholders) {
        recipient.sendMessage(get(key, placeholders));
    }
}
