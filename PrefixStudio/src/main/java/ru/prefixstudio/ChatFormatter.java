package ru.prefixstudio;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class ChatFormatter {

  private final PrefixStudioPlugin plugin;

  public ChatFormatter(PrefixStudioPlugin plugin) {
    this.plugin = plugin;
  }

  public Component format(Player source, Component playerName, Component message) {
    PrefixData data = plugin.getStore().getIfPresent(source.getUniqueId());
    Component prefix =
        (data != null && data.hasVisiblePrefix()) ? plugin.getRenderer().render(data) : null;

    Map<String, Component> placeholders = new HashMap<>();
    placeholders.put(
        "prefix",
        prefix == null
            ? Component.empty()
            : Component.text().append(prefix).append(Component.text(" ")).build());
    placeholders.put("player", playerName);
    placeholders.put("message", message);
    return MiniTemplate.render(plugin.getSettings().getChatFormat(), placeholders);
  }
}
