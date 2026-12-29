package chat.scope;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Локально/глобальный чат — чистый Vanilla.
 *
 * <p>Если сообщение пишет игрок с восклицательным знаком в начале ("!") — оно видно всем
 * онлайн-игрокам (глобальное). Без "!" — только игрокам в радиусе (по умолчанию 30 блоков) в том же
 * измерении (локальное).
 *
 * <p>В начале сообщения — серая заглавная буква: «G» — глобал, «L» — локал. Формат строго ванильный
 * — обычные §-коды и текст, без кастомных глифов.
 */
public final class ScopeChatPlugin extends JavaPlugin implements Listener {

  private int radius = 30;
  private String globalLetter = "G";
  private String localLetter = "L";

  @Override
  public void onEnable() {
    saveDefaultConfig();
    loadSettings();
    Bukkit.getPluginManager().registerEvents(this, this);
    getLogger().info("ScopeChat включён: локал-чат радиусом " + radius + " блоков («!» — глобал)");
  }

  @Override
  public void reloadConfig() {
    super.reloadConfig();
    loadSettings();
  }

  private void loadSettings() {
    getConfig().options().copyDefaults(true);
    radius = getConfig().getInt("radius", 30);
    globalLetter = getConfig().getString("global-letter", "G");
    localLetter = getConfig().getString("local-letter", "L");
  }

  @EventHandler
  public void onChat(AsyncPlayerChatEvent event) {
    event.setCancelled(true); // ваниль отправлять не будем — разошлем сами по нужным

    Player sender = event.getPlayer();
    String raw = event.getMessage();

    boolean global = raw.startsWith("!");
    String text = (global ? raw.substring(1) : raw).trim();

    if (text.isEmpty()) {
      sender.sendMessage("§7Пустое сообщение — не отправлено");
      return;
    }

    String letter = global ? globalLetter : localLetter;

    // классический ванильный формат: серая буква + имя + текст
    String line = "§7" + letter + " §f<" + sender.getName() + ">§7: §f" + text;

    // локацию игрока читать в главном потоке — безопасно
    Bukkit.getScheduler()
        .runTask(
            this,
            () -> {
              if (!sender.isOnline()) return;
              String world = sender.getWorld().getName();

              for (Player player : Bukkit.getOnlinePlayers()) {
                boolean inRange =
                    player.getWorld().getName().equals(world)
                        && sender.getLocation().distance(player.getLocation()) <= radius;

                if (global || inRange) {
                  player.sendMessage(line);
                }
              }
            });
  }
}
