package com.blackshield.tab;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Locale;

/**
 * Black Shield TAB — тёмная серо-чёрная шапка и подвал списка игроков: название сервера сверху,
 * пинг, TPS, онлайн и аптайм снизу.
 */
public final class BlackShieldTab extends JavaPlugin implements Listener {

  private static final String DEFAULT_NAME = "BLACK SHIELD";
  private static final String DEFAULT_SUBTITLE = "RUST · PVP · 24/7";

  private final MiniMessage mm = MiniMessage.miniMessage();
  private BukkitTask task;
  private long startTime;

  // Настройки из config.yml
  private String serverName;
  private String subtitle;
  private int intervalTicks = 40;
  private boolean secondFooterLine = true;

  // Палитра
  private String barOuter;
  private String barInner;
  private String titleEdge;
  private String titleBright;
  private String accent;
  private String accentLight;
  private String label;
  private String value;
  private String valueDim;
  private String separator;

  @Override
  public void onEnable() {
    saveDefaultConfig();
    loadSettings();
    startTime = System.currentTimeMillis();
    Bukkit.getPluginManager().registerEvents(this, this);

    refreshAll();
    task = Bukkit.getScheduler().runTaskTimer(this, this::refreshAll, 20L, intervalTicks);

    getLogger().info("Black Shield TAB запущен. Название: " + serverName);
  }

  @Override
  public void onDisable() {
    if (task != null) {
      task.cancel();
      task = null;
    }
    // Чистим таб, чтобы после выключения плагина не висели старые строки
    for (Player p : Bukkit.getOnlinePlayers()) {
      p.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
    }
  }

  private void loadSettings() {
    serverName = getConfig().getString("server-name", DEFAULT_NAME);
    subtitle = getConfig().getString("subtitle", DEFAULT_SUBTITLE);
    intervalTicks = Math.max(20, getConfig().getInt("update-interval-ticks", 40));
    secondFooterLine = getConfig().getBoolean("show-second-footer-line", true);

    barOuter = color("bar-outer", "#45454e");
    barInner = color("bar-inner", "#9a9aa4");
    titleEdge = color("title-edge", "#cfcfd8");
    titleBright = color("title-bright", "#ffffff");
    accent = color("accent", "#5c5c66");
    accentLight = color("accent-light", "#a3a3ad");
    label = color("label", "#82828c");
    value = color("value", "#f2f2f6");
    valueDim = color("value-dim", "#b4b4be");
    separator = color("separator", "#34343b");
  }

  /** Берём цвет из конфига только если это корректный HEX, иначе дефолт. */
  private String color(String key, String fallback) {
    String raw = getConfig().getString("colors." + key, fallback);
    if (raw != null && raw.matches("#[0-9a-fA-F]{6}")) {
      return raw.toLowerCase(Locale.ROOT);
    }
    return fallback;
  }

  @EventHandler
  public void onJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    // Через 1 тик — чтобы пинг уже был известен
    Bukkit.getScheduler().runTaskLater(this, () -> sendTo(player), 1L);
  }

  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    // Онлайн изменился — обновляем подвал у всех сразу
    refreshAll();
  }

  private void refreshAll() {
    for (Player player : Bukkit.getOnlinePlayers()) {
      sendTo(player);
    }
  }

  private void sendTo(Player player) {
    if (!player.isOnline()) {
      return;
    }
    player.sendPlayerListHeaderAndFooter(buildHeader(), buildFooter(player));
  }

  private Component buildHeader() {
    String name = mm.escapeTags(serverName);
    Component line1 =
        mm.deserialize(
            "<gradient:"
                + barOuter
                + ":"
                + barInner
                + ">▬▬▬▬▬▬▬▬</gradient> "
                + "<gradient:"
                + titleEdge
                + ":"
                + titleBright
                + ":"
                + titleEdge
                + "><bold>"
                + name
                + "</bold></gradient> "
                + "<gradient:"
                + barInner
                + ":"
                + barOuter
                + ">▬▬▬▬▬▬▬▬</gradient>");
    if (subtitle == null || subtitle.trim().isEmpty()) {
      return line1;
    }
    Component line2 =
        mm.deserialize(
            "<gradient:"
                + accent
                + ":"
                + accentLight
                + ":"
                + accent
                + ">✦ "
                + mm.escapeTags(subtitle)
                + " ✦</gradient>");
    return line1.append(Component.newline()).append(line2);
  }

  private Component buildFooter(Player player) {
    int ping = Math.max(0, player.getPing());
    double[] tps = Bukkit.getTPS();
    double tps1 = (tps != null && tps.length > 0) ? Math.min(20.0, tps[0]) : 20.0;

    String pingColor = ping <= 80 ? value : (ping <= 150 ? valueDim : accent);
    String tpsColor = tps1 >= 19.0 ? value : (tps1 >= 17.0 ? valueDim : accent);

    String tpsText = String.format(Locale.ROOT, "%.1f", tps1);

    String line1 =
        "<color:"
            + accent
            + ">◆</color> <color:"
            + label
            + ">PING</color> "
            + "<color:"
            + pingColor
            + ">"
            + ping
            + " ms</color>"
            + "<color:"
            + separator
            + ">  │  </color>"
            + "<color:"
            + accent
            + ">◆</color> <color:"
            + label
            + ">TPS</color> "
            + "<color:"
            + tpsColor
            + ">"
            + tpsText
            + "</color>";

    Component footer = mm.deserialize(line1);

    if (secondFooterLine) {
      int online = Bukkit.getOnlinePlayers().size();
      int max = Bukkit.getMaxPlayers();
      String line2 =
          "<color:"
              + accent
              + ">◆</color> <color:"
              + label
              + ">ONLINE</color> "
              + "<color:"
              + value
              + ">"
              + online
              + " / "
              + max
              + "</color>"
              + "<color:"
              + separator
              + ">  │  </color>"
              + "<color:"
              + accent
              + ">◆</color> <color:"
              + label
              + ">UPTIME</color> "
              + "<color:"
              + value
              + ">"
              + formatUptime()
              + "</color>";
      footer = footer.append(Component.newline()).append(mm.deserialize(line2));
    }
    return footer;
  }

  private String formatUptime() {
    long totalSeconds = (System.currentTimeMillis() - startTime) / 1000L;
    long days = totalSeconds / 86400L;
    long hours = (totalSeconds % 86400L) / 3600L;
    long minutes = (totalSeconds % 3600L) / 60L;
    long seconds = totalSeconds % 60L;

    if (days > 0) {
      return days + "d " + hours + "h";
    }
    if (hours > 0) {
      return hours + "h " + minutes + "m";
    }
    if (minutes > 0) {
      return minutes + "m " + seconds + "s";
    }
    return seconds + "s";
  }
}
