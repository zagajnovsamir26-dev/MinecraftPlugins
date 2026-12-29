package ru.prefixstudio;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.prefixstudio.command.PrefixCommand;
import ru.prefixstudio.listeners.ChatListener;
import ru.prefixstudio.listeners.MenuListener;
import ru.prefixstudio.listeners.PlayerConnectionListener;
import ru.prefixstudio.menu.MenuManager;

public final class PrefixStudioPlugin extends JavaPlugin {

  private Settings settings;
  private Messages messages;
  private PrefixStore store;
  private PrefixRenderer renderer;
  private InputManager inputManager;
  private MenuManager menuManager;
  private ChatFormatter chatFormatter;

  @Override
  public void onEnable() {
    saveDefaultConfig();
    settings = new Settings(this);
    messages = new Messages(this);
    reloadAll();

    renderer = new PrefixRenderer(settings);
    store = new PrefixStore(this);
    store.load();
    inputManager = new InputManager(this);
    menuManager = new MenuManager(this);
    chatFormatter = new ChatFormatter(this);

    PrefixCommand command = new PrefixCommand(this);
    if (getCommand("prefix") != null) {
      getCommand("prefix").setExecutor(command);
      getCommand("prefix").setTabCompleter(command);
    }

    getServer().getPluginManager().registerEvents(new ChatListener(this), this);
    getServer().getPluginManager().registerEvents(new MenuListener(this), this);
    getServer().getPluginManager().registerEvents(new PlayerConnectionListener(this), this);

    getLogger()
        .info(
            "PrefixStudio "
                + getPluginMeta().getVersion()
                + " включён — меню префиксов готово к работе.");
  }

  @Override
  public void onDisable() {
    if (store != null) {
      store.saveNow();
    }
    if (menuManager != null) {
      for (Player player : getServer().getOnlinePlayers()) {
        player.playerListName(null);
        player.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
      }
    }
    getLogger().info("PrefixStudio выключен.");
  }

  public void reloadAll() {
    reloadConfig();
    settings.load();
    messages.load();
    if (menuManager != null) {
      for (Player player : getServer().getOnlinePlayers()) {
        if (settings.isTablistEnabled()) {
          menuManager.applyTab(player);
        } else {
          player.playerListName(null);
        }
      }
      if (settings.isTablistEnabled() && settings.isTabHeaderFooterEnabled()) {
        menuManager.updateTabHeaderFooter();
      } else {
        menuManager.clearTabHeaderFooter();
      }
    }
  }

  public Settings getSettings() {
    return settings;
  }

  public Messages getMessages() {
    return messages;
  }

  public PrefixStore getStore() {
    return store;
  }

  public PrefixRenderer getRenderer() {
    return renderer;
  }

  public InputManager getInputManager() {
    return inputManager;
  }

  public MenuManager getMenuManager() {
    return menuManager;
  }

  public ChatFormatter getChatFormatter() {
    return chatFormatter;
  }
}
