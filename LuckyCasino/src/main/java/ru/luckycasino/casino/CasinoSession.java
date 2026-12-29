package ru.luckycasino.casino;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class CasinoSession {

    private final UUID playerId;
    private long bet = 100;
    private boolean spinning;

    public CasinoSession(Player player, long defaultBet) {
        this.playerId = player.getUniqueId();
        this.bet = Math.max(10, defaultBet);
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(playerId);
    }

    public long getBet() {
        return bet;
    }

    public void setBet(long bet) {
        this.bet = Math.max(10, bet);
    }

    public boolean isSpinning() {
        return spinning;
    }

    public void setSpinning(boolean spinning) {
        this.spinning = spinning;
    }

    public void close() {
        Player player = getPlayer();
        if (player != null && player.getOpenInventory().getTopInventory() != null
                && player.getOpenInventory().getTopInventory().getHolder() instanceof CasinoInventory) {
            player.closeInventory();
        }
    }
}