package ru.luckycasino.casino;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import ru.luckycasino.LuckyCasino;

public final class CasinoGUI {

    public static final int SLOT_INFO = 4;
    public static final int SLOT_CHANCE_2 = 10;
    public static final int SLOT_CHANCE_3 = 12;
    public static final int SLOT_CHANCE_5 = 14;
    public static final int SLOT_CHANCE_10 = 16;
    public static final int SLOT_BET_MINUS = 19;
    public static final int SLOT_BET_DISPLAY = 22;
    public static final int SLOT_BET_PLUS = 25;
    public static final int SLOT_SPIN = 31;
    public static final int SLOT_BALANCE = 49;

    public static final int[] REEL_SLOTS = {20, 21, 22, 23, 24};

    private final LuckyCasino plugin;
    private final Random random = new Random();

    public CasinoGUI(LuckyCasino plugin) {
        this.plugin = plugin;
    }

    public void populate(Player player, Inventory inventory, CasinoSession session) {
        inventory.clear();
        long balance = plugin.getBalanceManager().get(player.getUniqueId());
        long bet = session.getBet();

        for (int slot = 0; slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, glass());
        }

        inventory.setItem(SLOT_INFO, infoButton());
        inventory.setItem(SLOT_CHANCE_2, chanceButton(2));
        inventory.setItem(SLOT_CHANCE_3, chanceButton(3));
        inventory.setItem(SLOT_CHANCE_5, chanceButton(5));
        inventory.setItem(SLOT_CHANCE_10, chanceButton(10));

        for (int slot : REEL_SLOTS) {
            inventory.setItem(slot, reelCell(Component.empty(), Material.BLACK_STAINED_GLASS_PANE));
        }

        inventory.setItem(SLOT_BET_MINUS, betButton(bet, balance, false));
        inventory.setItem(SLOT_BET_DISPLAY, betDisplay(bet));
        inventory.setItem(SLOT_BET_PLUS, betButton(bet, balance, true));
        inventory.setItem(SLOT_SPIN, spinButton());
        inventory.setItem(SLOT_BALANCE, balanceDisplay(balance));
    }

    public ItemStack glass() {
        ItemStack stack = new ItemStack(Material.LIGHT_BLUE_STAINED_GLASS_PANE);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.empty());
        stack.setItemMeta(meta);
        return stack;
    }

    public ItemStack reelCell(Component name, Material material) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (name != null) {
            meta.displayName(name);
        }
        stack.setItemMeta(meta);
        return stack;
    }

    public ItemStack decorative(Material material, Component name, List<Component> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (name != null) {
            meta.displayName(name);
        }
        if (lore != null) {
            meta.lore(lore);
        }
        stack.setItemMeta(meta);
        return stack;
    }

    public ItemStack betButton(long bet, long balance, boolean plus) {
        Material material = plus ? Material.EMERALD : Material.REDSTONE;
        Component name = Component.text(plus ? "ПОДНЯТЬ СТАВКУ" : "УМЕНЬШИТЬ СТАВКУ")
                .color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD);
        List<Component> lore = List.of(
                Component.text(plus ? "Ставка +10%" : "Ставка -10%").color(NamedTextColor.GRAY),
                Component.text("Текущая ставка: " + bet).color(NamedTextColor.YELLOW),
                Component.text("Баланс: " + balance).color(NamedTextColor.GREEN),
                Component.text("Минимум: " + plugin.getCasinoConfig().minBet()).color(NamedTextColor.DARK_GRAY)
        );
        return decorate(material, name, lore);
    }

    private ItemStack decorate(Material material, Component name, List<Component> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(name);
        meta.lore(lore);
        stack.setItemMeta(meta);
        return stack;
    }

    public ItemStack betDisplay(long bet) {
        ItemStack stack = new ItemStack(Material.GOLD_NUGGET);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text("Ваша ставка").color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD));
        meta.lore(List.of(
                Component.text(Long.toString(bet)).color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD),
                Component.text("Монет в игре").color(NamedTextColor.GRAY)
        ));
        stack.setItemMeta(meta);
        return stack;
    }

    public ItemStack spinButton() {
        ItemStack stack = new ItemStack(Material.SLIME_BALL);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text("КРУТИТЬ БАРАБАН").color(NamedTextColor.GREEN).decorate(TextDecoration.BOLD));
        meta.lore(List.of(
                Component.text("Нажми, чтобы испытать удачу!").color(NamedTextColor.GRAY)
        ));
        stack.setItemMeta(meta);
        return stack;
    }

    public ItemStack balanceDisplay(long balance) {
        ItemStack stack = new ItemStack(Material.EMERALD);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text("Ваш баланс").color(NamedTextColor.GREEN).decorate(TextDecoration.BOLD));
        meta.lore(List.of(
                Component.text(balance + " монет").color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD)
        ));
        stack.setItemMeta(meta);
        return stack;
    }

    public ItemStack infoButton() {
        ItemStack stack = new ItemStack(Material.BOOK);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text("Правила казино").color(NamedTextColor.AQUA).decorate(TextDecoration.BOLD));
        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("Выбери множитель, поставь ставку и крути барабан.").color(NamedTextColor.GRAY));
        lore.add(Component.text("Выигрыш = ставка × множитель.").color(NamedTextColor.GRAY));
        lore.add(Component.empty());
        lore.add(Component.text("Шансы выигрыша:").color(NamedTextColor.YELLOW));
        for (Integer mult : List.of(2, 3, 5, 10)) {
            if (plugin.getCasinoConfig().hasMultiplier(mult)) {
                lore.add(Component.text("×" + mult + " — " + plugin.getCasinoConfig().chanceOf(mult) + "%")
                        .color(NamedTextColor.AQUA));
            }
        }
        lore.add(Component.empty());
        lore.add(Component.text("Барабан выбирает кнопку-множитель,").color(NamedTextColor.GRAY));
        lore.add(Component.text("на которую ты нажал перед этим.").color(NamedTextColor.GRAY));
        meta.lore(lore);
        stack.setItemMeta(meta);
        return stack;
    }

    public ItemStack chanceButton(int multiplier) {
        double chance = plugin.getCasinoConfig().chanceOf(multiplier);
        Material material = switch (multiplier) {
            case 2 -> Material.IRON_INGOT;
            case 3 -> Material.GOLD_INGOT;
            case 5 -> Material.EMERALD;
            default -> Material.DIAMOND;
        };
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text("×" + multiplier).color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD));
        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("Нажми, чтобы выбрать этот множитель").color(NamedTextColor.GRAY));
        lore.add(Component.text("Выигрыш: ставка ×" + multiplier).color(NamedTextColor.YELLOW));
        lore.add(Component.text("Шанс: " + chance + "%").color(NamedTextColor.AQUA));
        meta.lore(lore);
        stack.setItemMeta(meta);
        return stack;
    }

    public Random getRandom() {
        return random;
    }
}