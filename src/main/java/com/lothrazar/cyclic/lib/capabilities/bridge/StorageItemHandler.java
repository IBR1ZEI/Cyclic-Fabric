package com.lothrazar.cyclic.lib.capabilities.bridge;

import java.util.ArrayList;
import java.util.List;
import com.lothrazar.cyclic.lib.items.IItemHandler;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.world.item.ItemStack;

/**
 * Exposes a Fabric item storage (vanilla containers, other mods) as an {@link IItemHandler}.
 */
public class StorageItemHandler implements IItemHandler {

  private final Storage<ItemVariant> storage;

  public StorageItemHandler(Storage<ItemVariant> storage) {
    this.storage = storage;
  }

  public Storage<ItemVariant> getStorage() {
    return storage;
  }

  private StorageView<ItemVariant> view(int slot) {
    if (storage instanceof SlottedStorage<ItemVariant> slotted) {
      return slot >= 0 && slot < slotted.getSlotCount() ? slotted.getSlot(slot) : null;
    }
    int i = 0;
    for (StorageView<ItemVariant> v : storage) {
      if (i == slot) {
        return v;
      }
      i++;
    }
    return null;
  }

  @Override
  public int getSlots() {
    if (storage instanceof SlottedStorage<ItemVariant> slotted) {
      return slotted.getSlotCount();
    }
    int i = 0;
    for (@SuppressWarnings("unused")
    StorageView<ItemVariant> v : storage) {
      i++;
    }
    // allow inserting into non-slotted storages through one extra virtual slot
    return i + 1;
  }

  @Override
  public ItemStack getStackInSlot(int slot) {
    StorageView<ItemVariant> v = view(slot);
    if (v == null || v.isResourceBlank()) {
      return ItemStack.EMPTY;
    }
    return v.getResource().toStack((int) Math.min(v.getAmount(), Integer.MAX_VALUE));
  }

  @Override
  public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
    if (stack.isEmpty() || !storage.supportsInsertion()) {
      return stack;
    }
    ItemVariant variant = ItemVariant.of(stack);
    try (Transaction tx = TransactionHelper.open()) {
      long inserted;
      if (storage instanceof SlottedStorage<ItemVariant> slotted && slot >= 0 && slot < slotted.getSlotCount()) {
        inserted = slotted.getSlot(slot).insert(variant, stack.getCount(), tx);
      }
      else {
        inserted = storage.insert(variant, stack.getCount(), tx);
      }
      if (!simulate) {
        tx.commit();
      }
      if (inserted <= 0) {
        return stack;
      }
      return stack.copyWithCount(stack.getCount() - (int) inserted);
    }
  }

  @Override
  public ItemStack extractItem(int slot, int amount, boolean simulate) {
    StorageView<ItemVariant> v = view(slot);
    if (v == null || v.isResourceBlank() || amount <= 0) {
      return ItemStack.EMPTY;
    }
    ItemVariant variant = v.getResource();
    try (Transaction tx = TransactionHelper.open()) {
      long extracted = v.extract(variant, amount, tx);
      if (!simulate) {
        tx.commit();
      }
      return extracted <= 0 ? ItemStack.EMPTY : variant.toStack((int) extracted);
    }
  }

  @Override
  public int getSlotLimit(int slot) {
    StorageView<ItemVariant> v = view(slot);
    return v == null ? 64 : (int) Math.min(v.getCapacity(), Integer.MAX_VALUE);
  }

  @Override
  public boolean isItemValid(int slot, ItemStack stack) {
    return storage.supportsInsertion();
  }

  public static List<ItemStack> contents(Storage<ItemVariant> storage) {
    List<ItemStack> list = new ArrayList<>();
    for (StorageView<ItemVariant> v : storage) {
      if (!v.isResourceBlank()) {
        list.add(v.getResource().toStack((int) v.getAmount()));
      }
    }
    return list;
  }
}
