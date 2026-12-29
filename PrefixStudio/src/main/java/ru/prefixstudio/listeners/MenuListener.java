package ru.prefixstudio.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import ru.prefixstudio.PrefixStudioPlugin;
import ru.prefixstudio.menu.PrefixMenuHolder;

public final class MenuListener implements Listener {

  private final PrefixStudioPlugin plugin;

  public MenuListener(PrefixStudioPlugin plugin) {
    this.plugin = plugin;
  }

  @EventHandler(priority = EventPriority.HIGHEST)
  public void onClick(InventoryClickEvent event) {
    Inventory top = event.getView().getTopInventory();
    if (!(top.getHolder() instanceof PrefixMenuHolder holder)) {
      return;
    }
    event.setCancelled(true);
    if (!(event.getWhoClicked() instanceof Player player)) {
      return;
    }
    Inventory clicked = event.getClickedInventory();
    if (clicked == null || !(clicked.getHolder() instanceof PrefixMenuHolder)) {
      return;
    }
    int slot = event.getRawSlot();
    if (slot < 0 || slot >= top.getSize()) {
      return;
    }
    plugin.getMenuManager().handleClick(player, holder, top, slot);
  }

  @EventHandler(priority = EventPriority.HIGHEST)
  public void onDrag(InventoryDragEvent event) {
    if (event.getView().getTopInventory().getHolder() instanceof PrefixMenuHolder) {
      event.setCancelled(true);
    }
  }
}
