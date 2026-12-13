package com.lothrazar.cyclic.lib.capabilities.bridge;

import java.util.ArrayList;
import java.util.List;
import com.lothrazar.cyclic.lib.items.IItemHandler;
import com.lothrazar.cyclic.lib.items.IItemHandlerModifiable;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;

/**
 * Exposes an {@link IItemHandler} as a Fabric item storage. Modifiable handlers get full transaction support through slot snapshots; others only commit at the end of the outer transaction.
 */
public class ItemHandlerStorage extends CombinedSlottedStorage<ItemVariant, SingleSlotStorage<ItemVariant>> {

  public ItemHandlerStorage(IItemHandler handler) {
    super(createSlots(handler));
  }

  private static List<SingleSlotStorage<ItemVariant>> createSlots(IItemHandler handler) {
    List<SingleSlotStorage<ItemVariant>> list = new ArrayList<>();
    for (int i = 0; i < handler.getSlots(); i++) {
      list.add(new SlotStorage(handler, i));
    }
    return list;
  }

  static class SlotStorage extends SnapshotParticipant<ItemStack> implements SingleSlotStorage<ItemVariant> {

    private final IItemHandler handler;
    private final int slot;

    SlotStorage(IItemHandler handler, int slot) {
      this.handler = handler;
      this.slot = slot;
    }

    @Override
    public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
      StoragePreconditions.notBlankNotNegative(resource, maxAmount);
      int amount = (int) Math.min(maxAmount, resource.getItem().getDefaultMaxStackSize() * 64L);
      ItemStack toInsert = resource.toStack(amount);
      if (handler instanceof IItemHandlerModifiable) {
        ItemStack sim = handler.insertItem(slot, toInsert.copy(), true);
        int inserted = amount - sim.getCount();
        if (inserted <= 0) {
          return 0;
        }
        updateSnapshots(transaction);
        ItemStack rem = handler.insertItem(slot, resource.toStack(inserted), false);
        return inserted - rem.getCount();
      }
      ItemStack sim = handler.insertItem(slot, toInsert, true);
      int inserted = amount - sim.getCount();
      if (inserted > 0) {
        transaction.addOuterCloseCallback(result -> {
          if (result.wasCommitted()) {
            handler.insertItem(slot, resource.toStack(inserted), false);
          }
        });
      }
      return inserted;
    }

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction) {
      StoragePreconditions.notBlankNotNegative(resource, maxAmount);
      ItemStack current = handler.getStackInSlot(slot);
      if (current.isEmpty() || !resource.matches(current)) {
        return 0;
      }
      int amount = (int) Math.min(maxAmount, Integer.MAX_VALUE);
      ItemStack sim = handler.extractItem(slot, amount, true);
      if (sim.isEmpty() || !resource.matches(sim)) {
        return 0;
      }
      int extracted = sim.getCount();
      if (handler instanceof IItemHandlerModifiable) {
        updateSnapshots(transaction);
        return handler.extractItem(slot, extracted, false).getCount();
      }
      transaction.addOuterCloseCallback(result -> {
        if (result.wasCommitted()) {
          handler.extractItem(slot, extracted, false);
        }
      });
      return extracted;
    }

    @Override
    public boolean isResourceBlank() {
      return handler.getStackInSlot(slot).isEmpty();
    }

    @Override
    public ItemVariant getResource() {
      return ItemVariant.of(handler.getStackInSlot(slot));
    }

    @Override
    public long getAmount() {
      return handler.getStackInSlot(slot).getCount();
    }

    @Override
    public long getCapacity() {
      ItemStack st = handler.getStackInSlot(slot);
      return st.isEmpty() ? handler.getSlotLimit(slot) : Math.min(handler.getSlotLimit(slot), st.getMaxStackSize());
    }

    @Override
    protected ItemStack createSnapshot() {
      return handler.getStackInSlot(slot).copy();
    }

    @Override
    protected void readSnapshot(ItemStack snapshot) {
      ((IItemHandlerModifiable) handler).setStackInSlot(slot, snapshot);
    }
  }
}
