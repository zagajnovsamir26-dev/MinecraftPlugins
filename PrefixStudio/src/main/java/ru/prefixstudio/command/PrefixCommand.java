package ru.prefixstudio.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.prefixstudio.PrefixStudioPlugin;

import java.util.List;
import java.util.Locale;

public final class PrefixCommand implements CommandExecutor, TabCompleter {

  private final PrefixStudioPlugin plugin;

  public PrefixCommand(PrefixStudioPlugin plugin) {
    this.plugin = plugin;
  }

  @Override
  public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
    if (args.length > 0) {
      if (args[0].equalsIgnoreCase("reload")) {
        if (!sender.hasPermission("prefixstudio.admin")) {
          plugin.getMessages().send(sender, "no-permission");
          return true;
        }
        plugin.reloadAll();
        plugin.getMessages().send(sender, "reloaded");
        return true;
      }
      plugin.getMessages().send(sender, "usage");
      return true;
    }
    if (!(sender instanceof Player player)) {
      plugin.getMessages().send(sender, "only-player");
      return true;
    }
    if (!player.hasPermission("prefixstudio.use")) {
      plugin.getMessages().send(player, "no-permission");
      return true;
    }
    plugin.getInputManager().cancel(player.getUniqueId());
    plugin.getMenuManager().openMain(player);
    return true;
  }

  @Override
  public List<String> onTabComplete(
      CommandSender sender, Command command, String alias, String[] args) {
    if (args.length == 1
        && sender.hasPermission("prefixstudio.admin")
        && "reload".startsWith(args[0].toLowerCase(Locale.ROOT))) {
      return List.of("reload");
    }
    return List.of();
  }
}
