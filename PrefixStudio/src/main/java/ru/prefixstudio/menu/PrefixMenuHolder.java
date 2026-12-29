package ru.prefixstudio.menu;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class PrefixMenuHolder implements InventoryHolder {

  public enum View {
    MAIN,
    COLOR,
    GRADIENT,
    FONT,
    STYLE,
    HELP
  }

  private final View view;
  private Inventory inventory;

  public PrefixMenuHolder(View view) {
    this.view = view;
  }

  public View getView() {
    return view;
  }

  public void setInventory(Inventory inventory) {
    this.inventory = inventory;
  }

  @Override
  public Inventory getInventory() {
    return inventory;
  }
}
