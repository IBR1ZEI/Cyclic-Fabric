package com.lothrazar.cyclic.lib.capabilities;

import com.lothrazar.cyclic.lib.capabilities.bridge.EnergyBridge;
import com.lothrazar.cyclic.lib.capabilities.bridge.StorageFluidHandler;
import com.lothrazar.cyclic.lib.capabilities.bridge.StorageItemHandler;
import com.lothrazar.cyclic.lib.energy.IEnergyStorage;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandler;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandlerItem;
import com.lothrazar.cyclic.lib.items.IItemHandler;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import team.reborn.energy.api.EnergyStorage;

/**
 * Finds handlers in the world: cyclic's own lookups first, then the Fabric transfer api / Team Reborn energy.
 */
public class CapabilityLookup {

  public static IItemHandler item(Level level, BlockPos pos, Direction side) {
    if (level == null || pos == null) {
      return null;
    }
    IItemHandler h = Capabilities.Item.BLOCK.find(level, pos, side);
    if (h != null) {
      return h;
    }
    Storage<ItemVariant> st = ItemStorage.SIDED.find(level, pos, side);
    return st == null ? null : new StorageItemHandler(st);
  }

  public static IFluidHandler fluid(Level level, BlockPos pos, Direction side) {
    if (level == null || pos == null) {
      return null;
    }
    IFluidHandler h = Capabilities.Fluid.BLOCK.find(level, pos, side);
    if (h != null) {
      return h;
    }
    Storage<FluidVariant> st = FluidStorage.SIDED.find(level, pos, side);
    return st == null ? null : new StorageFluidHandler(st);
  }

  public static IEnergyStorage energy(Level level, BlockPos pos, Direction side) {
    if (level == null || pos == null) {
      return null;
    }
    IEnergyStorage h = Capabilities.Energy.BLOCK.find(level, pos, side);
    if (h != null) {
      return h;
    }
    EnergyStorage st = EnergyStorage.SIDED.find(level, pos, side);
    return st == null ? null : EnergyBridge.fromTeamReborn(st);
  }

  public static IItemHandler item(ItemStack stack) {
    if (stack == null || stack.isEmpty()) {
      return null;
    }
    return Capabilities.Item.ITEM.find(stack, null);
  }

  public static IEnergyStorage energy(ItemStack stack) {
    if (stack == null || stack.isEmpty()) {
      return null;
    }
    IEnergyStorage h = Capabilities.Energy.ITEM.find(stack, null);
    if (h != null) {
      return h;
    }
    EnergyStorage st = EnergyStorage.ITEM.find(stack, ContainerItemContext.withConstant(stack));
    return st == null ? null : EnergyBridge.fromTeamReborn(st);
  }

  /**
   * Fluid handler for an item stack. For foreign containers (vanilla buckets etc) the result works on a private copy: read {@link IFluidHandlerItem#getContainer()} afterwards for the resulting item
   */
  public static IFluidHandlerItem fluid(ItemStack stack) {
    if (stack == null || stack.isEmpty()) {
      return null;
    }
    IFluidHandlerItem h = Capabilities.Fluid.ITEM.find(stack, null);
    if (h != null) {
      return h;
    }
    return ItemContextFluidHandler.of(stack);
  }
}
