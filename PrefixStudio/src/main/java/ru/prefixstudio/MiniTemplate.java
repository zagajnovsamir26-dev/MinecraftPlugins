package ru.prefixstudio;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import java.util.Map;

public final class MiniTemplate {

  private static final MiniMessage MM = MiniMessage.miniMessage();

  private MiniTemplate() {}

  public static Component render(String template, Map<String, Component> placeholders) {
    if (template == null || template.isEmpty()) {
      return Component.empty();
    }
    String normalized = template;
    TagResolver.Builder builder = TagResolver.builder();
    for (Map.Entry<String, Component> entry : placeholders.entrySet()) {
      String name = entry.getKey();
      normalized = normalized.replace("%" + name + "%", "<" + name + ">");
      builder.resolver(
          Placeholder.component(
              name, entry.getValue() == null ? Component.empty() : entry.getValue()));
    }
    try {
      return MM.deserialize(normalized, builder.build());
    } catch (Exception e) {
      return Component.text(template);
    }
  }
}
