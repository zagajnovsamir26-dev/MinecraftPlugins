package ru.greenshield.tab;

import java.util.Locale;

/** Хелперы для цветных строк в формате § (включая hex §x§r§r§g§g§b§b). */
final class Text {

  private Text() {}

  /** Превращает "#7bd348" (или "7bd348") в §x§7§b§d§3§4§8. */
  static String hex(String hex) {
    String h = hex.startsWith("#") ? hex.substring(1) : hex;
    StringBuilder sb = new StringBuilder("§x");
    for (int i = 0; i < 6 && i < h.length(); i++) {
      sb.append('§').append(Character.toLowerCase(h.charAt(i)));
    }
    return sb.toString();
  }

  private static int[] rgb(String hex) {
    String h = hex.startsWith("#") ? hex.substring(1) : hex;
    return new int[] {
      Integer.parseInt(h.substring(0, 2), 16),
      Integer.parseInt(h.substring(2, 4), 16),
      Integer.parseInt(h.substring(4, 6), 16)
    };
  }

  static String gradient(String text, String... stops) {
    return gradientInternal(text, false, stops);
  }

  static String gradientBold(String text, String... stops) {
    return gradientInternal(text, true, stops);
  }

  private static String gradientInternal(String text, boolean bold, String... stops) {
    int[][] cols = new int[stops.length][];
    for (int i = 0; i < stops.length; i++) cols[i] = rgb(stops[i]);
    int segments = cols.length - 1;
    int n = text.length();
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < n; i++) {
      double t = n <= 1 ? 0.0 : (double) i / (n - 1);
      double scaled = t * segments;
      int seg = Math.min(segments - 1, (int) Math.floor(scaled));
      double local = scaled - seg;
      int r = (int) Math.round(cols[seg][0] + (cols[seg + 1][0] - cols[seg][0]) * local);
      int g = (int) Math.round(cols[seg][1] + (cols[seg + 1][1] - cols[seg][1]) * local);
      int b = (int) Math.round(cols[seg][2] + (cols[seg + 1][2] - cols[seg][2]) * local);
      sb.append(hex(String.format(Locale.ROOT, "%02x%02x%02x", r, g, b)));
      if (bold && text.charAt(i) != ' ') sb.append("§l");
      sb.append(text.charAt(i));
    }
    return sb.toString();
  }

  /** "GREEN SHIELD" -> "G R E E N S H I E L D" */
  static String spaced(String text) {
    String[] words = text.trim().split("\\s+");
    StringBuilder sb = new StringBuilder();
    for (int w = 0; w < words.length; w++) {
      if (w > 0) sb.append("   ");
      String word = words[w];
      for (int i = 0; i < word.length(); i++) {
        if (i > 0) sb.append(' ');
        sb.append(word.charAt(i));
      }
    }
    return sb.toString();
  }

  static String strip(String s) {
    return s.replaceAll("§.", "");
  }
}
