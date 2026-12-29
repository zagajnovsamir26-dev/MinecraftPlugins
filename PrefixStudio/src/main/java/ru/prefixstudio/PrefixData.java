package ru.prefixstudio;

public final class PrefixData {

  private String text = "";
  private PrefixColor color = PrefixColor.WHITE;
  private PrefixGradient gradient = PrefixGradient.NONE;
  private PrefixFont font = PrefixFont.NORMAL;
  private boolean bold;
  private boolean italic;
  private boolean underlined;
  private boolean strikethrough;
  private boolean obfuscated;
  private boolean enabled = true;

  public String getText() {
    return text == null ? "" : text;
  }

  public void setText(String text) {
    this.text = text == null ? "" : text;
  }

  public PrefixColor getColor() {
    return color == null ? PrefixColor.WHITE : color;
  }

  public void setColor(PrefixColor color) {
    this.color = color == null ? PrefixColor.WHITE : color;
  }

  public PrefixGradient getGradient() {
    return gradient == null ? PrefixGradient.NONE : gradient;
  }

  public void setGradient(PrefixGradient gradient) {
    this.gradient = gradient == null ? PrefixGradient.NONE : gradient;
  }

  public PrefixFont getFont() {
    return font == null ? PrefixFont.NORMAL : font;
  }

  public void setFont(PrefixFont font) {
    this.font = font == null ? PrefixFont.NORMAL : font;
  }

  public boolean isBold() {
    return bold;
  }

  public void setBold(boolean bold) {
    this.bold = bold;
  }

  public boolean isItalic() {
    return italic;
  }

  public void setItalic(boolean italic) {
    this.italic = italic;
  }

  public boolean isUnderlined() {
    return underlined;
  }

  public void setUnderlined(boolean underlined) {
    this.underlined = underlined;
  }

  public boolean isStrikethrough() {
    return strikethrough;
  }

  public void setStrikethrough(boolean strikethrough) {
    this.strikethrough = strikethrough;
  }

  public boolean isObfuscated() {
    return obfuscated;
  }

  public void setObfuscated(boolean obfuscated) {
    this.obfuscated = obfuscated;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public boolean hasText() {
    return !getText().isBlank();
  }

  public boolean hasVisiblePrefix() {
    return enabled && hasText();
  }

  public boolean hasActiveFormatting() {
    return bold || italic || underlined || strikethrough || obfuscated;
  }

  public PrefixData copy() {
    PrefixData copy = new PrefixData();
    copy.text = getText();
    copy.color = getColor();
    copy.gradient = getGradient();
    copy.font = getFont();
    copy.bold = bold;
    copy.italic = italic;
    copy.underlined = underlined;
    copy.strikethrough = strikethrough;
    copy.obfuscated = obfuscated;
    copy.enabled = enabled;
    return copy;
  }
}
