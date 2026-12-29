package ru.luckycasino.command;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import ru.luckycasino.LuckyCasino;
import ru.luckycasino.casino.CasinoGUI;
import ru.luckycasino.casino.CasinoInventory;
import ru.luckycasino.casino.CasinoSession;

public final class CasinoCommand implements CommandExecutor {

    private final LuckyCasino plugin;

    public CasinoCommand(LuckyCasino plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "Команда доступна только игрокам.");
            return true;
        }

        if (args.length == 0) {
            openCasino(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "balance", "bal" -> showBalance(player);
            case "bet" -> setBet(player, args);
            case "give" -> give(player, args);
            case "take" -> take(player, args);
            case "reload" -> reload(player);
            default -> player.sendMessage(ChatColor.YELLOW + "Использование: /casino [balance|bet|give|take|reload]");
        }
        return true;
    }

    private void openCasino(Player player) {
        CasinoSession session = plugin.sessionOf(player.getUniqueId());
        if (session == null) {
            session = new CasinoSession(player, plugin.getCasinoConfig().defaultBet());
            plugin.registerSession(player.getUniqueId(), session);
        }
        if (session.isSpinning()) {
            player.sendMessage(ChatColor.RED + "Подожди, идёт вращение барабанов...");
            return;
        }
        CasinoInventory holder = new CasinoInventory();
        plugin.getCasinoGUI().populate(player, holder.getInventory(), session);
        player.openInventory(holder.getInventory());
    }

    private void showBalance(Player player) {
        long balance = plugin.getBalanceManager().get(player.getUniqueId());
        player.sendMessage(ChatColor.GOLD + "Ваш баланс: " + ChatColor.GREEN + balance + ChatColor.GOLD + " монет.");
    }

    private void setBet(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(ChatColor.YELLOW + "Использование: /casino bet <сумма>");
            return;
        }
        long amount;
        try {
            amount = Long.parseLong(args[1]);
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + "Введи число.");
            return;
        }
        CasinoSession session = plugin.sessionOf(player.getUniqueId());
        if (session == null) {
            session = new CasinoSession(player, plugin.getCasinoConfig().defaultBet());
            plugin.registerSession(player.getUniqueId(), session);
        }
        session.setBet(amount);
        player.sendMessage(ChatColor.GREEN + "Ставка установлена: " + amount + " монет.");
    }

    private void give(Player player, String[] args) {
        if (!player.hasPermission("luckycasino.admin")) {
            player.sendMessage(ChatColor.RED + "Недостаточно прав.");
            return;
        }
        if (args.length < 3) {
            player.sendMessage(ChatColor.YELLOW + "Использование: /casino give <игрок> <сумма>");
            return;
        }
        Player target = plugin.getServer().getPlayer(args[1]);
        if (target == null) {
            player.sendMessage(ChatColor.RED + "Игрок не найден.");
            return;
        }
        long amount;
        try {
            amount = Long.parseLong(args[2]);
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + "Введи число.");
            return;
        }
        if (amount <= 0) {
            player.sendMessage(ChatColor.RED + "Сумма должна быть положительной.");
            return;
        }
        plugin.getBalanceManager().add(target.getUniqueId(), amount);
        player.sendMessage(ChatColor.GREEN + "Выдано " + amount + " монет игроку " + target.getName() + ".");
    }

    private void take(Player player, String[] args) {
        if (!player.hasPermission("luckycasino.admin")) {
            player.sendMessage(ChatColor.RED + "Недостаточно прав.");
            return;
        }
        if (args.length < 3) {
            player.sendMessage(ChatColor.YELLOW + "Использование: /casino take <игрок> <сумма>");
            return;
        }
        Player target = plugin.getServer().getPlayer(args[1]);
        if (target == null) {
            player.sendMessage(ChatColor.RED + "Игрок не найден.");
            return;
        }
        long amount;
        try {
            amount = Long.parseLong(args[2]);
        } catch (NumberFormatException e) {
            player.sendMessage(ChatColor.RED + "Введи число.");
            return;
        }
        if (amount <= 0) {
            player.sendMessage(ChatColor.RED + "Сумма должна быть положительной.");
            return;
        }
        if (!plugin.getBalanceManager().take(target.getUniqueId(), amount)) {
            player.sendMessage(ChatColor.RED + "У игрока недостаточно монет.");
            return;
        }
        player.sendMessage(ChatColor.GREEN + "Снято " + amount + " монет у игрока " + target.getName() + ".");
    }

    private void reload(Player player) {
        if (!player.hasPermission("luckycasino.admin")) {
            player.sendMessage(ChatColor.RED + "Недостаточно прав.");
            return;
        }
        plugin.getCasinoConfig().reload();
        player.sendMessage(ChatColor.GREEN + "Конфигурация казино перезагружена.");
    }
}
