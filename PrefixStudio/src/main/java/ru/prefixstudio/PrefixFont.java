package ru.prefixstudio;

import org.bukkit.Material;

import java.util.Locale;

public enum PrefixFont {
  NORMAL("Обычный", Material.NAME_TAG),
  SMALL_CAPS("Small Caps", Material.PAPER),
  SCRIPT("Рукописный", Material.FEATHER),
  BOLD_SCRIPT("Жирный рукописный", Material.WRITABLE_BOOK),
  FRAKTUR("Готика", Material.WITHER_SKELETON_SKULL),
  BOLD_FRAKTUR("Жирная готика", Material.SKELETON_SKULL),
  DOUBLE_STRUCK("Контурный", Material.GLASS),
  MONOSPACE("Моноширинный", Material.BOOK),
  CIRCLED("Кружочки", Material.SLIME_BALL),
  SQUARED("Квадратики", Material.ITEM_FRAME),
  FULLWIDTH("Широкий", Material.SPYGLASS),
  UPSIDE_DOWN("Перевёрнутый", Material.COMPASS);

  private static final int[] SMALL =
      cps(
          0x1D00, 0x0299, 0x1D04, 0x1D05, 0x1D07, 0xA730, 0x0262, 0x029C, 0x026A, 0x1D0A, 0x1D0B,
          0x029F, 0x1D0D, 0x0274, 0x1D0F, 0x1D18, 0x01EB, 0x0280, 0x0073, 0x1D1B, 0x1D1C, 0x1D20,
          0x1D21, 0x0078, 0x028F, 0x1D22);

  private static final int[] SCRIPT_UP =
      withHoles(
          0x1D49C, 26, 1, 0x212C, 4, 0x2130, 5, 0x2131, 7, 0x210B, 8, 0x2110, 11, 0x2112, 12,
          0x2133, 17, 0x211B);
  private static final int[] SCRIPT_LOW = withHoles(0x1D4B6, 26, 4, 0x212F, 6, 0x210A, 14, 0x2134);
  private static final int[] BOLD_SCRIPT_UP = range(0x1D4D0, 26);
  private static final int[] BOLD_SCRIPT_LOW = range(0x1D4EA, 26);

  private static final int[] FRAKTUR_UP =
      withHoles(0x1D504, 26, 2, 0x212D, 7, 0x210C, 8, 0x2111, 17, 0x211C, 25, 0x2128);
  private static final int[] FRAKTUR_LOW = range(0x1D51E, 26);
  private static final int[] BOLD_FRAKTUR_UP = range(0x1D56C, 26);
  private static final int[] BOLD_FRAKTUR_LOW = range(0x1D586, 26);

  private static final int[] DOUBLE_STRUCK_UP =
      withHoles(
          0x1D538, 26, 2, 0x2102, 7, 0x210D, 13, 0x2115, 15, 0x2119, 16, 0x211A, 17, 0x211D, 25,
          0x2124);
  private static final int[] DOUBLE_STRUCK_LOW = range(0x1D552, 26);
  private static final int[] DOUBLE_STRUCK_DIG = range(0x1D7D8, 10);

  private static final int[] MONOSPACE_UP = range(0x1D670, 26);
  private static final int[] MONOSPACE_LOW = range(0x1D68A, 26);
  private static final int[] MONOSPACE_DIG = range(0x1D7F6, 10);

  private static final int[] CIRCLED_UP = range(0x24B6, 26);
  private static final int[] CIRCLED_LOW = range(0x24D0, 26);
  private static final int[] CIRCLED_DIG =
      cps(0x24EA, 0x2460, 0x2461, 0x2462, 0x2463, 0x2464, 0x2465, 0x2466, 0x2467, 0x2468);

  private static final int[] SQUARED_GLYPHS = range(0x1F130, 26);

  private static final int[] FULLWIDTH_UP = range(0xFF21, 26);
  private static final int[] FULLWIDTH_LOW = range(0xFF41, 26);
  private static final int[] FULLWIDTH_DIG = range(0xFF10, 10);

  private static final int[] FLIP_UP =
      cps(
          0x2200, 0x10412, 0x0186, 0x15E1, 0x018E, 0x2132, 0x2141, 0x0048, 0x0049, 0x017F, 0x029E,
          0x02E5, 0x0057, 0x1D0E, 0x004F, 0x0500, 0x038C, 0x1D1A, 0x0053, 0x22A5, 0x2229, 0x039B,
          0x004D, 0x0058, 0x2144, 0x005A);
  private static final int[] FLIP_LOW =
      cps(
          0x0250, 0x0071, 0x0254, 0x0070, 0x01DD, 0x025F, 0x0183, 0x0265, 0x1D09, 0x027E, 0x029E,
          0x006C, 0x026F, 0x0075, 0x006F, 0x0064, 0x0062, 0x0279, 0x0073, 0x0287, 0x006E, 0x028C,
          0x028D, 0x0078, 0x028E, 0x007A);
  private static final int[] FLIP_DIG =
      cps(0x0030, 0x0196, 0x1105, 0x0190, 0x3123, 0x03DB, 0x0039, 0x3125, 0x0038, 0x0036);

  private final String displayName;
  private final Material icon;

  PrefixFont(String displayName, Material icon) {
    this.displayName = displayName;
    this.icon = icon;
  }

  public String getDisplayName() {
    return displayName;
  }

  public Material getIcon() {
    return icon;
  }

  public String sample() {
    return apply("Prefix");
  }

  public String apply(String text) {
    if (text == null || text.isEmpty()) {
      return "";
    }
    return switch (this) {
      case NORMAL -> text;
      case SMALL_CAPS -> map(text, SMALL, SMALL, null);
      case SCRIPT -> map(text, SCRIPT_UP, SCRIPT_LOW, null);
      case BOLD_SCRIPT -> map(text, BOLD_SCRIPT_UP, BOLD_SCRIPT_LOW, null);
      case FRAKTUR -> map(text, FRAKTUR_UP, FRAKTUR_LOW, null);
      case BOLD_FRAKTUR -> map(text, BOLD_FRAKTUR_UP, BOLD_FRAKTUR_LOW, null);
      case DOUBLE_STRUCK -> map(text, DOUBLE_STRUCK_UP, DOUBLE_STRUCK_LOW, DOUBLE_STRUCK_DIG);
      case MONOSPACE -> map(text, MONOSPACE_UP, MONOSPACE_LOW, MONOSPACE_DIG);
      case CIRCLED -> map(text, CIRCLED_UP, CIRCLED_LOW, CIRCLED_DIG);
      case SQUARED -> map(text, SQUARED_GLYPHS, SQUARED_GLYPHS, null);
      case FULLWIDTH -> map(text, FULLWIDTH_UP, FULLWIDTH_LOW, FULLWIDTH_DIG);
      case UPSIDE_DOWN ->
          new StringBuilder(map(text, FLIP_UP, FLIP_LOW, FLIP_DIG)).reverse().toString();
    };
  }

  private static String map(String text, int[] upper, int[] lower, int[] digits) {
    StringBuilder out = new StringBuilder(text.length());
    int i = 0;
    while (i < text.length()) {
      int cp = text.codePointAt(i);
      i += Character.charCount(cp);
      if (cp >= 'A' && cp <= 'Z') {
        out.appendCodePoint(upper[cp - 'A']);
      } else if (cp >= 'a' && cp <= 'z') {
        out.appendCodePoint(lower[cp - 'a']);
      } else if (digits != null && cp >= '0' && cp <= '9') {
        out.appendCodePoint(digits[cp - '0']);
      } else {
        out.appendCodePoint(cp);
      }
    }
    return out.toString();
  }

  private static int[] range(int start, int count) {
    int[] out = new int[count];
    for (int i = 0; i < count; i++) {
      out[i] = start + i;
    }
    return out;
  }

  private static int[] withHoles(int start, int count, int... indexAndCodePoint) {
    int[] out = range(start, count);
    for (int i = 0; i + 1 < indexAndCodePoint.length; i += 2) {
      out[indexAndCodePoint[i]] = indexAndCodePoint[i + 1];
    }
    return out;
  }

  private static int[] cps(int... values) {
    return values;
  }

  public static PrefixFont fromString(String raw, PrefixFont fallback) {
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
