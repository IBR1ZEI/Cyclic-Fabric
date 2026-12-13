package com.lothrazar.library.util;

import com.lothrazar.cyclic.lib.capabilities.CapabilityLookup;
import com.lothrazar.cyclic.lib.energy.IEnergyStorage;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandler;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandlerItem;
import com.lothrazar.cyclic.lib.items.IItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class CapabilityUtil {

  public static boolean isItem(Direction facing, Level level, BlockPos facingPos) {
    if (facing == null) {
      return false;
    }
    return item(level, facingPos, facing.getOpposite()) != null;
  }

  public static boolean isFluid(Direction facing, Level level, BlockPos facingPos) {
    if (facing == null) {
      return false;
    }
    return fluid(level, facingPos, facing.getOpposite()) != null;
  }

  public static boolean isEnergy(Direction facing, Level level, BlockPos facingPos) {
    if (facing == null) {
      return false;
    }
    return energy(level, facingPos, facing.getOpposite()) != null;
  }

  public static IEnergyStorage energy(ItemStack stack) {
    return CapabilityLookup.energy(stack);
  }

  public static IEnergyStorage energy(Level level, BlockPos pos) {
    return energy(level, pos, null);
  }

  public static int energyStored(Level level, BlockPos pos) {
    IEnergyStorage handler = energy(level, pos, null);
    return handler == null ? 0 : handler.getEnergyStored();
  }

  public static IEnergyStorage energy(Level level, BlockPos pos, Direction dir) {
    return CapabilityLookup.energy(level, pos, dir);
  }

  public static IFluidHandler fluid(Level level, BlockPos pos) {
    return fluid(level, pos, (Direction) null);
  }

  public static IFluidHandler fluid(Level level, BlockPos pos, BlockHitResult hit) {
    return fluid(level, pos, hit.getDirection());
  }

  public static IFluidHandlerItem fluid(ItemStack stack) {
    return CapabilityLookup.fluid(stack);
  }

  public static IFluidHandler fluid(Level level, BlockPos pos, Direction dir) {
    return CapabilityLookup.fluid(level, pos, dir);
  }

  public static IItemHandler item(Level level, BlockPos pos) {
    return item(level, pos, null);
  }

  public static IItemHandler item(Level level, BlockPos pos, Direction dir) {
    return CapabilityLookup.item(level, pos, dir);
  }

  public static IItemHandler item(ItemStack stack) {
    return CapabilityLookup.item(stack);
  }
}
