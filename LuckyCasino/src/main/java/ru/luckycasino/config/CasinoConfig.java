package ru.luckycasino.config;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.plugin.java.JavaPlugin;

public final class CasinoConfig {

    private final JavaPlugin plugin;
    private final Map<Integer, Double> chances = new HashMap<>();

    public CasinoConfig(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.reloadConfig();
        chances.clear();
        var section = plugin.getConfig().getConfigurationSection("casino.chances");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                try {
                    chances.put(Integer.parseInt(key), section.getDouble(key));
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    public int startBalance() {
        return Math.max(0, plugin.getConfig().getInt("balance.start", 1000));
    }

    public int minBet() {
        return Math.max(1, plugin.getConfig().getInt("balance.min-bet", 10));
    }

    public long maxBet() {
        return Math.max(1, plugin.getConfig().getLong("balance.max-bet", 1_000_000L));
    }

    public long defaultBet() {
        return Math.max(1, plugin.getConfig().getLong("bet.default", 100));
    }

    public double chanceOf(int multiplier) {
        return chances.getOrDefault(multiplier, 0.0);
    }

    public boolean hasMultiplier(int multiplier) {
        return chances.containsKey(multiplier);
    }
}