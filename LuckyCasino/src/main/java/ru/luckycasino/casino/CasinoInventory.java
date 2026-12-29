package ru.luckycasino.casino;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import net.kyori.adventure.text.minimessage.MiniMessage;

public final class CasinoInventory implements InventoryHolder {

    private final Inventory inventory;

    public CasinoInventory() {
        this.inventory = Bukkit.createInventory(
                this,
                54,
                MiniMessage.miniMessage().deserialize("<gradient:#ffd700:#ff8c00><bold>Lucky Casino</bold></gradient>")
        );
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}