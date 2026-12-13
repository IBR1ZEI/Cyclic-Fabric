package com.lothrazar.cyclic.lib.fluids;

import java.util.Optional;
import com.lothrazar.cyclic.lib.capabilities.CapabilityLookup;
import com.lothrazar.cyclic.lib.capabilities.bridge.FluidHandlerStorage;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandler;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandlerItem;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class FluidUtil {

  public static Optional<IFluidHandlerItem> getFluidHandler(ItemStack stack) {
    return Optional.ofNullable(CapabilityLookup.fluid(stack));
  }

  public static Optional<FluidStack> getFluidContained(ItemStack stack) {
    IFluidHandlerItem h = CapabilityLookup.fluid(stack);
    if (h == null || h.getTanks() == 0) {
      return Optional.empty();
    }
    FluidStack f = h.getFluidInTank(0);
    return f.isEmpty() ? Optional.empty() : Optional.of(f.copy());
  }

  /** bucket style interaction between the held item of the player and the given handler */
  public static boolean interactWithFluidHandler(Player player, InteractionHand hand, IFluidHandler handler) {
    if (handler == null) {
      return false;
    }
    return FluidStorageUtil.interactWithFluidStorage(new FluidHandlerStorage(handler), player, hand);
  }
}
