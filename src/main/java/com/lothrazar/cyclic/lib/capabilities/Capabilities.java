package com.lothrazar.cyclic.lib.capabilities;

import com.lothrazar.cyclic.lib.energy.IEnergyStorage;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandler;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandlerItem;
import com.lothrazar.cyclic.lib.items.IItemHandler;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

/**
 * Internal api lookups for the classic slot based handlers. Everything registered here is also bridged to the standard Fabric transfer api (items, fluids) and Team Reborn Energy, see {@link CapabilityBridge}.
 */
public class Capabilities {

  private static Identifier id(String s) {
    return Identifier.fromNamespaceAndPath("cyclic", s);
  }

  public static class Item {

    public static final BlockApiLookup<IItemHandler, Direction> BLOCK = BlockApiLookup.get(id("item_handler"), IItemHandler.class, Direction.class);
    public static final ItemApiLookup<IItemHandler, Void> ITEM = ItemApiLookup.get(id("item_handler"), IItemHandler.class, Void.class);
  }

  public static class Fluid {

    public static final BlockApiLookup<IFluidHandler, Direction> BLOCK = BlockApiLookup.get(id("fluid_handler"), IFluidHandler.class, Direction.class);
    public static final ItemApiLookup<IFluidHandlerItem, Void> ITEM = ItemApiLookup.get(id("fluid_handler"), IFluidHandlerItem.class, Void.class);
  }

  public static class Energy {

    public static final BlockApiLookup<IEnergyStorage, Direction> BLOCK = BlockApiLookup.get(id("energy_storage"), IEnergyStorage.class, Direction.class);
    public static final ItemApiLookup<IEnergyStorage, Void> ITEM = ItemApiLookup.get(id("energy_storage"), IEnergyStorage.class, Void.class);
  }
}
