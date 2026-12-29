package ru.prefixstudio.menu;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import ru.prefixstudio.MiniTemplate;
import ru.prefixstudio.PrefixColor;
import ru.prefixstudio.PrefixData;
import ru.prefixstudio.PrefixFont;
import ru.prefixstudio.PrefixGradient;
import ru.prefixstudio.PrefixStudioPlugin;
import ru.prefixstudio.Settings;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public final class MenuManager {

  private static final int SIZE = 54;
  private static final int TITLE_SLOT = 4;
  private static final int BACK_SLOT = 49;

  private static final int[] COLOR_SLOTS = {
    10, 12, 14, 16, 19, 21, 23, 25, 28, 30, 32, 34, 37, 39, 41, 43
  };
  private static final PrefixColor[] COLOR_ORDER = {
    PrefixColor.BLACK, PrefixColor.DARK_BLUE, PrefixColor.DARK_GREEN, PrefixColor.DARK_AQUA,
    PrefixColor.DARK_RED, PrefixColor.DARK_PURPLE, PrefixColor.GOLD, PrefixColor.GRAY,
    PrefixColor.DARK_GRAY, PrefixColor.BLUE, PrefixColor.GREEN, PrefixColor.AQUA,
    PrefixColor.RED, PrefixColor.LIGHT_PURPLE, PrefixColor.YELLOW, PrefixColor.WHITE
  };

  private static final int[] GRADIENT_SLOTS = {11, 13, 15, 20, 22, 24, 29, 31, 33};
  private static final PrefixGradient[] GRADIENT_ORDER = {
    PrefixGradient.NONE, PrefixGradient.FIRE, PrefixGradient.OCEAN,
    PrefixGradient.SUNSET, PrefixGradient.RAINBOW, PrefixGradient.GOLD,
    PrefixGradient.NEON, PrefixGradient.MATRIX, PrefixGradient.SPACE
  };

  private static final int[] FONT_SLOTS = {10, 12, 14, 16, 19, 21, 23, 25, 28, 30, 32, 34};
  private static final int[] STYLE_SLOTS = {11, 12, 13, 14, 15};
  private static final String[] STYLE_NAMES = {
    "Жирный", "Курсив", "Подчёркнутый", "Зачёркнутый", "Магический"
  };
  private static final String[] STYLE_DESCRIPTIONS = {
    "Делает буквы толще и заметнее",
    "Наклоняет буквы вправо",
    "Добавляет линию под текстом",
    "Перечёркивает текст линией",
    "Случайно перемешивает буквы"
  };
  private static final Material[] STYLE_ICONS = {
    Material.ANVIL, Material.FEATHER, Material.STRING, Material.IRON_BARS, Material.ENDER_EYE
  };
  private static final TextDecoration[] STYLE_DECORATIONS = {
    TextDecoration.BOLD,
    TextDecoration.ITALIC,
    TextDecoration.UNDERLINED,
    TextDecoration.STRIKETHROUGH,
    TextDecoration.OBFUSCATED
  };

  private final PrefixStudioPlugin plugin;

  public MenuManager(PrefixStudioPlugin plugin) {
    this.plugin = plugin;
  }

  public void openMain(Player player) {
    player.openInventory(build(PrefixMenuHolder.View.MAIN, player));
    PrefixData data = plugin.getStore().getIfPresent(player.getUniqueId());
    if (data != null && !data.hasText()) {
      player.sendActionBar(plugin.getMessages().get("menu-hint-no-text"));
    }
  }

  public void openColor(Player player) {
    player.openInventory(build(PrefixMenuHolder.View.COLOR, player));
  }

  public void openGradient(Player player) {
    player.openInventory(build(PrefixMenuHolder.View.GRADIENT, player));
  }

  public void openFont(Player player) {
    player.openInventory(build(PrefixMenuHolder.View.FONT, player));
  }

  public void openStyle(Player player) {
    player.openInventory(build(PrefixMenuHolder.View.STYLE, player));
  }

  public void openHelp(Player player) {
    player.openInventory(build(PrefixMenuHolder.View.HELP, player));
  }

  private void openLater(Player player, PrefixMenuHolder.View view) {
    plugin
        .getServer()
        .getScheduler()
        .runTask(plugin, () -> player.openInventory(build(view, player)));
  }

  private Inventory build(PrefixMenuHolder.View view, Player player) {
    PrefixMenuHolder holder = new PrefixMenuHolder(view);
    Inventory inventory = Bukkit.createInventory(holder, SIZE, title(view));
    holder.setInventory(inventory);
    populate(holder, inventory, player);
    return inventory;
  }

  private Component title(PrefixMenuHolder.View view) {
    return switch (view) {
      case MAIN -> MenuIcons.mm("<gradient:#C084FC:#F472B6:#60A5FA>✦ PrefixStudio ✦</gradient>");
      case COLOR -> MenuIcons.mm("<gradient:#F472B6:#FB923C>Цвет текста</gradient>");
      case GRADIENT -> MenuIcons.mm("<gradient:#F97316:#EC4899>Градиент (перелив)</gradient>");
      case FONT -> MenuIcons.mm("<gradient:#60A5FA:#A855F7>Шрифт (вид букв)</gradient>");
      case STYLE -> MenuIcons.mm("<gradient:#22D3EE:#818CF8>Эффекты текста</gradient>");
      case HELP -> MenuIcons.mm("<gradient:#FBBF24:#F472B6>Инструкция</gradient>");
    };
  }

  public void populate(PrefixMenuHolder holder, Inventory inventory, Player player) {
    inventory.clear();
    fillFrame(inventory);
    PrefixData data = plugin.getStore().get(player.getUniqueId());
    switch (holder.getView()) {
      case MAIN -> fillMain(inventory, player, data);
      case COLOR -> fillColor(inventory, data);
      case GRADIENT -> fillGradient(inventory, data);
      case FONT -> fillFont(inventory, data);
      case STYLE -> fillStyle(inventory, player, data);
      case HELP -> fillHelp(inventory, player, data);
    }
  }

  private void fillFrame(Inventory inventory) {
    for (int slot = 0; slot < SIZE; slot++) {
      int row = slot / 9;
      int column = slot % 9;
      boolean border = row == 0 || row == 5 || column == 0 || column == 8;
      if (!border) {
        inventory.setItem(slot, MenuIcons.blankPane(Material.BLACK_STAINED_GLASS_PANE));
        continue;
      }
      boolean corner = (row == 0 || row == 5) && (column == 0 || column == 8);
      if (corner) {
        inventory.setItem(
            slot,
            MenuIcons.pane(
                Material.MAGENTA_STAINED_GLASS_PANE, "<gradient:#F0ABFC:#E879F9>✦</gradient>"));
      } else {
        inventory.setItem(slot, MenuIcons.pane(Material.PURPLE_STAINED_GLASS_PANE, "<#8B5CF6>✦"));
      }
    }
  }

  private void fillMain(Inventory inventory, Player player, PrefixData data) {
    inventory.setItem(
        TITLE_SLOT,
        MenuIcons.base(
            Material.NETHER_STAR,
            MenuIcons.mm("<gradient:#C084FC:#F472B6:#60A5FA>✦ PrefixStudio ✦</gradient>"),
            MenuIcons.lore(
                "<gray>Настрой свой префикс за 4 простых шага:",
                "<white>1.</white> <gray>Придумай текст</gray>",
                "<white>2.</white> <gray>Выбери цвет или перелив</gray>",
                "<white>3.</white> <gray>Подбери шрифт</gray>",
                "<white>4.</white> <gray>Добавь эффекты текста</gray>",
                "",
                "<yellow>▸ Нажми, чтобы открыть инструкцию</yellow>")));

    List<Component> textLore = new ArrayList<>();
    if (data.hasText()) {
      textLore.add(
          MenuIcons.mm("<gray>Сейчас: ").append(plugin.getRenderer().renderIgnoringEnabled(data)));
    } else {
      textLore.add(MenuIcons.mm("<gray>Сейчас: <red>текст не задан</red>"));
    }
    textLore.add(Component.empty());
    textLore.add(MenuIcons.mm("<yellow>▸ Нажми и напиши текст в чат</yellow>"));
    textLore.add(MenuIcons.mm("<dark_gray>Например: Легенда, Мастер, Про</dark_gray>"));
    inventory.setItem(
        11,
        MenuIcons.base(
            Material.NAME_TAG,
            MenuIcons.mm("<gradient:#C084FC:#F472B6>Текст префикса</gradient>"),
            textLore));

    inventory.setItem(13, buildPreviewHead(player, data));
    inventory.setItem(15, buildColorButton(data));

    PrefixFont font = data.getFont();
    inventory.setItem(
        20,
        MenuIcons.base(
            font.getIcon(),
            MenuIcons.mm("<gradient:#60A5FA:#A78BFA>Шрифт</gradient>"),
            List.of(
                MenuIcons.mm(
                    "<gray>Сейчас: <white>"
                        + font.apply("Prefix")
                        + "</white> <dark_gray>("
                        + font.getDisplayName()
                        + ")</dark_gray>"),
                Component.empty(),
                MenuIcons.mm("<yellow>▸ Выбрать вид букв</yellow>"),
                MenuIcons.mm("<dark_gray>12 вариантов: готика, рукописный…</dark_gray>"))));

    boolean enabled = data.isEnabled();
    List<Component> toggleLore =
        enabled
            ? MenuIcons.lore(
                "<gray>Показывается в чате и таб-листе</gray>",
                "",
                "<yellow>▸ Нажми, чтобы выключить</yellow>")
            : MenuIcons.lore(
                "<gray>Скрыт в чате и таб-листе</gray>",
                "",
                "<yellow>▸ Нажми, чтобы включить</yellow>");
    inventory.setItem(
        22,
        MenuIcons.base(
            enabled ? Material.LIME_DYE : Material.GRAY_DYE,
            MenuIcons.mm(
                enabled ? "<green>Префикс: включён</green>" : "<red>Префикс: выключен</red>"),
            toggleLore));

    inventory.setItem(
        24,
        MenuIcons.base(
            Material.OAK_SIGN,
            MenuIcons.mm("<gradient:#22D3EE:#818CF8>Эффекты текста</gradient>"),
            List.of(
                MenuIcons.mm("<gray>Сейчас: " + formatSummary(data)),
                Component.empty(),
                MenuIcons.mm("<yellow>▸ Включить или выключить эффекты</yellow>"),
                MenuIcons.mm("<dark_gray>Жирный · Курсив · Подчёркнутый</dark_gray>"),
                MenuIcons.mm("<dark_gray>Зачёркнутый · Магический</dark_gray>"))));

    PrefixGradient gradient = data.getGradient();
    List<Component> gradientLore = new ArrayList<>();
    if (gradient.isEnabled()) {
      gradientLore.add(
          MenuIcons.mm(
              "<gray>Сейчас: "
                  + gradient.mmOpen()
                  + gradient.getDisplayName()
                  + gradient.mmClose()));
    } else {
      gradientLore.add(MenuIcons.mm("<gray>Сейчас: <white>выключен</white>"));
    }
    gradientLore.add(Component.empty());
    gradientLore.add(MenuIcons.mm("<yellow>▸ Выбрать готовый перелив</yellow>"));
    gradientLore.add(MenuIcons.mm("<dark_gray>Перелив заменяет обычный цвет текста</dark_gray>"));
    inventory.setItem(
        29,
        MenuIcons.base(
            Material.AMETHYST_SHARD,
            MenuIcons.mm("<gradient:#F97316:#EC4899>Градиент (перелив)</gradient>"),
            gradientLore));

    inventory.setItem(
        31,
        MenuIcons.base(
            Material.FIREWORK_ROCKET,
            MenuIcons.mm("<gradient:#FACC15:#FB7185>Мне повезёт!</gradient>"),
            MenuIcons.lore(
                "<gray>Случайно подберёт цвет, перелив,",
                "<gray>шрифт и эффекты текста.",
                "",
                "<yellow>▸ Попробовать случайный стиль</yellow>")));

    inventory.setItem(
        33,
        MenuIcons.base(
            Material.BARRIER,
            MenuIcons.mm("<gradient:#F87171:#FB923C>Сбросить всё</gradient>"),
            MenuIcons.lore(
                "<gray>Удалит текст и вернёт стандартные",
                "<gray>цвет, перелив, шрифт и эффекты.",
                "",
                "<yellow>▸ Нажми, чтобы сбросить</yellow>")));

    inventory.setItem(
        40,
        MenuIcons.base(
            Material.BOOK,
            MenuIcons.mm("<gradient:#FBBF24:#F472B6>Как настроить?</gradient>"),
            MenuIcons.lore(
                "<gray>Короткая инструкция из 6 шагов",
                "<gray>с примерами и подсказками.",
                "",
                "<yellow>▸ Нажми, чтобы открыть</yellow>")));

    inventory.setItem(
        BACK_SLOT,
        MenuIcons.base(
            Material.ARROW,
            MenuIcons.mm("<gray>Закрыть меню</gray>"),
            MenuIcons.lore("<dark_gray>Выйти из настроек</dark_gray>")));
  }

  private ItemStack buildPreviewHead(Player player, PrefixData data) {
    boolean visible = data.hasVisiblePrefix();
    List<Component> lore = new ArrayList<>();
    if (!data.hasText()) {
      lore.add(MenuIcons.mm("<red>● Текст не задан</red>"));
      lore.add(Component.empty());
      lore.add(MenuIcons.mm("<gray>Нажми на <white>«Текст префикса»</white>,"));
      lore.add(MenuIcons.mm("<gray>и напиши, что показать перед ником."));
    } else {
      lore.add(
          visible
              ? MenuIcons.mm("<green>● Префикс включён</green>")
              : MenuIcons.mm("<red>● Префикс выключен</red>"));
      lore.add(Component.empty());
      lore.add(MenuIcons.mm("<gray>В чате:"));
      lore.add(buildChatPreview(player, data));
      lore.add(Component.empty());
      lore.add(MenuIcons.mm("<gray>В таб-листе:"));
      lore.add(buildTabEntry(player, data));
    }
    lore.add(Component.empty());
    lore.add(MenuIcons.mm("<dark_gray>Нажми, чтобы показать превью в чате</dark_gray>"));
    return MenuIcons.skull(
        player, MenuIcons.mm("<gradient:#FDE68A:#F472B6>Твой префикс</gradient>"), lore);
  }

  private Component buildChatPreview(Player player, PrefixData data) {
    boolean visible = data.hasVisiblePrefix();
    return Component.text()
        .append(visible ? plugin.getRenderer().render(data) : Component.empty())
        .append(visible ? Component.text(" ") : Component.empty())
        .append(Component.text(player.getName(), NamedTextColor.WHITE))
        .append(MenuIcons.mm(" <dark_gray>»</dark_gray> <white>Привет!</white>"))
        .build();
  }

  private ItemStack buildColorButton(PrefixData data) {
    PrefixGradient gradient = data.getGradient();
    int[] colors =
        gradient.isEnabled() ? gradient.previewColors() : new int[] {data.getColor().getRgb()};
    List<Component> lore = new ArrayList<>();
    if (gradient.isEnabled()) {
      lore.add(
          MenuIcons.mm(
              "<gray>Сейчас: перелив "
                  + gradient.mmOpen()
                  + gradient.getDisplayName()
                  + gradient.mmClose()));
      lore.add(Component.empty());
      lore.add(MenuIcons.mm("<yellow>▸ Выбрать один из 16 цветов</yellow>"));
      lore.add(MenuIcons.mm("<dark_gray>Выбор цвета отключит перелив</dark_gray>"));
    } else {
      lore.add(
          MenuIcons.mm(
              "<gray>Сейчас: <"
                  + data.getColor().mmTag()
                  + ">"
                  + data.getColor().getDisplayName()
                  + "</"
                  + data.getColor().mmTag()
                  + "> <dark_gray>("
                  + data.getColor().getHex()
                  + ")</dark_gray>"));
      lore.add(Component.empty());
      lore.add(MenuIcons.mm("<yellow>▸ Выбрать один из 16 цветов</yellow>"));
      lore.add(MenuIcons.mm("<dark_gray>Либо включи перелив в разделе «Градиент»</dark_gray>"));
    }
    return MenuIcons.star(
        colors, MenuIcons.mm("<gradient:#F472B6:#FB923C>Цвет текста</gradient>"), lore, false);
  }

  private void fillColor(Inventory inventory, PrefixData data) {
    PrefixGradient gradient = data.getGradient();
    int[] currentColors =
        gradient.isEnabled() ? gradient.previewColors() : new int[] {data.getColor().getRgb()};
    List<Component> headerLore = new ArrayList<>();
    if (gradient.isEnabled()) {
      headerLore.add(
          MenuIcons.mm(
              "<gray>Сейчас действует перелив <white>"
                  + gradient.getDisplayName()
                  + "</white>.</gray>"));
      headerLore.add(MenuIcons.mm("<gray>Выбор цвета его отключит.</gray>"));
    } else {
      headerLore.add(
          MenuIcons.mm(
              "<gray>Текущий цвет: <"
                  + data.getColor().mmTag()
                  + ">"
                  + data.getColor().getDisplayName()
                  + "</"
                  + data.getColor().mmTag()
                  + ">"));
      headerLore.add(MenuIcons.mm("<yellow>▸ Нажми на цвет, чтобы применить его</yellow>"));
    }
    inventory.setItem(
        TITLE_SLOT,
        MenuIcons.star(
            currentColors,
            MenuIcons.mm("<gradient:#F472B6:#FB923C>Цвет текста</gradient>"),
            headerLore,
            false));

    for (int i = 0; i < COLOR_ORDER.length && i < COLOR_SLOTS.length; i++) {
      PrefixColor color = COLOR_ORDER[i];
      boolean selected = !gradient.isEnabled() && data.getColor() == color;
      List<Component> lore = new ArrayList<>();
      lore.add(MenuIcons.mm("<gray>HEX-код: <white>" + color.getHex() + "</white></gray>"));
      lore.add(Component.empty());
      lore.add(
          selected
              ? MenuIcons.mm("<green>✔ Выбран</green>")
              : MenuIcons.mm("<yellow>▸ Нажми, чтобы выбрать</yellow>"));
      inventory.setItem(
          COLOR_SLOTS[i],
          MenuIcons.star(
              new int[] {color.getRgb()},
              MenuIcons.mm(
                  "<" + color.mmTag() + ">" + color.getDisplayName() + "</" + color.mmTag() + ">"),
              lore,
              selected));
    }
    inventory.setItem(BACK_SLOT, backButton());
  }

  private void fillGradient(Inventory inventory, PrefixData data) {
    inventory.setItem(
        TITLE_SLOT,
        MenuIcons.star(
            PrefixGradient.RAINBOW.previewColors(),
            MenuIcons.mm("<gradient:#F97316:#EC4899>Градиент (перелив)</gradient>"),
            MenuIcons.lore(
                "<gray>Перелив плавно меняет цвет букв.",
                "<gray>Он заменяет обычный цвет текста.",
                "<yellow>▸ Нажми на вариант, чтобы применить</yellow>"),
            false));

    for (int i = 0; i < GRADIENT_ORDER.length && i < GRADIENT_SLOTS.length; i++) {
      PrefixGradient gradient = GRADIENT_ORDER[i];
      boolean selected = data.getGradient() == gradient;
      List<Component> lore = new ArrayList<>();
      lore.add(MenuIcons.mm("<gray>" + gradient.getDescription() + "</gray>"));
      if (gradient.isEnabled()) {
        if (gradient.isRainbow()) {
          lore.add(MenuIcons.mm("<rainbow>Все цвета радуги</rainbow>"));
        } else {
          lore.add(
              MenuIcons.mm(
                  "<"
                      + gradient.getStartHex()
                      + ">"
                      + gradient.getStartHex()
                      + " <dark_gray>→</dark_gray> <"
                      + gradient.getEndHex()
                      + ">"
                      + gradient.getEndHex()));
        }
      }
      lore.add(Component.empty());
      lore.add(
          selected
              ? MenuIcons.mm("<green>✔ Выбран</green>")
              : MenuIcons.mm("<yellow>▸ Нажми, чтобы выбрать</yellow>"));
      Component name =
          gradient.isEnabled()
              ? MenuIcons.mm(gradient.mmOpen() + gradient.getDisplayName() + gradient.mmClose())
              : MenuIcons.mm("<gray>" + gradient.getDisplayName() + "</gray>");
      inventory.setItem(
          GRADIENT_SLOTS[i], MenuIcons.star(gradient.previewColors(), name, lore, selected));
    }
    inventory.setItem(BACK_SLOT, backButton());
  }

  private void fillFont(Inventory inventory, PrefixData data) {
    PrefixFont current = data.getFont();
    inventory.setItem(
        TITLE_SLOT,
        MenuIcons.base(
            Material.ENCHANTED_BOOK,
            MenuIcons.mm("<gradient:#60A5FA:#A855F7>Шрифт (вид букв)</gradient>"),
            MenuIcons.lore(
                "<gray>Выбери, как будут выглядеть буквы.",
                "<gray>Сейчас: <white>"
                    + current.apply("Prefix")
                    + "</white> <dark_gray>("
                    + current.getDisplayName()
                    + ")</dark_gray>",
                "",
                "<dark_gray>Латинские буквы и цифры меняются,</dark_gray>",
                "<dark_gray>кириллица остаётся обычной</dark_gray>")));

    PrefixFont[] fonts = PrefixFont.values();
    for (int i = 0; i < fonts.length && i < FONT_SLOTS.length; i++) {
      PrefixFont font = fonts[i];
      boolean selected = current == font;
      List<Component> lore = new ArrayList<>();
      lore.add(MenuIcons.mm("<gray>Шрифт: <white>" + font.getDisplayName() + "</white></gray>"));
      lore.add(MenuIcons.mm("<gray>Пример: <white>" + font.apply("Legend") + "</white></gray>"));
      lore.add(Component.empty());
      lore.add(
          selected
              ? MenuIcons.mm("<green>✔ Выбран</green>")
              : MenuIcons.mm("<yellow>▸ Нажми, чтобы выбрать</yellow>"));
      Component name =
          MenuIcons.mm("<gradient:#C084FC:#F472B6>" + font.apply("Prefix") + "</gradient>");
      inventory.setItem(FONT_SLOTS[i], MenuIcons.base(font.getIcon(), name, lore, selected));
    }
    inventory.setItem(BACK_SLOT, backButton());
  }

  private void fillStyle(Inventory inventory, Player player, PrefixData data) {
    inventory.setItem(
        TITLE_SLOT,
        MenuIcons.base(
            Material.OAK_SIGN,
            MenuIcons.mm("<gradient:#22D3EE:#818CF8>Эффекты текста</gradient>"),
            MenuIcons.lore(
                "<gray>Каждый эффект можно включить или выключить.",
                "<gray>Он работает вместе с цветом и шрифтом.",
                "<yellow>▸ Нажми на эффект, чтобы переключить</yellow>")));

    for (int i = 0; i < STYLE_SLOTS.length; i++) {
      boolean enabled =
          switch (i) {
            case 0 -> data.isBold();
            case 1 -> data.isItalic();
            case 2 -> data.isUnderlined();
            case 3 -> data.isStrikethrough();
            default -> data.isObfuscated();
          };
      Component name = MenuIcons.mm("<gradient:#C084FC:#F472B6>" + STYLE_NAMES[i] + "</gradient>");
      if (i != 4) {
        name = name.decorate(STYLE_DECORATIONS[i]);
      }
      List<Component> lore = new ArrayList<>();
      lore.add(MenuIcons.mm("<gray>" + STYLE_DESCRIPTIONS[i] + "</gray>"));
      if (i == 4) {
        lore.add(
            MenuIcons.mm("<gray>Пример: <white><obfuscated>Текст</obfuscated></white></gray>"));
      }
      lore.add(Component.empty());
      lore.add(
          enabled
              ? MenuIcons.mm("<green>✔ Включено</green>")
              : MenuIcons.mm("<red>✖ Выключено</red>"));
      lore.add(MenuIcons.mm("<yellow>▸ Нажми, чтобы переключить</yellow>"));
      inventory.setItem(STYLE_SLOTS[i], MenuIcons.base(STYLE_ICONS[i], name, lore, enabled));
    }

    PrefixData previewData = data.copy();
    previewData.setEnabled(true);
    Component previewName =
        previewData.hasText()
            ? plugin.getRenderer().render(previewData)
            : MenuIcons.mm("<gray>Твой префикс</gray>");
    inventory.setItem(
        31,
        MenuIcons.base(
            Material.PAPER,
            previewName,
            List.of(
                MenuIcons.mm("<gray>Так префикс выглядит в чате:"),
                buildChatPreview(player, previewData),
                Component.empty(),
                MenuIcons.mm("<gray>В таб-листе:"),
                buildTabEntry(player, previewData),
                Component.empty(),
                MenuIcons.mm("<dark_gray>Все изменения применяются сразу</dark_gray>"))));
    inventory.setItem(BACK_SLOT, backButton());
  }

  private void fillHelp(Inventory inventory, Player player, PrefixData data) {
    inventory.setItem(
        TITLE_SLOT,
        MenuIcons.base(
            Material.BOOK,
            MenuIcons.mm("<gradient:#FBBF24:#F472B6>Как настроить префикс</gradient>"),
            MenuIcons.lore(
                "<gray>6 простых шагов — и префикс готов.",
                "<dark_gray>Нажимай «Назад», чтобы вернуться</dark_gray>")));

    inventory.setItem(
        11,
        MenuIcons.base(
            Material.NAME_TAG,
            MenuIcons.mm("<gradient:#C084FC:#F472B6>Шаг 1 · Текст</gradient>"),
            MenuIcons.lore(
                "<gray>Нажми <white>«Текст префикса»</white> в главном меню",
                "<gray>и напиши в чат то, что хочешь видеть",
                "<gray>перед ником. Например: <white>Легенда</white>")));

    inventory.setItem(
        13,
        MenuIcons.star(
            new int[] {0xFFAA00},
            MenuIcons.mm("<gradient:#F472B6:#FB923C>Шаг 2 · Цвет</gradient>"),
            MenuIcons.lore(
                "<gray>Открой <white>«Цвет текста»</white> и выбери",
                "<gray>один из 16 цветов — он применится сразу."),
            false));

    inventory.setItem(
        15,
        MenuIcons.base(
            Material.AMETHYST_SHARD,
            MenuIcons.mm("<gradient:#F97316:#EC4899>Шаг 3 · Перелив</gradient>"),
            MenuIcons.lore(
                "<gray>Хочешь красивее? Открой <white>«Градиент»</white>",
                "<gray>и выбери готовый перелив из 8 вариантов.",
                "<dark_gray>Перелив заменяет обычный цвет текста</dark_gray>")));

    inventory.setItem(
        20,
        MenuIcons.base(
            Material.WRITABLE_BOOK,
            MenuIcons.mm("<gradient:#60A5FA:#A855F7>Шаг 4 · Шрифт</gradient>"),
            MenuIcons.lore(
                "<gray>В разделе <white>«Шрифт»</white> выбери вид букв:",
                "<gray>готика, рукописный, кружочки и другие.",
                "<dark_gray>Латиница и цифры меняются, кириллица — нет</dark_gray>")));

    inventory.setItem(
        22,
        MenuIcons.base(
            Material.OAK_SIGN,
            MenuIcons.mm("<gradient:#22D3EE:#818CF8>Шаг 5 · Эффекты</gradient>"),
            MenuIcons.lore(
                "<gray>В разделе <white>«Эффекты текста»</white> включи",
                "<gray>жирный, курсив, подчёркивание, зачёркивание",
                "<gray>или «магический» текст.")));

    inventory.setItem(
        24,
        MenuIcons.base(
            Material.LIME_DYE,
            MenuIcons.mm("<gradient:#4ADE80:#22D3EE>Шаг 6 · Включить и проверить</gradient>"),
            MenuIcons.lore(
                "<gray>Краситель в центре главного меню включает",
                "<gray>и выключает префикс. Результат сразу виден",
                "<gray>в чате и в таб-листе. Не понравилось —",
                "<gray>нажми <white>«Сбросить всё»</white>.")));

    PrefixData sample = data.copy();
    sample.setEnabled(true);
    if (!sample.hasText()) {
      sample.setText("Твой префикс");
    }
    List<Component> exampleLore = new ArrayList<>();
    exampleLore.add(MenuIcons.mm("<gray>Так это выглядит в чате:"));
    exampleLore.add(buildChatPreview(player, sample));
    exampleLore.add(Component.empty());
    exampleLore.add(MenuIcons.mm("<gray>Так это выглядит в таб-листе:"));
    exampleLore.add(buildTabEntry(player, sample));
    inventory.setItem(
        31, MenuIcons.base(Material.PAPER, plugin.getRenderer().render(sample), exampleLore));
    inventory.setItem(BACK_SLOT, backButton());
  }

  private ItemStack backButton() {
    return MenuIcons.base(
        Material.ARROW,
        MenuIcons.mm("<gradient:#94A3B8:#E2E8F0>◂ Назад в меню</gradient>"),
        MenuIcons.lore("<gray>Вернуться в главное меню</gray>"));
  }

  private String formatSummary(PrefixData data) {
    List<String> active = new ArrayList<>();
    if (data.isBold()) {
      active.add("жирный");
    }
    if (data.isItalic()) {
      active.add("курсив");
    }
    if (data.isUnderlined()) {
      active.add("подчёркнутый");
    }
    if (data.isStrikethrough()) {
      active.add("зачёркнутый");
    }
    if (data.isObfuscated()) {
      active.add("магический");
    }
    if (active.isEmpty()) {
      return "<white>обычный</white>";
    }
    return "<white>" + String.join("</white>, <white>", active) + "</white>";
  }

  public void handleClick(Player player, PrefixMenuHolder holder, Inventory inventory, int slot) {
    PrefixData data = plugin.getStore().get(player.getUniqueId());
    switch (holder.getView()) {
      case MAIN -> handleMain(player, holder, inventory, slot, data);
      case COLOR -> handleColor(player, holder, inventory, slot, data);
      case GRADIENT -> handleGradient(player, holder, inventory, slot, data);
      case FONT -> handleFont(player, holder, inventory, slot, data);
      case STYLE -> handleStyle(player, holder, inventory, slot, data);
      case HELP -> handleHelp(player, slot);
    }
  }

  private void handleMain(
      Player player, PrefixMenuHolder holder, Inventory inventory, int slot, PrefixData data) {
    switch (slot) {
      case 4, 40 -> {
        play(player, "ui.button.click", 1.0f, 1.1f);
        openLater(player, PrefixMenuHolder.View.HELP);
      }
      case 11 -> {
        play(player, "ui.button.click", 1.0f, 1.1f);
        plugin
            .getServer()
            .getScheduler()
            .runTask(
                plugin,
                () -> {
                  player.closeInventory();
                  plugin.getInputManager().start(player);
                });
      }
      case 13 -> {
        play(player, "ui.button.click", 0.8f, 1.2f);
        if (data.hasText()) {
          player.sendActionBar(
              Component.text()
                  .append(MenuIcons.mm("<gray>В чате: </gray>"))
                  .append(buildChatPreview(player, data))
                  .build());
        } else {
          player.sendActionBar(plugin.getMessages().get("no-text-yet"));
        }
      }
      case 15 -> {
        play(player, "ui.button.click", 1.0f, 1.1f);
        openLater(player, PrefixMenuHolder.View.COLOR);
      }
      case 20 -> {
        play(player, "ui.button.click", 1.0f, 1.1f);
        openLater(player, PrefixMenuHolder.View.FONT);
      }
      case 22 -> {
        data.setEnabled(!data.isEnabled());
        afterChange(player, holder, inventory, data);
        if (data.isEnabled()) {
          play(player, "block.note_block.pling", 0.7f, 1.4f);
          plugin.getMessages().send(player, "toggle-on");
        } else {
          play(player, "block.note_block.bass", 0.6f, 1.0f);
          plugin.getMessages().send(player, "toggle-off");
        }
      }
      case 24 -> {
        play(player, "ui.button.click", 1.0f, 1.1f);
        openLater(player, PrefixMenuHolder.View.STYLE);
      }
      case 29 -> {
        play(player, "ui.button.click", 1.0f, 1.1f);
        openLater(player, PrefixMenuHolder.View.GRADIENT);
      }
      case 31 -> randomize(player, holder, inventory, data);
      case 33 -> {
        plugin.getStore().reset(data);
        afterChange(player, holder, inventory, data);
        plugin.getMessages().send(player, "reset-done");
        play(player, "block.beacon.deactivate", 0.7f, 1.2f);
      }
      case 49 -> {
        play(player, "ui.button.click", 0.7f, 0.9f);
        plugin.getServer().getScheduler().runTask(plugin, () -> player.closeInventory());
      }
      default -> {}
    }
  }

  private void handleHelp(Player player, int slot) {
    if (slot == BACK_SLOT) {
      back(player);
    }
  }

  private void handleColor(
      Player player, PrefixMenuHolder holder, Inventory inventory, int slot, PrefixData data) {
    if (slot == BACK_SLOT) {
      back(player);
      return;
    }
    int index = indexOf(COLOR_SLOTS, slot);
    if (index < 0 || index >= COLOR_ORDER.length) {
      return;
    }
    data.setColor(COLOR_ORDER[index]);
    data.setGradient(PrefixGradient.NONE);
    afterChange(player, holder, inventory, data);
    play(player, "entity.experience_orb.pickup", 0.6f, 1.4f);
  }

  private void handleGradient(
      Player player, PrefixMenuHolder holder, Inventory inventory, int slot, PrefixData data) {
    if (slot == BACK_SLOT) {
      back(player);
      return;
    }
    int index = indexOf(GRADIENT_SLOTS, slot);
    if (index < 0 || index >= GRADIENT_ORDER.length) {
      return;
    }
    data.setGradient(GRADIENT_ORDER[index]);
    afterChange(player, holder, inventory, data);
    play(player, "entity.experience_orb.pickup", 0.6f, 1.4f);
  }

  private void handleFont(
      Player player, PrefixMenuHolder holder, Inventory inventory, int slot, PrefixData data) {
    if (slot == BACK_SLOT) {
      back(player);
      return;
    }
    int index = indexOf(FONT_SLOTS, slot);
    PrefixFont[] fonts = PrefixFont.values();
    if (index < 0 || index >= fonts.length) {
      return;
    }
    data.setFont(fonts[index]);
    afterChange(player, holder, inventory, data);
    play(player, "entity.experience_orb.pickup", 0.6f, 1.4f);
  }

  private void handleStyle(
      Player player, PrefixMenuHolder holder, Inventory inventory, int slot, PrefixData data) {
    if (slot == BACK_SLOT) {
      back(player);
      return;
    }
    int index = indexOf(STYLE_SLOTS, slot);
    if (index < 0) {
      return;
    }
    switch (index) {
      case 0 -> data.setBold(!data.isBold());
      case 1 -> data.setItalic(!data.isItalic());
      case 2 -> data.setUnderlined(!data.isUnderlined());
      case 3 -> data.setStrikethrough(!data.isStrikethrough());
      case 4 -> data.setObfuscated(!data.isObfuscated());
      default -> {
        return;
      }
    }
    afterChange(player, holder, inventory, data);
    play(player, "ui.button.click", 0.7f, 1.3f);
  }

  private void randomize(
      Player player, PrefixMenuHolder holder, Inventory inventory, PrefixData data) {
    ThreadLocalRandom random = ThreadLocalRandom.current();
    PrefixGradient[] gradients = PrefixGradient.values();
    PrefixColor[] colors = PrefixColor.values();
    PrefixFont[] fonts = PrefixFont.values();
    data.setGradient(gradients[random.nextInt(gradients.length)]);
    data.setColor(colors[random.nextInt(colors.length)]);
    data.setFont(fonts[random.nextInt(fonts.length)]);
    data.setBold(random.nextInt(100) < 50);
    data.setItalic(random.nextInt(100) < 35);
    data.setUnderlined(random.nextInt(100) < 25);
    data.setStrikethrough(random.nextInt(100) < 15);
    data.setObfuscated(random.nextInt(100) < 5);
    afterChange(player, holder, inventory, data);
    play(player, "entity.player.levelup", 0.6f, 1.1f);
    plugin.getMessages().send(player, "random-done");
  }

  private void back(Player player) {
    play(player, "ui.button.click", 0.8f, 1.2f);
    openLater(player, PrefixMenuHolder.View.MAIN);
  }

  private void afterChange(
      Player player, PrefixMenuHolder holder, Inventory inventory, PrefixData data) {
    plugin.getStore().saveAsync();
    populate(holder, inventory, player);
    applyTab(player);
  }

  public Component buildTabEntry(Player player, PrefixData data) {
    Settings settings = plugin.getSettings();
    boolean visible = data != null && data.hasVisiblePrefix();
    Map<String, Component> placeholders = new HashMap<>();
    placeholders.put("prefix", visible ? plugin.getRenderer().render(data) : Component.empty());
    placeholders.put(
        "separator",
        visible ? MiniTemplate.render(settings.getTabSeparator(), Map.of()) : Component.empty());
    placeholders.put("player", Component.text(player.getName()));
    return MiniTemplate.render(settings.getTabEntry(), placeholders);
  }

  public void applyTab(Player player) {
    if (!plugin.getSettings().isTablistEnabled()) {
      return;
    }
    PrefixData data = plugin.getStore().getIfPresent(player.getUniqueId());
    player.playerListName(buildTabEntry(player, data));
  }

  public void updateTabHeaderFooter() {
    Settings settings = plugin.getSettings();
    if (!settings.isTablistEnabled() || !settings.isTabHeaderFooterEnabled()) {
      return;
    }
    int online = Bukkit.getOnlinePlayers().size();
    int max = Bukkit.getMaxPlayers();
    Map<String, Component> placeholders = new HashMap<>();
    placeholders.put("online", Component.text(online));
    placeholders.put("max", Component.text(max));
    Component header = MiniTemplate.render(settings.getTabHeader(), placeholders);
    Component footer = MiniTemplate.render(settings.getTabFooter(), placeholders);
    for (Player player : Bukkit.getOnlinePlayers()) {
      player.sendPlayerListHeaderAndFooter(header, footer);
    }
  }

  public void clearTabHeaderFooter() {
    for (Player player : Bukkit.getOnlinePlayers()) {
      player.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
    }
  }

  private void play(Player player, String key, float volume, float pitch) {
    player.playSound(Sound.sound(Key.key("minecraft", key), Sound.Source.MASTER, volume, pitch));
  }

  private static int indexOf(int[] slots, int slot) {
    for (int i = 0; i < slots.length; i++) {
      if (slots[i] == slot) {
        return i;
      }
    }
    return -1;
  }
}
