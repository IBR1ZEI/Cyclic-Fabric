package com.lothrazar.cyclic.lib.items;

import net.minecraft.world.item.ItemStack;

/**
 * Slot based item inventory abstraction (same contract as the classic Forge/NeoForge IItemHandler).
 */
public interface IItemHandler {

  int getSlots();

  ItemStack getStackInSlot(int slot);

  ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

  ItemStack extractItem(int slot, int amount, boolean simulate);

  int getSlotLimit(int slot);

  boolean isItemValid(int slot, ItemStack stack);
}
