package com.lothrazar.cyclic.lib.capabilities.bridge;

import com.lothrazar.cyclic.lib.fluids.FluidStack;
import com.lothrazar.cyclic.lib.fluids.FluidUnits;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandler;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

/**
 * Exposes a Fabric fluid storage (droplets) as an {@link IFluidHandler} (millibuckets).
 */
public class StorageFluidHandler implements IFluidHandler {

  protected final Storage<FluidVariant> storage;

  public StorageFluidHandler(Storage<FluidVariant> storage) {
    this.storage = storage;
  }

  public Storage<FluidVariant> getStorage() {
    return storage;
  }

  private StorageView<FluidVariant> view(int tank) {
    if (storage instanceof SlottedStorage<FluidVariant> slotted) {
      return tank >= 0 && tank < slotted.getSlotCount() ? slotted.getSlot(tank) : null;
    }
    int i = 0;
    for (StorageView<FluidVariant> v : storage) {
      if (i == tank) {
        return v;
      }
      i++;
    }
    return null;
  }

  @Override
  public int getTanks() {
    if (storage instanceof SlottedStorage<FluidVariant> slotted) {
      return slotted.getSlotCount();
    }
    int i = 0;
    for (@SuppressWarnings("unused")
    StorageView<FluidVariant> v : storage) {
      i++;
    }
    return Math.max(1, i);
  }

  @Override
  public FluidStack getFluidInTank(int tank) {
    StorageView<FluidVariant> v = view(tank);
    if (v == null || v.isResourceBlank()) {
      return FluidStack.EMPTY;
    }
    return FluidStack.of(v.getResource(), v.getAmount());
  }

  @Override
  public int getTankCapacity(int tank) {
    StorageView<FluidVariant> v = view(tank);
    return v == null ? 0 : FluidUnits.toMb(v.getCapacity());
  }

  @Override
  public boolean isFluidValid(int tank, FluidStack stack) {
    return storage.supportsInsertion();
  }

  @Override
  public int fill(FluidStack resource, FluidAction action) {
    if (resource.isEmpty()) {
      return 0;
    }
    FluidVariant variant = resource.toVariant();
    long amount;
    try (Transaction tx = TransactionHelper.open()) {
      amount = storage.insert(variant, FluidUnits.toDroplets(resource.getAmount()), tx);
    }
    // round down to whole millibuckets so nothing is lost in conversion
    int mb = FluidUnits.toMb(amount);
    if (mb <= 0) {
      return 0;
    }
    if (action.execute()) {
      try (Transaction tx = TransactionHelper.open()) {
        long done = storage.insert(variant, FluidUnits.toDroplets(mb), tx);
        tx.commit();
        return FluidUnits.toMb(done);
      }
    }
    return mb;
  }

  @Override
  public FluidStack drain(FluidStack resource, FluidAction action) {
    if (resource.isEmpty()) {
      return FluidStack.EMPTY;
    }
    return drainVariant(resource.toVariant(), resource.getAmount(), action);
  }

  @Override
  public FluidStack drain(int maxDrain, FluidAction action) {
    for (StorageView<FluidVariant> v : storage.nonEmptyViews()) {
      FluidStack res = drainVariant(v.getResource(), maxDrain, action);
      if (!res.isEmpty()) {
        return res;
      }
    }
    return FluidStack.EMPTY;
  }

  private FluidStack drainVariant(FluidVariant variant, int maxMb, FluidAction action) {
    long amount;
    try (Transaction tx = TransactionHelper.open()) {
      amount = storage.extract(variant, FluidUnits.toDroplets(maxMb), tx);
    }
    int mb = FluidUnits.toMb(amount);
    if (mb <= 0) {
      return FluidStack.EMPTY;
    }
    if (action.execute()) {
      try (Transaction tx = TransactionHelper.open()) {
        long done = storage.extract(variant, FluidUnits.toDroplets(mb), tx);
        tx.commit();
        return FluidStack.of(variant, done);
      }
    }
    return FluidStack.of(variant, FluidUnits.toDroplets(mb));
  }
}
