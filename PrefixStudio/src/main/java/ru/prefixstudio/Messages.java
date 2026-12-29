package ru.prefixstudio;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class Messages {

  private static final MiniMessage MM = MiniMessage.miniMessage();

  private final PrefixStudioPlugin plugin;
  private YamlConfiguration file = new YamlConfiguration();

  public Messages(PrefixStudioPlugin plugin) {
    this.plugin = plugin;
  }

  public void load() {
    File messagesFile = new File(plugin.getDataFolder(), "messages.yml");
    if (!messagesFile.exists()) {
      plugin.saveResource("messages.yml", false);
    }
    file = YamlConfiguration.loadConfiguration(messagesFile);
    try (InputStream in = plugin.getResource("messages.yml")) {
      if (in != null) {
        YamlConfiguration defaults =
            YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
        file.setDefaults(defaults);
      }
    } catch (Exception e) {
      plugin.getLogger().warning("Не удалось прочитать встроенный messages.yml: " + e.getMessage());
    }
  }

  public String raw(String key) {
    String value = file.getString(key);
    return value == null ? key : value;
  }

  public Component get(String key, String... placeholders) {
    String value = raw(key);
    for (int i = 0; i + 1 < placeholders.length; i += 2) {
      value = value.replace("%" + placeholders[i] + "%", placeholders[i + 1]);
    }
    return MM.deserialize(value);
  }

  public void send(CommandSender receiver, String key, String... placeholders) {
    send(receiver, get(key, placeholders));
  }

  public void send(CommandSender receiver, Component body) {
    String prefix = raw("prefix");
    if (prefix.isBlank()) {
      receiver.sendMessage(body);
    } else {
      receiver.sendMessage(Component.text().append(MM.deserialize(prefix)).append(body).build());
    }
  }
}
