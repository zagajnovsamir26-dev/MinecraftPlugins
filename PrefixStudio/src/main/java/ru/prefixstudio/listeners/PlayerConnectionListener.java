package ru.prefixstudio.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import ru.prefixstudio.PrefixStudioPlugin;

public final class PlayerConnectionListener implements Listener {

  private final PrefixStudioPlugin plugin;

  public PlayerConnectionListener(PrefixStudioPlugin plugin) {
    this.plugin = plugin;
  }

  @EventHandler
  public void onJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    boolean firstTime = plugin.getStore().getIfPresent(player.getUniqueId()) == null;

    plugin
        .getServer()
        .getScheduler()
        .runTask(
            plugin,
            () -> {
              plugin.getMenuManager().applyTab(player);
              plugin.getMenuManager().updateTabHeaderFooter();
            });

    if (firstTime && plugin.getSettings().isJoinHintEnabled()) {
      plugin
          .getServer()
          .getScheduler()
          .runTaskLater(
              plugin,
              () -> {
                if (player.isOnline()
                    && plugin.getStore().getIfPresent(player.getUniqueId()) == null) {
                  plugin.getMessages().send(player, "join-hint");
                }
              },
              40L);
    }
  }

  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    plugin.getInputManager().cancel(event.getPlayer().getUniqueId());
    plugin
        .getServer()
        .getScheduler()
        .runTask(plugin, () -> plugin.getMenuManager().updateTabHeaderFooter());
  }

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onCommand(PlayerCommandPreprocessEvent event) {
    plugin.getInputManager().cancel(event.getPlayer().getUniqueId());
  }
}
