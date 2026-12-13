package com.lothrazar.cyclic.lib.capabilities;

import com.lothrazar.cyclic.lib.capabilities.bridge.StorageFluidHandler;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandlerItem;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleVariantStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.ItemStack;

/**
 * Fluid handler over a Fabric item fluid storage, backed by a single slot context so the resulting container item (eg empty bucket) can be read back.
 */
public class ItemContextFluidHandler extends StorageFluidHandler implements IFluidHandlerItem {

  private final SlotContext slot;

  private ItemContextFluidHandler(Storage<FluidVariant> storage, SlotContext slot) {
    super(storage);
    this.slot = slot;
  }

  public static ItemContextFluidHandler of(ItemStack stack) {
    SlotContext slot = new SlotContext(stack.copy());
    ContainerItemContext ctx = ContainerItemContext.ofSingleSlot(slot);
    Storage<FluidVariant> st = ctx.find(FluidStorage.ITEM);
    if (st == null) {
      return null;
    }
    return new ItemContextFluidHandler(st, slot);
  }

  @Override
  public ItemStack getContainer() {
    return slot.getResource().toStack((int) slot.getAmount());
  }

  static class SlotContext extends SingleVariantStorage<ItemVariant> {

    SlotContext(ItemStack stack) {
      this.variant = ItemVariant.of(stack);
      this.amount = stack.getCount();
    }

    @Override
    protected ItemVariant getBlankVariant() {
      return ItemVariant.blank();
    }

    @Override
    protected long getCapacity(ItemVariant variant) {
      return 64;
    }

    @Override
    public long insert(ItemVariant insertedVariant, long maxAmount, TransactionContext transaction) {
      return super.insert(insertedVariant, maxAmount, transaction);
    }
  }
}
