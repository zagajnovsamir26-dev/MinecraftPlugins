package ru.luckycasino.casino;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitTask;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import ru.luckycasino.LuckyCasino;

public final class SpinEngine {

    private static final int TOTAL_TICKS = 64;
    private static final int REEL_STEP = 2;

    private final LuckyCasino plugin;
    private final Map<UUID, BukkitTask> tasks = new HashMap<>();
    private final Map<UUID, UUID> active = new HashMap<>();

    private static final Material[] SYMBOLS = {
            Material.GOLD_INGOT, Material.EMERALD, Material.DIAMOND,
            Material.REDSTONE, Material.LAPIS_LAZULI, Material.NETHERITE_INGOT,
            Material.COAL, Material.SLIME_BALL, Material.FIRE_CHARGE
    };

    public SpinEngine(LuckyCasino plugin) {
        this.plugin = plugin;
    }

    public boolean startSpin(Player player, CasinoSession session, int multiplier, Inventory inventory) {
        if (session.isSpinning() || active.containsKey(player.getUniqueId())) {
            return false;
        }
        long bet = session.getBet();
        if (!plugin.getBalanceManager().take(player.getUniqueId(), bet)) {
            player.sendMessage(ChatColor.RED + "Недостаточно монет! Нужно: " + bet);
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.6f, 0.6f);
            return false;
        }
        session.setSpinning(true);

        boolean win = rollWin(multiplier);
        int wins = win ? 1 + plugin.getCasinoGUI().getRandom().nextInt(3) : 0;

        UUID spinId = UUID.randomUUID();
        active.put(player.getUniqueId(), spinId);

        long lockedBet = bet;
        BukkitTask anim = Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            private int tick;

            @Override
            public void run() {
                if (!Objects.equals(active.get(player.getUniqueId()), spinId)) {
                    return;
                }
                tick++;
                boolean dramatic = tick % 10 == 0;
                for (int i = 0; i < CasinoGUI.REEL_SLOTS.length; i++) {
                    if (dramatic && tick > TOTAL_TICKS - 12) {
                        // финальные тики: замедленное вращение, показываем символы дольше
                        if (tick % 4 == 0) {
                            inventory.setItem(CasinoGUI.REEL_SLOTS[i], symbol(i));
                        }
                    } else {
                        inventory.setItem(CasinoGUI.REEL_SLOTS[i], symbol(i));
                    }
                }
                int beat = tick % 3;
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.35f,
                        1.0f + beat * 0.12f + plugin.getCasinoGUI().getRandom().nextFloat() * 0.1f);
            }
        }, 1L, REEL_STEP);

        tasks.put(player.getUniqueId(), anim);
        Bukkit.getScheduler().runTaskLater(plugin,
                () -> finishSpin(player, session, spinId, inventory, multiplier, win, wins, lockedBet),
                TOTAL_TICKS);
        return true;
    }

    private boolean rollWin(int multiplier) {
        double chance = plugin.getCasinoConfig().chanceOf(multiplier);
        return plugin.getCasinoGUI().getRandom().nextDouble() * 100.0 < chance;
    }

    private ItemStack symbol(int index) {
        Material material = SYMBOLS[plugin.getCasinoGUI().getRandom().nextInt(SYMBOLS.length)];
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(Component.text("✦").color(NamedTextColor.GOLD).decorate(TextDecoration.BOLD));
        stack.setItemMeta(meta);
        return stack;
    }

    private void finishSpin(Player player, CasinoSession session, UUID spinId, Inventory inventory,
                            int multiplier, boolean win, int wins, long bet) {
        if (!Objects.equals(active.remove(player.getUniqueId()), spinId)) {
            return;
        }
        BukkitTask task = tasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
        session.setSpinning(false);

        if (!player.isOnline() || player.getOpenInventory().getTopInventory() == null
                || !(player.getOpenInventory().getTopInventory().getHolder() instanceof CasinoInventory)) {
            return;
        }
        Inventory top = player.getOpenInventory().getTopInventory();

        if (win) {
            long winAmount = bet * multiplier;
            plugin.getBalanceManager().add(player.getUniqueId(), winAmount + bet);
            showResult(top, true, wins, bet, winAmount, multiplier);
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.9f, 1.1f);
            player.sendMessage(ChatColor.GOLD + "Выпало " + wins + " из 5 — ВЫИГРЫШ ×"
                    + multiplier + "! +" + winAmount + " монет (ставка возвращена).");
        } else {
            showResult(top, false, 0, bet, 0, multiplier);
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.8f, 0.5f);
            player.sendMessage(ChatColor.RED + "Не повезло... Ставка " + bet + " сгорела.");
        }
    }

    private void showResult(Inventory inventory, boolean win, int wins, long bet, long winAmount, int multiplier) {
        for (int i = 0; i < CasinoGUI.REEL_SLOTS.length; i++) {
            Material material;
            if (win) {
                material = i < wins ? Material.GOLD_BLOCK : Material.COAL_BLOCK;
            } else {
                material = i == 2 ? Material.REDSTONE_BLOCK : Material.COAL_BLOCK;
            }
            ItemStack stack = new ItemStack(material);
            ItemMeta meta = stack.getItemMeta();
            meta.displayName(Component.text(win ? "ВЫИГРЫШ" : "НЕ ПОВЕЗЛО")
                    .color(win ? NamedTextColor.GOLD : NamedTextColor.RED)
                    .decorate(TextDecoration.BOLD));
            meta.lore(List.of(
                    Component.text("Ставка: " + bet).color(NamedTextColor.GRAY),
                    Component.text(win ? "Выигрыш: +" + winAmount + " (×" + multiplier + ")"
                            : "Ставка сгорела").color(win ? NamedTextColor.GREEN : NamedTextColor.DARK_RED)
            ));
            stack.setItemMeta(meta);
            inventory.setItem(CasinoGUI.REEL_SLOTS[i], stack);
        }
    }

    public void cancelSpin(Player player, CasinoSession session) {
        UUID spinId = active.remove(player.getUniqueId());
        if (spinId == null || session == null) {
            return;
        }
        BukkitTask task = tasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
        long bet = session.getBet();
        plugin.getBalanceManager().add(player.getUniqueId(), bet);
        session.setSpinning(false);
    }
}
