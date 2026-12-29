package ru.luckycasino.economy;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class BalanceManager {

    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, Long> balances = new HashMap<>();
    private boolean dirty;

    public BalanceManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "balances.yml");
        load();
    }

    private void load() {
        if (!file.exists()) {
            return;
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        for (String key : config.getKeys(false)) {
            try {
                balances.put(UUID.fromString(key), config.getLong(key));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public long get(UUID id) {
        return balances.getOrDefault(id, (long) plugin.getConfig().getInt("balance.start", 1000));
    }

    public long set(UUID id, long value) {
        long clamped = Math.max(0, value);
        balances.put(id, clamped);
        dirty = true;
        return clamped;
    }

    public long add(UUID id, long delta) {
        return set(id, get(id) + delta);
    }

    public boolean has(UUID id, long amount) {
        return get(id) >= amount;
    }

    public boolean take(UUID id, long amount) {
        if (amount <= 0 || !has(id, amount)) {
            return false;
        }
        add(id, -amount);
        return true;
    }

    public void saveIfDirty() {
        if (dirty) {
            save();
        }
    }

    public void save() {
        YamlConfiguration config = new YamlConfiguration();
        balances.forEach((key, value) -> config.set(key.toString(), value));
        try {
            file.getParentFile().mkdirs();
            config.save(file);
            dirty = false;
        } catch (IOException e) {
            plugin.getLogger().warning("Не удалось сохранить балансы: " + e.getMessage());
        }
    }
}
