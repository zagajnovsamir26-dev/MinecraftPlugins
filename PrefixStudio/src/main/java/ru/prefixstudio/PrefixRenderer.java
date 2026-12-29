package ru.prefixstudio;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;

import java.util.ArrayList;
import java.util.List;

public final class PrefixRenderer {

  private static final MiniMessage MM = MiniMessage.miniMessage();

  private final Settings settings;

  public PrefixRenderer(Settings settings) {
    this.settings = settings;
  }

  public Component render(PrefixData data) {
    if (data == null || !data.hasVisiblePrefix()) {
      return Component.empty();
    }
    return renderStyled(data);
  }

  public Component renderIgnoringEnabled(PrefixData data) {
    if (data == null || !data.hasText()) {
      return Component.empty();
    }
    return renderStyled(data);
  }

  private Component renderStyled(PrefixData data) {
    String raw = settings.isBrackets() ? "[" + data.getText() + "]" : data.getText();
    String styled = data.getFont().apply(raw);
    String safe = MM.escapeTags(styled);

    PrefixGradient gradient = data.getGradient();
    Component base;
    if (gradient.isEnabled()) {
      base = MM.deserialize(gradient.mmOpen() + safe + gradient.mmClose());
    } else {
      PrefixColor color = data.getColor();
      base = MM.deserialize("<" + color.mmTag() + ">" + safe + "</" + color.mmTag() + ">");
    }

    List<TextDecoration> decorations = new ArrayList<>();
    if (data.isBold()) {
      decorations.add(TextDecoration.BOLD);
    }
    if (data.isItalic()) {
      decorations.add(TextDecoration.ITALIC);
    }
    if (data.isUnderlined()) {
      decorations.add(TextDecoration.UNDERLINED);
    }
    if (data.isStrikethrough()) {
      decorations.add(TextDecoration.STRIKETHROUGH);
    }
    if (data.isObfuscated()) {
      decorations.add(TextDecoration.OBFUSCATED);
    }
    if (!decorations.isEmpty()) {
      base = base.decorate(decorations.toArray(TextDecoration[]::new));
    }
    return base;
  }
}
