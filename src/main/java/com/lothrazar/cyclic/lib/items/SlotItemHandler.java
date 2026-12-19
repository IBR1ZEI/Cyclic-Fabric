package com.lothrazar.cyclic.lib.items;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Menu slot backed by an {@link IItemHandler}.
 */
public class SlotItemHandler extends Slot {

  private static final Container EMPTY_INVENTORY = new SimpleContainer(0);
  private final IItemHandler itemHandler;
  private final int slotIndex;

  public SlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
    this(itemHandler, index, xPosition, yPosition, Slot.Section.CONTAINER);
  }

  /** 26.4: the section groups slots for keyboard navigation and narration */
  public SlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition, Slot.Section section) {
    super(EMPTY_INVENTORY, index, xPosition, yPosition, section);
    this.itemHandler = itemHandler;
    this.slotIndex = index;
  }

  @Override
  public boolean mayPlace(ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    return itemHandler.isItemValid(slotIndex, stack);
  }

  @Override
  public ItemStack getItem() {
    return this.getItemHandler().getStackInSlot(slotIndex);
  }

  @Override
  public void set(ItemStack stack) {
    if (this.getItemHandler() instanceof IItemHandlerModifiable m) {
      m.setStackInSlot(slotIndex, stack);
    }
    this.setChanged();
  }

  @Override
  public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
    set(newStack);
  }

  public void initialize(ItemStack stack) {
    set(stack);
  }

  @Override
  public void onQuickCraft(ItemStack oldStackIn, ItemStack newStackIn) {}

  @Override
  public int getMaxStackSize() {
    return this.itemHandler.getSlotLimit(this.slotIndex);
  }

  @Override
  public int getMaxStackSize(ItemStack stack) {
    ItemStack maxAdd = stack.copy();
    int maxInput = stack.getMaxStackSize();
    maxAdd.setCount(maxInput);
    IItemHandler handler = this.getItemHandler();
    ItemStack currentStack = handler.getStackInSlot(slotIndex);
    if (handler instanceof IItemHandlerModifiable handlerModifiable) {
      handlerModifiable.setStackInSlot(slotIndex, ItemStack.EMPTY);
      ItemStack remainder = handlerModifiable.insertItem(slotIndex, maxAdd, true);
      handlerModifiable.setStackInSlot(slotIndex, currentStack);
      return maxInput - remainder.getCount();
    }
    else {
      ItemStack remainder = handler.insertItem(slotIndex, maxAdd, true);
      int current = currentStack.getCount();
      int added = maxInput - remainder.getCount();
      return current + added;
    }
  }

  @Override
  public boolean mayPickup(Player playerIn) {
    return !this.getItemHandler().extractItem(slotIndex, 1, true).isEmpty();
  }

  @Override
  public ItemStack remove(int amount) {
    return this.getItemHandler().extractItem(slotIndex, amount, false);
  }

  public IItemHandler getItemHandler() {
    return itemHandler;
  }
}
