package com.lothrazar.cyclic.util;

import java.util.List;
import com.lothrazar.cyclic.lib.compat.AccessorySlots;
import com.lothrazar.library.core.IHasClickToggle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.tuple.Triple;

public class CharmUtil {

  public static ItemStack getIfEnabled(Player player, Item match) {
    Triple<String, Integer, ItemStack> found = isCurioOrInventory(player, match);
    ItemStack stack = found == null ? ItemStack.EMPTY : found.getRight();
    if (stack.getItem() instanceof IHasClickToggle) {
      IHasClickToggle testMe = (IHasClickToggle) stack.getItem();
      if (testMe.isOn(stack) == false) {
        return ItemStack.EMPTY;
      }
    }
    return stack;
  }

  public static ItemStack getCurio(Player player, Item match) {
    for (ItemStack worn : AccessorySlots.getWorn(player)) {
      if (isMatching(worn, match)) {
        return worn;
      }
    }
    return ItemStack.EMPTY;
  }

  /**
   * First check curios. Then player inventory. Then left/right hands, not ender chest.
   */
  private static Triple<String, Integer, ItemStack> isCurioOrInventory(Player player, Item match) {
    Triple<String, Integer, ItemStack> stackFound = Triple.of("", -1, ItemStack.EMPTY);
    List<ItemStack> worn = AccessorySlots.getWorn(player);
    for (int i = 0; i < worn.size(); i++) {
      ItemStack found = worn.get(i);
      if (isMatching(found, match) && found.getItem() instanceof IHasClickToggle testMe && testMe.isOn(found)) {
        return Triple.of(AccessorySlots.ID, i, found);
      }
    }
    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
      ItemStack temp = player.getInventory().getItem(i);
      if (isMatching(temp, match)) {
        if (temp.getItem() instanceof IHasClickToggle) {
          IHasClickToggle testMe = (IHasClickToggle) temp.getItem();
          if (testMe.isOn(temp)) {
            return Triple.of("player", i, temp);
          }
        }
      }
    }
    if (isMatching(player.getOffhandItem(), match)) {
      return Triple.of("offhand", -1, player.getOffhandItem());
    }
    if (isMatching(player.getMainHandItem(), match)) {
      return Triple.of("hand", -1, player.getMainHandItem());
    }
    return stackFound;
  }

  public static boolean isMatching(ItemStack current, Item match) {
    return current.getItem() == match;
  }
}
