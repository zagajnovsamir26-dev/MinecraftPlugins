package ru.prefixstudio;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class InputManager {

  private static final String CANCEL_WORD = "отмена";

  private final PrefixStudioPlugin plugin;
  private final Map<UUID, Long> pending = new ConcurrentHashMap<>();

  public InputManager(PrefixStudioPlugin plugin) {
    this.plugin = plugin;
  }

  public void start(Player player) {
    rearm(player);
    Settings settings = plugin.getSettings();
    plugin
        .getMessages()
        .send(
            player,
            "input-started",
            "min",
            String.valueOf(settings.getMinLength()),
            "max",
            String.valueOf(settings.getMaxLength()));
  }

  public boolean isPending(UUID uuid) {
    return pending.containsKey(uuid);
  }

  public void cancel(UUID uuid) {
    pending.remove(uuid);
  }

  public void handleChat(Player player, String raw) {
    UUID uuid = player.getUniqueId();
    Long expiresAt = pending.remove(uuid);
    if (expiresAt == null) {
      return;
    }
    Messages messages = plugin.getMessages();
    Settings settings = plugin.getSettings();

    if (System.currentTimeMillis() > expiresAt) {
      messages.send(player, "input-expired");
      plugin.getMenuManager().openMain(player);
      return;
    }

    String text = raw == null ? "" : raw.trim().replaceAll("\\s+", " ");
    if (text.equalsIgnoreCase(CANCEL_WORD) || text.equalsIgnoreCase("cancel")) {
      messages.send(player, "input-cancelled");
      plugin.getMenuManager().openMain(player);
      return;
    }

    int length = text.codePointCount(0, text.length());
    if (length < settings.getMinLength()) {
      messages.send(player, "input-too-short", "min", String.valueOf(settings.getMinLength()));
      rearm(player);
      return;
    }
    if (length > settings.getMaxLength()) {
      messages.send(player, "input-too-long", "max", String.valueOf(settings.getMaxLength()));
      rearm(player);
      return;
    }
    if (isForbidden(text, settings)) {
      messages.send(player, "input-forbidden");
      rearm(player);
      return;
    }

    PrefixData data = plugin.getStore().get(uuid);
    data.setText(text);
    data.setEnabled(true);
    plugin.getStore().saveAsync();
    plugin.getMenuManager().applyTab(player);

    Component prefix = plugin.getRenderer().render(data);
    Component body =
        Component.text()
            .append(messages.get("input-set"))
            .append(prefix)
            .append(Component.text(".", NamedTextColor.GRAY))
            .build();
    messages.send(player, body);
    plugin.getMenuManager().openMain(player);
  }

  private void rearm(Player player) {
    long timeoutMillis = plugin.getSettings().getInputTimeoutSeconds() * 1000L;
    pending.put(player.getUniqueId(), System.currentTimeMillis() + timeoutMillis);
  }

  private boolean isForbidden(String text, Settings settings) {
    if (text.indexOf('<') >= 0
        || text.indexOf('>') >= 0
        || text.indexOf('§') >= 0
        || text.indexOf('\n') >= 0
        || text.indexOf('\r') >= 0) {
      return true;
    }
    String lower = text.toLowerCase(Locale.ROOT);
    for (String word : settings.getBlacklist()) {
      if (!word.isEmpty() && lower.contains(word)) {
        return true;
      }
    }
    return false;
  }
}
