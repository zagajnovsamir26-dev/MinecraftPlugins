package ru.prefixstudio.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.FireworkEffect;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkEffectMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;

public final class MenuIcons {

  private static final MiniMessage MM = MiniMessage.miniMessage();

  private MenuIcons() {}

  public static Component mm(String value) {
    return MM.deserialize(value)
        .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
  }

  public static Component noItalic(Component component) {
    return component.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
  }

  public static List<Component> lore(String... lines) {
    List<Component> list = new ArrayList<>(lines.length);
    for (String line : lines) {
      if (line == null || line.isEmpty()) {
        list.add(Component.empty());
      } else {
        list.add(mm(line));
      }
    }
    return list;
  }

  public static ItemStack blankPane(Material material) {
    return base(material, Component.text(" "), null, false);
  }

  public static ItemStack pane(Material material, String nameMiniMessage) {
    return base(material, mm(nameMiniMessage), null, false);
  }

  public static ItemStack base(Material material, Component name, List<Component> lore) {
    return base(material, name, lore, false);
  }

  public static ItemStack base(
      Material material, Component name, List<Component> lore, boolean glow) {
    ItemStack item = new ItemStack(material);
    ItemMeta meta = item.getItemMeta();
    if (meta != null) {
      decorate(meta, name, lore, glow);
      item.setItemMeta(meta);
    }
    return item;
  }

  public static ItemStack star(
      int[] rgbColors, Component name, List<Component> lore, boolean glow) {
    ItemStack item = new ItemStack(Material.FIREWORK_STAR);
    if (item.getItemMeta() instanceof FireworkEffectMeta meta) {
      FireworkEffect.Builder builder = FireworkEffect.builder().with(FireworkEffect.Type.BALL);
      for (int rgb : rgbColors) {
        builder.withColor(org.bukkit.Color.fromRGB(rgb & 0xFFFFFF));
      }
      meta.setEffect(builder.build());
      decorate(meta, name, lore, glow);
      item.setItemMeta(meta);
    }
    return item;
  }

  public static ItemStack skull(Player player, Component name, List<Component> lore) {
    ItemStack item = new ItemStack(Material.PLAYER_HEAD);
    if (item.getItemMeta() instanceof SkullMeta meta) {
      meta.setOwningPlayer(player);
      decorate(meta, name, lore, false);
      item.setItemMeta(meta);
    }
    return item;
  }

  private static void decorate(ItemMeta meta, Component name, List<Component> lore, boolean glow) {
    meta.displayName(noItalic(name));
    if (lore != null && !lore.isEmpty()) {
      List<Component> cleaned = new ArrayList<>(lore.size());
      for (Component line : lore) {
        cleaned.add(noItalic(line));
      }
      meta.lore(cleaned);
    }
    meta.addItemFlags(
        ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP, ItemFlag.HIDE_ENCHANTS);
    if (glow) {
      meta.setEnchantmentGlintOverride(true);
    }
  }
}
