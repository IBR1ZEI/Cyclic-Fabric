package com.lothrazar.cyclic.lib.capabilities;

import java.util.function.BiFunction;
import com.lothrazar.cyclic.lib.capabilities.bridge.EnergyBridge;
import com.lothrazar.cyclic.lib.capabilities.bridge.FluidHandlerStorage;
import com.lothrazar.cyclic.lib.capabilities.bridge.ItemHandlerStorage;
import com.lothrazar.cyclic.lib.energy.IEnergyStorage;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandler;
import com.lothrazar.cyclic.lib.items.IItemHandler;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import team.reborn.energy.api.EnergyStorage;

/**
 * Registers block entity handlers in cyclic's lookups and exposes them to other Fabric mods.
 */
public class CapabilityBridge {

  public static <T extends BlockEntity> void registerItem(BlockEntityType<T> type, BiFunction<T, Direction, IItemHandler> provider) {
    Capabilities.Item.BLOCK.registerForBlockEntity(provider, type);
    ItemStorage.SIDED.registerForBlockEntity((be, side) -> {
      IItemHandler h = provider.apply(be, side);
      return h == null ? null : new ItemHandlerStorage(h);
    }, type);
  }

  public static <T extends BlockEntity> void registerFluid(BlockEntityType<T> type, BiFunction<T, Direction, IFluidHandler> provider) {
    Capabilities.Fluid.BLOCK.registerForBlockEntity(provider, type);
    FluidStorage.SIDED.registerForBlockEntity((be, side) -> {
      IFluidHandler h = provider.apply(be, side);
      return h == null ? null : new FluidHandlerStorage(h);
    }, type);
  }

  public static <T extends BlockEntity> void registerEnergy(BlockEntityType<T> type, BiFunction<T, Direction, IEnergyStorage> provider) {
    Capabilities.Energy.BLOCK.registerForBlockEntity(provider, type);
    EnergyStorage.SIDED.registerForBlockEntity((be, side) -> {
      IEnergyStorage h = provider.apply(be, side);
      return h == null ? null : EnergyBridge.toTeamReborn(h);
    }, type);
  }
}
