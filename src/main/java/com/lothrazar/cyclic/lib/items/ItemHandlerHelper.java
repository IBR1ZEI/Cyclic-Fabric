package com.lothrazar.cyclic.lib.items;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemHandlerHelper {

  public static ItemStack insertItem(IItemHandler dest, ItemStack stack, boolean simulate) {
    if (dest == null || stack.isEmpty()) {
      return stack;
    }
    for (int i = 0; i < dest.getSlots(); i++) {
      stack = dest.insertItem(i, stack, simulate);
      if (stack.isEmpty()) {
        return ItemStack.EMPTY;
      }
    }
    return stack;
  }

  public static ItemStack insertItemStacked(IItemHandler inventory, ItemStack stack, boolean simulate) {
    if (inventory == null || stack.isEmpty()) {
      return stack;
    }
    if (!stack.isStackable()) {
      return insertItem(inventory, stack, simulate);
    }
    int sizeInventory = inventory.getSlots();
    for (int i = 0; i < sizeInventory; i++) {
      ItemStack slot = inventory.getStackInSlot(i);
      if (ItemStack.isSameItemSameComponents(slot, stack)) {
        stack = inventory.insertItem(i, stack, simulate);
        if (stack.isEmpty()) {
          break;
        }
      }
    }
    if (!stack.isEmpty()) {
      for (int i = 0; i < sizeInventory; i++) {
        if (inventory.getStackInSlot(i).isEmpty()) {
          stack = inventory.insertItem(i, stack, simulate);
          if (stack.isEmpty()) {
            break;
          }
        }
      }
    }
    return stack;
  }

  public static ItemStack copyStackWithSize(ItemStack stack, int size) {
    if (size == 0) {
      return ItemStack.EMPTY;
    }
    return stack.copyWithCount(size);
  }

  public static boolean canItemStacksStack(ItemStack a, ItemStack b) {
    if (a.isEmpty() || b.isEmpty()) {
      return false;
    }
    return ItemStack.isSameItemSameComponents(a, b);
  }

  /** give to player inventory, or drop at their feet */
  public static void giveItemToPlayer(Player player, ItemStack stack) {
    if (stack.isEmpty()) {
      return;
    }
    if (!player.getInventory().add(stack)) {
      Level level = player.level();
      ItemEntity entityitem = new ItemEntity(level, player.getX(), player.getY() + 0.5, player.getZ(), stack);
      entityitem.setPickUpDelay(0);
      level.addFreshEntity(entityitem);
    }
  }
}
