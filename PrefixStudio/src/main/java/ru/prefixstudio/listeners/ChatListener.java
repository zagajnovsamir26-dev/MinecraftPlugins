package ru.prefixstudio.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import ru.prefixstudio.PrefixStudioPlugin;

public final class ChatListener implements Listener {

  private final PrefixStudioPlugin plugin;

  public ChatListener(PrefixStudioPlugin plugin) {
    this.plugin = plugin;
  }

  @EventHandler(priority = EventPriority.LOWEST)
  public void onChat(AsyncChatEvent event) {
    Player player = event.getPlayer();
    if (plugin.getInputManager().isPending(player.getUniqueId())) {
      event.setCancelled(true);
      String raw = PlainTextComponentSerializer.plainText().serialize(event.originalMessage());
      plugin
          .getServer()
          .getScheduler()
          .runTask(plugin, () -> plugin.getInputManager().handleChat(player, raw));
      return;
    }
    if (event.isCancelled()) {
      return;
    }
    event.renderer(
        (source, displayName, message, viewer) ->
            plugin.getChatFormatter().format(source, displayName, message));
  }
}
