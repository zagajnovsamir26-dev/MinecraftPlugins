package ru.greenshield.tab;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Green Shield TAB — аккуратная шапка и подвал списка игроков (TAB) в мшисто-зелёной гамме.
 * Название сервера рисуется пиксельным шрифтом minecraft:gs_logo, русский текст — мягким пиксельным
 * шрифтом minecraft:gs_text (Pixelify Sans, строчные + кириллица), иконки — глифы U+E000..U+E005.
 * Все три живут в ресурспаке green-shield-tab-pack.zip; без пака включается фолбэк на ванильный
 * шрифт и юникод-символы.
 */
public final class GreenShieldTab extends JavaPlugin implements Listener {

  private static final DateTimeFormatter TIME_FMT =
      DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);
  private static final DateTimeFormatter DATE_FMT =
      DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT);

  private static final LegacyComponentSerializer LEGACY =
      LegacyComponentSerializer.builder()
          .character('§')
          .hexColors()
          .useUnusualXRepeatedCharacterHexFormat()
          .build();

  private static final String FONT_LOGO = "minecraft:gs_logo";
  private static final String FONT_TEXT = "minecraft:gs_text";

  // Глифы из ресурспака (bitmap font): heart, star, bolt, leaf, user, shield
  private static final String G_HEART = "\uE000";
  private static final String G_STAR = "\uE001";
  private static final String G_BOLT = "\uE002";
  private static final String G_LEAF = "\uE003";
  private static final String G_USER = "\uE004";
  private static final String G_SHIELD = "\uE005";

  // Юникод-фолбэк, если ресурспак не подключён
  private static final String U_HEART = "❤";
  private static final String U_STAR = "★";
  private static final String U_BOLT = "⚡";
  private static final String U_LEAF = "❀";
  private static final String U_USER = "☻";
  private static final String U_SHIELD = "✦";

  // Мягкая обводка/тень для акцентного текста в пиксельном шрифте
  private static final String SHADOW_OPEN = "<shadow:#1B3A1F>";
  private static final String SHADOW_CLOSE = "</shadow>";

  private BukkitTask updateTask;
  private String name;
  private String serverType;
  private ZoneId zone;
  private boolean showOnline;
  private boolean useGlyphPack;
  private boolean formatPlayerList;
  private String playerPrefix;
  private long intervalTicks;

  @Override
  public void onEnable() {
    saveDefaultConfig();
    loadSettings();
    getServer().getPluginManager().registerEvents(this, this);
    startTask();
    getLogger().info("GreenShieldTab включён: TAB-шапка, TPS, пинг и время.");
  }

  @Override
  public void onDisable() {
    if (updateTask != null) {
      updateTask.cancel();
      updateTask = null;
    }
  }

  private void loadSettings() {
    reloadConfig();
    name = getConfig().getString("name", "GREEN SHIELD");
    serverType = getConfig().getString("server-type", "Ванильное выживание");
    showOnline = getConfig().getBoolean("show-online", true);
    useGlyphPack = getConfig().getBoolean("use-glyph-pack", true);
    formatPlayerList = getConfig().getBoolean("format-player-list", true);
    playerPrefix = getConfig().getString("player-prefix", "✦ ");
    intervalTicks = Math.max(5L, getConfig().getLong("update-interval", 20L));
    ZoneId parsed;
    try {
      parsed = ZoneId.of(getConfig().getString("timezone", "Europe/Moscow"));
    } catch (Exception ex) {
      parsed = ZoneId.of("Europe/Moscow");
    }
    zone = parsed;
  }

  private void startTask() {
    if (updateTask != null) updateTask.cancel();
    updateTask = getServer().getScheduler().runTaskTimer(this, this::updateAll, 10L, intervalTicks);
  }

  private void updateAll() {
    for (Player player : Bukkit.getOnlinePlayers()) {
      updatePlayer(player);
    }
  }

  /** Центрирует первую строку MOTD (название) в списке серверов. */
  @EventHandler(priority = EventPriority.HIGHEST)
  public void onServerListPing(ServerListPingEvent event) {
    String motd = getServer().getMotd();
    if (motd == null || motd.isEmpty()) return;
    int nl = motd.indexOf('\n');
    String first = nl >= 0 ? motd.substring(0, nl) : motd;
    String rest = nl >= 0 ? motd.substring(nl) : "";
    event.setMotd(" ".repeat(25) + first.stripLeading() + rest);
  }

  @EventHandler
  public void onJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    getServer()
        .getScheduler()
        .runTaskLater(
            this,
            () -> {
              if (player.isOnline()) updatePlayer(player);
            },
            2L);
  }

  @Override
  public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
    if (!command.getName().equalsIgnoreCase("gstab")) return false;
    if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
      if (!sender.hasPermission("greenshieldtab.admin")) {
        sender.sendMessage(LEGACY.deserialize(Text.hex("FF6B6B") + "Недостаточно прав."));
        return true;
      }
      loadSettings();
      startTask();
      updateAll();
      sender.sendMessage(
          LEGACY.deserialize(Text.hex("9FE060") + "Green Shield TAB: конфиг перезагружен."));
      return true;
    }
    sender.sendMessage(
        LEGACY.deserialize(
            Text.hex("C9F29B")
                + "/gstab reload "
                + Text.hex("8FAE8C")
                + "— перечитать config.yml"));
    return true;
  }

  private void updatePlayer(Player player) {
    double tps = currentTps();
    int ping = player.getPing();
    int online = Bukkit.getOnlinePlayers().size();
    int hours = playHours(player);
    ZonedDateTime now = ZonedDateTime.now(zone);

    Component header = buildHeaderSafe(now, name, useGlyphPack);
    Component footer =
        buildFooterComponent(tps, ping, online, serverType, hours, showOnline, useGlyphPack);
    player.sendPlayerListHeaderAndFooter(header, footer);

    if (formatPlayerList) {
      player.playerListName(
          LEGACY.deserialize(
              Text.hex("BFE6A6") + playerPrefix + Text.hex("EAF9DE") + player.getName()));
    }
  }

  private double currentTps() {
    double[] tps = getServer().getTPS();
    if (tps == null || tps.length == 0) return 20.0;
    return Math.max(0.0, Math.min(20.0, tps[0]));
  }

  private int playHours(Player player) {
    try {
      int ticks = player.getStatistic(Statistic.PLAY_ONE_MINUTE);
      return ticks / 20 / 3600;
    } catch (Exception ex) {
      return 0;
    }
  }

  // ------------------------------------------------------------ formatting (static, testable)

  static String frameLine() {
    return Text.hex("#A9CFA0") + "『===== 《" + " ".repeat(30) + "》 =====』";
  }

  static String frameMini() {
    return "<#A9CFA0>『===== 《" + " ".repeat(30) + "》 =====』";
  }

  static Component buildHeaderSafe(ZonedDateTime now, String name, boolean glyph) {
    try {
      return buildHeader(now, name, glyph);
    } catch (Exception ex) {
      return buildHeader(now, name, false);
    }
  }

  /**
   * Шапка TAB: название сервера по центру пиксельным шрифтом (мшистый градиент), ниже рамка, время,
   * дата.
   */
  static Component buildHeader(ZonedDateTime now, String name, boolean glyph) {
    MiniMessage mm = MiniMessage.miniMessage();
    String safeName = mm.escapeTags(name);
    if (glyph) {
      String mini =
          "<font:"
              + FONT_LOGO
              + "><gradient:#E6FFC2:#8FE055:#3F8F33>"
              + safeName
              + "</gradient></font>\n"
              + frameMini()
              + "\n"
              + "<font:"
              + FONT_TEXT
              + "><#9DB89A>ВРЕМЯ: <#EAF9DE>"
              + TIME_FMT.format(now)
              + "</font>\n"
              + "<font:"
              + FONT_TEXT
              + "><#9DB89A>ДАТА: <#EAF9DE>"
              + DATE_FMT.format(now)
              + "</font>";
      return mm.deserialize(mini);
    }
    Component title =
        mm.deserialize(
            "<gradient:#F4FFE2:#9BE45C:#4F9A3B><bold>" + safeName + "</bold></gradient>");
    String rest =
        frameLine()
            + "\n"
            + Text.hex("#9DB89A")
            + "ВРЕМЯ: "
            + Text.hex("#EAF9DE")
            + TIME_FMT.format(now)
            + "\n"
            + Text.hex("#9DB89A")
            + "ДАТА: "
            + Text.hex("#EAF9DE")
            + DATE_FMT.format(now);
    return Component.text()
        .append(title)
        .append(Component.newline())
        .append(LEGACY.deserialize(rest))
        .build();
  }

  static Component buildFooterComponent(
      double tps,
      int ping,
      int online,
      String serverType,
      int playHours,
      boolean showOnline,
      boolean glyph) {
    if (glyph) {
      MiniMessage mm = MiniMessage.miniMessage();
      String mini = buildFooterMini(tps, ping, online, serverType, playHours, showOnline);
      try {
        return mm.deserialize(mini);
      } catch (Exception ex) {
        try {
          return mm.deserialize(mini.replace(SHADOW_OPEN, "").replace(SHADOW_CLOSE, ""));
        } catch (Exception ignored) {
          // падаем в легаси-фолбэк ниже
        }
      }
    }
    return LEGACY.deserialize(
        buildFooter(tps, ping, online, serverType, playHours, showOnline, false));
  }

  /**
   * Подвал для режима с ресурспаком: русский текст — строчным пиксельным шрифтом gs_text, значение
   * «Сервер: ...» — с плавным лайм-градиентом и мягкой тенью-обводкой.
   */
  static String buildFooterMini(
      double tps, int ping, int online, String serverType, int playHours, boolean showOnline) {
    final String label = "#9DB89A";
    final String value = "#EAF9DE";
    final String icon = "#BFE6A6";
    final String heartColor = "#FF9DB0";
    final String sep = "#4E7A48";

    String tpsColor = tps >= 18.0 ? value : tps >= 15.0 ? "#FFD15C" : "#FF6B6B";
    String pingColor = ping <= 120 ? value : ping <= 220 ? "#FFD15C" : "#FF6B6B";
    String safeType = MiniMessage.miniMessage().escapeTags(serverType);

    StringBuilder out = new StringBuilder();

    // строка 1: онлайн | тпс
    if (showOnline) {
      out.append('<')
          .append(icon)
          .append('>')
          .append(G_USER)
          .append(' ')
          .append("<font:")
          .append(FONT_TEXT)
          .append('>')
          .append('<')
          .append(label)
          .append(">Онлайн: ")
          .append('<')
          .append(value)
          .append("><bold>")
          .append(formatOnline(online))
          .append("</bold></font> ")
          .append('<')
          .append(sep)
          .append(">| ");
    }
    out.append('<')
        .append(icon)
        .append('>')
        .append(G_STAR)
        .append(' ')
        .append("<font:")
        .append(FONT_TEXT)
        .append('>')
        .append('<')
        .append(label)
        .append(">ТПС: ")
        .append('<')
        .append(tpsColor)
        .append("><bold>*")
        .append(String.format(Locale.US, "%.1f", tps))
        .append("</bold></font>");

    // строка 2: наиграно | пинг
    out.append('\n')
        .append('<')
        .append(heartColor)
        .append('>')
        .append(G_HEART)
        .append(' ')
        .append("<font:")
        .append(FONT_TEXT)
        .append('>')
        .append('<')
        .append(label)
        .append(">Наиграно: ")
        .append('<')
        .append(value)
        .append("><bold>")
        .append(playHours)
        .append("ч</bold></font> ")
        .append('<')
        .append(sep)
        .append(">| ")
        .append('<')
        .append(icon)
        .append('>')
        .append(G_BOLT)
        .append(' ')
        .append("<font:")
        .append(FONT_TEXT)
        .append('>')
        .append('<')
        .append(label)
        .append(">Пинг: ")
        .append('<')
        .append(pingColor)
        .append("><bold>")
        .append(ping)
        .append("ms</bold></font>");

    // строка 3: сервер — акцентная строка с градиентом и обводкой
    out.append('\n')
        .append('<')
        .append(icon)
        .append('>')
        .append(G_LEAF)
        .append(' ')
        .append("<font:")
        .append(FONT_TEXT)
        .append('>')
        .append('<')
        .append(label)
        .append(">Сервер: ")
        .append(SHADOW_OPEN)
        .append("<gradient:#F4FFE2:#9BE45C:#4F9A3B><bold>")
        .append(safeType)
        .append("</bold></gradient>")
        .append(SHADOW_CLOSE)
        .append("</font> ")
        .append('<')
        .append(icon)
        .append('>')
        .append(G_STAR);

    // строка 4: игрок
    out.append('\n')
        .append("<#8FAE8C>")
        .append(G_USER)
        .append(' ')
        .append("<font:")
        .append(FONT_TEXT)
        .append("><#9DB89A>Вы игрок</font>");

    // рамка
    out.append('\n').append(frameMini());

    return out.toString();
  }

  /** Легаси-фолбэк подвала (без ресурспака): ванильный шрифт + юникод-символы. */
  static String buildFooter(
      double tps,
      int ping,
      int online,
      String serverType,
      int playHours,
      boolean showOnline,
      boolean glyph) {
    final String label = "#9DB89A";
    final String value = "#EAF9DE";
    final String icon = "#BFE6A6";
    final String heartColor = "#FF9DB0";
    final String sep = "#4E7A48";

    String iHeart = glyph ? G_HEART : U_HEART;
    String iStar = glyph ? G_STAR : U_STAR;
    String iBolt = glyph ? G_BOLT : U_BOLT;
    String iLeaf = glyph ? G_LEAF : U_LEAF;
    String iUser = glyph ? G_USER : U_USER;
    String iSpark = glyph ? G_STAR : "✨";

    String tpsColor = tps >= 18.0 ? value : tps >= 15.0 ? "#FFD15C" : "#FF6B6B";
    String pingColor = ping <= 120 ? value : ping <= 220 ? "#FFD15C" : "#FF6B6B";

    StringBuilder line1 = new StringBuilder();
    if (showOnline) {
      line1
          .append(Text.hex(icon))
          .append(iUser)
          .append(' ')
          .append(Text.hex(label))
          .append("ОНЛАЙН: ")
          .append(Text.hex(value))
          .append("§l")
          .append(formatOnline(online))
          .append(" §r")
          .append(Text.hex(sep))
          .append("| ");
    }
    line1
        .append(Text.hex(icon))
        .append(iStar)
        .append(' ')
        .append(Text.hex(label))
        .append("ТПС: ")
        .append(Text.hex(tpsColor))
        .append("§l*")
        .append(String.format(Locale.US, "%.1f", tps));

    String line2 =
        Text.hex(heartColor)
            + iHeart
            + " "
            + Text.hex(label)
            + "НАИГРАНО: "
            + Text.hex(value)
            + "§l"
            + playHours
            + "ч"
            + " §r"
            + Text.hex(sep)
            + "| "
            + Text.hex(icon)
            + iBolt
            + " "
            + Text.hex(label)
            + "ПИНГ: "
            + Text.hex(pingColor)
            + "§l"
            + ping
            + "ms"
            + " §r";

    String line3 =
        Text.hex(icon)
            + iLeaf
            + " "
            + Text.hex(label)
            + "СЕРВЕР: "
            + Text.hex(value)
            + "§l"
            + serverType
            + " §r"
            + Text.hex(icon)
            + iSpark;

    String line4 = Text.hex("#8FAE8C") + iUser + " " + Text.hex(label) + "ВЫ ИГРОК";

    return line1 + "\n" + line2 + "\n" + line3 + "\n" + line4 + "\n" + frameLine();
  }

  static String formatOnline(int n) {
    if (n >= 1000) {
      double k = n / 1000.0;
      if (k >= 10 || Math.abs(k - Math.round(k)) < 0.05) {
        return Math.round(k) + "k";
      }
      return String.format(Locale.US, "%.1fk", k).replace(".0k", "k");
    }
    return String.valueOf(n);
  }
}
