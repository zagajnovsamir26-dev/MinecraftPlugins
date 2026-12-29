package ru.luckycasino;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

import ru.luckycasino.casino.CasinoGUI;
import ru.luckycasino.casino.CasinoSession;
import ru.luckycasino.command.CasinoCommand;
import ru.luckycasino.config.CasinoConfig;
import ru.luckycasino.economy.BalanceManager;
import ru.luckycasino.listener.CasinoListener;

public final class LuckyCasino extends JavaPlugin {

    public static NamespacedKey KEY_BET;
    public static NamespacedKey KEY_MULT;

    private static LuckyCasino instance;

    private CasinoConfig casinoConfig;
    private BalanceManager balanceManager;
    private CasinoGUI casinoGUI;
    private final Map<UUID, CasinoSession> sessions = new HashMap<>();

    @Override
    public void onEnable() {
        instance = this;
        KEY_BET = new NamespacedKey(this, "casino_bet");
        KEY_MULT = new NamespacedKey(this, "casino_mult");

        saveDefaultConfig();
        casinoConfig = new CasinoConfig(this);
        balanceManager = new BalanceManager(this);
        casinoGUI = new CasinoGUI(this);

        getCommand("casino").setExecutor(new CasinoCommand(this));
        getServer().getPluginManager().registerEvents(new CasinoListener(this), this);

        getServer().getScheduler().runTaskTimer(this, balanceManager::saveIfDirty, 1200L, 1200L);

        getLogger().info("LuckyCasino включён (Paper 1.21.11). Готово к игре!");
    }

    @Override
    public void onDisable() {
        for (CasinoSession session : sessions.values()) {
            session.close();
        }
        sessions.clear();
        balanceManager.save();
    }

    public static LuckyCasino get() {
        return instance;
    }

    public CasinoConfig getCasinoConfig() {
        return casinoConfig;
    }

    public BalanceManager getBalanceManager() {
        return balanceManager;
    }

    public CasinoGUI getCasinoGUI() {
        return casinoGUI;
    }

    public CasinoSession sessionOf(UUID id) {
        return sessions.get(id);
    }

    public void registerSession(UUID id, CasinoSession session) {
        sessions.put(id, session);
    }

    public CasinoSession removeSession(UUID id) {
        return sessions.remove(id);
    }
}