package ru.prefixstudio;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public final class PrefixStore {

  private final PrefixStudioPlugin plugin;
  private final File file;
  private final Map<UUID, PrefixData> cache = new ConcurrentHashMap<>();
  private final Object writeLock = new Object();

  public PrefixStore(PrefixStudioPlugin plugin) {
    this.plugin = plugin;
    this.file = new File(plugin.getDataFolder(), "data.yml");
  }

  public void load() {
    cache.clear();
    if (!file.exists()) {
      return;
    }
    YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
    ConfigurationSection players = yaml.getConfigurationSection("players");
    if (players == null) {
      return;
    }
    int broken = 0;
    for (String key : players.getKeys(false)) {
      UUID uuid;
      try {
        uuid = UUID.fromString(key);
      } catch (IllegalArgumentException e) {
        broken++;
        continue;
      }
      ConfigurationSection section = players.getConfigurationSection(key);
      if (section == null) {
        continue;
      }
      cache.put(uuid, read(section));
    }
    plugin.getLogger().info("Загружено префиксов игроков: " + cache.size());
    if (broken > 0) {
      plugin.getLogger().warning("Пропущено записей с некорректным UUID: " + broken);
    }
  }

  private PrefixData read(ConfigurationSection section) {
    PrefixData data = createDefault();
    data.setText(section.getString("text", data.getText()));
    data.setColor(PrefixColor.fromString(section.getString("color"), data.getColor()));
    data.setGradient(PrefixGradient.fromString(section.getString("gradient"), data.getGradient()));
    data.setFont(PrefixFont.fromString(section.getString("font"), data.getFont()));
    data.setBold(section.getBoolean("bold", false));
    data.setItalic(section.getBoolean("italic", false));
    data.setUnderlined(section.getBoolean("underlined", false));
    data.setStrikethrough(section.getBoolean("strikethrough", false));
    data.setObfuscated(section.getBoolean("obfuscated", false));
    data.setEnabled(section.getBoolean("enabled", true));
    return data;
  }

  public PrefixData createDefault() {
    Settings settings = plugin.getSettings();
    PrefixData data = new PrefixData();
    data.setText(settings.getDefaultText());
    data.setColor(settings.getDefaultColor());
    data.setGradient(settings.getDefaultGradient());
    data.setFont(settings.getDefaultFont());
    data.setEnabled(true);
    return data;
  }

  public void reset(PrefixData target) {
    PrefixData defaults = createDefault();
    target.setText(defaults.getText());
    target.setColor(defaults.getColor());
    target.setGradient(defaults.getGradient());
    target.setFont(defaults.getFont());
    target.setBold(false);
    target.setItalic(false);
    target.setUnderlined(false);
    target.setStrikethrough(false);
    target.setObfuscated(false);
    target.setEnabled(defaults.isEnabled());
  }

  public PrefixData get(UUID uuid) {
    return cache.computeIfAbsent(uuid, key -> createDefault());
  }

  public PrefixData getIfPresent(UUID uuid) {
    return cache.get(uuid);
  }

  public void saveAsync() {
    Map<UUID, PrefixData> snapshot = snapshot();
    plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> write(snapshot));
  }

  public void saveNow() {
    write(snapshot());
  }

  private Map<UUID, PrefixData> snapshot() {
    Map<UUID, PrefixData> copy = new HashMap<>();
    cache.forEach((uuid, data) -> copy.put(uuid, data.copy()));
    return copy;
  }

  private void write(Map<UUID, PrefixData> snapshot) {
    if (snapshot.isEmpty()) {
      return;
    }
    synchronized (writeLock) {
      YamlConfiguration yaml = new YamlConfiguration();
      for (Map.Entry<UUID, PrefixData> entry : snapshot.entrySet()) {
        PrefixData data = entry.getValue();
        String base = "players." + entry.getKey() + ".";
        yaml.set(base + "text", data.getText());
        yaml.set(base + "color", data.getColor().name());
        yaml.set(base + "gradient", data.getGradient().name());
        yaml.set(base + "font", data.getFont().name());
        yaml.set(base + "bold", data.isBold());
        yaml.set(base + "italic", data.isItalic());
        yaml.set(base + "underlined", data.isUnderlined());
        yaml.set(base + "strikethrough", data.isStrikethrough());
        yaml.set(base + "obfuscated", data.isObfuscated());
        yaml.set(base + "enabled", data.isEnabled());
      }
      try {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
          plugin.getLogger().warning("Не удалось создать папку плагина для сохранения data.yml.");
        }
        yaml.save(file);
      } catch (IOException ex) {
        plugin.getLogger().log(Level.SEVERE, "Не удалось сохранить data.yml", ex);
      }
    }
  }
}
