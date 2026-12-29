package ru.prefixstudio;

import java.util.Locale;

public enum PrefixGradient {
  NONE("Без градиента", "Однотонный цвет из палитры", false, -1, -1),
  FIRE("Огонь", "От красно-оранжевого к золотому", false, 0xFF3D00, 0xFFD200),
  OCEAN("Океан", "Морская волна с глубоким синим", false, 0x00C6FF, 0x0072FF),
  SUNSET("Закат", "Тёплый закат: алый и розовый", false, 0xFF512F, 0xDD2476),
  RAINBOW("Радуга", "Плавный перелив всех цветов", true, -1, -1),
  GOLD("Золото", "Сияющий золотой отлив", false, 0xF7971E, 0xFFD200),
  NEON("Неон", "Яркий мятно-голубой неон", false, 0x00F5A0, 0x00D9F5),
  MATRIX("Матрица", "Цифровой зелёный градиент", false, 0x00FF41, 0x008F11),
  SPACE("Космос", "Фиолетово-пурпурная туманность", false, 0x7F00FF, 0xE100FF);

  private final String displayName;
  private final String description;
  private final boolean rainbow;
  private final int startRgb;
  private final int endRgb;

  PrefixGradient(
      String displayName, String description, boolean rainbow, int startRgb, int endRgb) {
    this.displayName = displayName;
    this.description = description;
    this.rainbow = rainbow;
    this.startRgb = startRgb;
    this.endRgb = endRgb;
  }

  public String getDisplayName() {
    return displayName;
  }

  public String getDescription() {
    return description;
  }

  public boolean isRainbow() {
    return rainbow;
  }

  public boolean isEnabled() {
    return this != NONE;
  }

  public int getStartRgb() {
    return startRgb;
  }

  public int getEndRgb() {
    return endRgb;
  }

  public String getStartHex() {
    return String.format("#%06X", startRgb);
  }

  public String getEndHex() {
    return String.format("#%06X", endRgb);
  }

  public String mmOpen() {
    if (this == NONE) {
      return "";
    }
    if (rainbow) {
      return "<rainbow>";
    }
    return "<gradient:" + getStartHex() + ":" + getEndHex() + ">";
  }

  public String mmClose() {
    if (this == NONE) {
      return "";
    }
    return rainbow ? "</rainbow>" : "</gradient>";
  }

  public int[] previewColors() {
    if (this == NONE) {
      return new int[] {0x9CA3AF};
    }
    if (rainbow) {
      return new int[] {0xFF0000, 0xFF7F00, 0xFFFF00, 0x00FF00, 0x00FFFF, 0x0000FF, 0x8B00FF};
    }
    return new int[] {startRgb, endRgb};
  }

  public static PrefixGradient fromString(String raw, PrefixGradient fallback) {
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
