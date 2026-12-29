package ru.prefixstudio;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;
import java.util.Locale;

public final class Settings {

  public static final String DEFAULT_CHAT_FORMAT =
      "<prefix><white><player> <dark_gray>»</dark_gray> <white><message>";
  public static final String DEFAULT_TAB_ENTRY =
      "<prefix><separator><gradient:#FFFFFF:#BFD7FF><player></gradient>";
  public static final String DEFAULT_TAB_SEPARATOR = "<dark_gray> │ </dark_gray>";
  public static final String DEFAULT_TAB_HEADER =
      "<gradient:#C084FC:#60A5FA><bold>✦ PrefixStudio ✦</bold></gradient>";
  public static final String DEFAULT_TAB_FOOTER =
      "<gray>Онлайн: <white><online></white><dark_gray>/</dark_gray><white><max></white></gray>";

  private final PrefixStudioPlugin plugin;

  private int maxLength = 16;
  private int minLength = 1;
  private int inputTimeoutSeconds = 60;
  private boolean brackets = true;
  private boolean joinHintEnabled = true;
  private List<String> blacklist = List.of();
  private String chatFormat = DEFAULT_CHAT_FORMAT;

  private boolean tablistEnabled = true;
  private String tabEntry = DEFAULT_TAB_ENTRY;
  private String tabSeparator = DEFAULT_TAB_SEPARATOR;
  private boolean tabHeaderFooterEnabled = true;
  private String tabHeader = DEFAULT_TAB_HEADER;
  private String tabFooter = DEFAULT_TAB_FOOTER;

  private String defaultText = "";
  private PrefixColor defaultColor = PrefixColor.WHITE;
  private PrefixGradient defaultGradient = PrefixGradient.NONE;
  private PrefixFont defaultFont = PrefixFont.NORMAL;

  public Settings(PrefixStudioPlugin plugin) {
    this.plugin = plugin;
  }

  public void load() {
    FileConfiguration cfg = plugin.getConfig();
    maxLength = clamp(cfg.getInt("settings.max-length", 16), 1, 64);
    minLength = clamp(cfg.getInt("settings.min-length", 1), 1, maxLength);
    inputTimeoutSeconds = Math.max(5, cfg.getInt("settings.input-timeout-seconds", 60));
    brackets = cfg.getBoolean("settings.brackets", true);
    joinHintEnabled = cfg.getBoolean("settings.join-hint", true);
    blacklist =
        cfg.getStringList("settings.blacklist").stream()
            .filter(word -> word != null && !word.isBlank())
            .map(word -> word.trim().toLowerCase(Locale.ROOT))
            .toList();
    chatFormat = text(cfg, "chat.format", DEFAULT_CHAT_FORMAT);

    tablistEnabled = cfg.getBoolean("tablist.enabled", cfg.getBoolean("settings.tablist", true));
    tabEntry = text(cfg, "tablist.entry", DEFAULT_TAB_ENTRY);
    tabSeparator = text(cfg, "tablist.separator", DEFAULT_TAB_SEPARATOR);
    tabHeaderFooterEnabled = cfg.getBoolean("tablist.header-footer.enabled", true);
    tabHeader = cfg.getString("tablist.header-footer.header", DEFAULT_TAB_HEADER);
    if (tabHeader == null) {
      tabHeader = "";
    }
    tabFooter = cfg.getString("tablist.header-footer.footer", DEFAULT_TAB_FOOTER);
    if (tabFooter == null) {
      tabFooter = "";
    }

    defaultText = cfg.getString("defaults.text", "");
    if (defaultText == null) {
      defaultText = "";
    }
    defaultColor = PrefixColor.fromString(cfg.getString("defaults.color"), PrefixColor.WHITE);
    defaultGradient =
        PrefixGradient.fromString(cfg.getString("defaults.gradient"), PrefixGradient.NONE);
    defaultFont = PrefixFont.fromString(cfg.getString("defaults.font"), PrefixFont.NORMAL);
  }

  private static String text(FileConfiguration cfg, String path, String fallback) {
    String value = cfg.getString(path, fallback);
    return (value == null || value.isBlank()) ? fallback : value;
  }

  private static int clamp(int value, int min, int max) {
    return Math.max(min, Math.min(max, value));
  }

  public int getMaxLength() {
    return maxLength;
  }

  public int getMinLength() {
    return minLength;
  }

  public int getInputTimeoutSeconds() {
    return inputTimeoutSeconds;
  }

  public boolean isBrackets() {
    return brackets;
  }

  public boolean isJoinHintEnabled() {
    return joinHintEnabled;
  }

  public List<String> getBlacklist() {
    return blacklist;
  }

  public String getChatFormat() {
    return chatFormat;
  }

  public boolean isTablistEnabled() {
    return tablistEnabled;
  }

  public String getTabEntry() {
    return tabEntry;
  }

  public String getTabSeparator() {
    return tabSeparator;
  }

  public boolean isTabHeaderFooterEnabled() {
    return tabHeaderFooterEnabled;
  }

  public String getTabHeader() {
    return tabHeader;
  }

  public String getTabFooter() {
    return tabFooter;
  }

  public String getDefaultText() {
    return defaultText;
  }

  public PrefixColor getDefaultColor() {
    return defaultColor;
  }

  public PrefixGradient getDefaultGradient() {
    return defaultGradient;
  }

  public PrefixFont getDefaultFont() {
    return defaultFont;
  }
}
