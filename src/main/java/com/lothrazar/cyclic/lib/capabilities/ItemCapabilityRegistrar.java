package com.lothrazar.cyclic.lib.capabilities;

import java.util.function.Function;
import com.lothrazar.cyclic.lib.energy.IEnergyStorage;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandlerItem;
import com.lothrazar.cyclic.lib.items.IItemHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** item stack handlers, visible through {@link CapabilityLookup} */
public class ItemCapabilityRegistrar {

  public static void registerItem(Function<ItemStack, IItemHandler> provider, ItemLike... items) {
    Capabilities.Item.ITEM.registerForItems((stack, v) -> provider.apply(stack), items);
  }

  public static void registerFluid(Function<ItemStack, IFluidHandlerItem> provider, ItemLike... items) {
    Capabilities.Fluid.ITEM.registerForItems((stack, v) -> provider.apply(stack), items);
  }

  public static void registerEnergy(Function<ItemStack, IEnergyStorage> provider, ItemLike... items) {
    Capabilities.Energy.ITEM.registerForItems((stack, v) -> provider.apply(stack), items);
  }
}
