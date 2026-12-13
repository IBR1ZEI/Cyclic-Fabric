package com.lothrazar.library.cap;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import com.lothrazar.cyclic.lib.items.ItemStackHandler;

public class ItemStackHandlerEx extends ItemStackHandler {

  public ItemStackHandlerEx(int size) {
    super(size);
  }

  public List<ItemStack> getStacks() {
    List<ItemStack> result = new ArrayList<>();
    for (int slot = 0; slot < this.getSlots(); slot++) {
      ItemStack stack = this.getStackInSlot(slot);
      result.add(stack);
    }
    return result;
  }
}
