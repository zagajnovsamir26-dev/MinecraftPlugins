package ru.luckycasino.listener;

import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import ru.luckycasino.LuckyCasino;
import ru.luckycasino.casino.CasinoGUI;
import ru.luckycasino.casino.CasinoInventory;
import ru.luckycasino.casino.CasinoSession;
import ru.luckycasino.casino.SpinEngine;

public final class CasinoListener implements Listener {

    private final LuckyCasino plugin;
    private final SpinEngine spinEngine;

    public CasinoListener(LuckyCasino plugin) {
        this.plugin = plugin;
        this.spinEngine = new SpinEngine(plugin);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof CasinoInventory)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (event.getClickedInventory() == null || event.getClickedInventory() != top) {
            return;
        }

        CasinoSession session = plugin.sessionOf(player.getUniqueId());
        if (session == null) {
            return;
        }

        int slot = event.getSlot();
        if (slot == CasinoGUI.SLOT_INFO) {
            return;
        }

        if (session.isSpinning()) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.6f, 0.6f);
            return;
        }

        long balance = plugin.getBalanceManager().get(player.getUniqueId());
        long bet = session.getBet();
        CasinoGUI gui = plugin.getCasinoGUI();

        switch (slot) {
            case CasinoGUI.SLOT_BET_MINUS -> {
                long next = Math.max(plugin.getCasinoConfig().minBet(), bet - Math.max(1L, bet / 10));
                session.setBet(next);
                refresh(player, session, gui, top);
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.2f);
            }
            case CasinoGUI.SLOT_BET_PLUS -> {
                long next = Math.min(plugin.getCasinoConfig().maxBet(), bet + Math.max(1L, bet / 10));
                session.setBet(next);
                refresh(player, session, gui, top);
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.2f);
            }
            case CasinoGUI.SLOT_CHANCE_2, CasinoGUI.SLOT_CHANCE_3,
                 CasinoGUI.SLOT_CHANCE_5, CasinoGUI.SLOT_CHANCE_10 -> {
                int multiplier = slot == CasinoGUI.SLOT_CHANCE_2 ? 2
                        : slot == CasinoGUI.SLOT_CHANCE_3 ? 3
                        : slot == CasinoGUI.SLOT_CHANCE_5 ? 5 : 10;
                spinEngine.startSpin(player, session, multiplier, top);
            }
            default -> {
            }
        }
    }

    private void refresh(Player player, CasinoSession session, CasinoGUI gui, Inventory top) {
        gui.populate(player, top, session);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof CasinoInventory)) {
            return;
        }
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        CasinoSession session = plugin.sessionOf(player.getUniqueId());
        if (session != null && session.isSpinning()) {
            spinEngine.cancelSpin(player, session);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        spinEngine.cancelSpin(player, plugin.sessionOf(player.getUniqueId()));
        plugin.removeSession(player.getUniqueId());
    }
}