package ru.prefixstudio;

import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Locale;

public enum PrefixColor {
  BLACK("Чёрный", NamedTextColor.BLACK, 0x000000),
  DARK_BLUE("Тёмно-синий", NamedTextColor.DARK_BLUE, 0x0000AA),
  DARK_GREEN("Тёмно-зелёный", NamedTextColor.DARK_GREEN, 0x00AA00),
  DARK_AQUA("Тёмно-бирюзовый", NamedTextColor.DARK_AQUA, 0x00AAAA),
  DARK_RED("Тёмно-красный", NamedTextColor.DARK_RED, 0xAA0000),
  DARK_PURPLE("Тёмно-фиолетовый", NamedTextColor.DARK_PURPLE, 0xAA00AA),
  GOLD("Золотой", NamedTextColor.GOLD, 0xFFAA00),
  GRAY("Серый", NamedTextColor.GRAY, 0xAAAAAA),
  DARK_GRAY("Тёмно-серый", NamedTextColor.DARK_GRAY, 0x555555),
  BLUE("Синий", NamedTextColor.BLUE, 0x5555FF),
  GREEN("Зелёный", NamedTextColor.GREEN, 0x55FF55),
  AQUA("Бирюзовый", NamedTextColor.AQUA, 0x55FFFF),
  RED("Красный", NamedTextColor.RED, 0xFF5555),
  LIGHT_PURPLE("Розовый", NamedTextColor.LIGHT_PURPLE, 0xFF55FF),
  YELLOW("Жёлтый", NamedTextColor.YELLOW, 0xFFFF55),
  WHITE("Белый", NamedTextColor.WHITE, 0xFFFFFF);

  private final String displayName;
  private final NamedTextColor namedColor;
  private final int rgb;

  PrefixColor(String displayName, NamedTextColor namedColor, int rgb) {
    this.displayName = displayName;
    this.namedColor = namedColor;
    this.rgb = rgb;
  }

  public String getDisplayName() {
    return displayName;
  }

  public NamedTextColor getNamedColor() {
    return namedColor;
  }

  public int getRgb() {
    return rgb;
  }

  public String getHex() {
    return String.format("#%06X", rgb);
  }

  public String mmTag() {
    return name().toLowerCase(Locale.ROOT);
  }

  public static PrefixColor fromString(String raw, PrefixColor fallback) {
    if (raw == null) {
      return fallback;
    }
    try {
      return valueOf(raw.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
      return fallback;
    }
  }
}
