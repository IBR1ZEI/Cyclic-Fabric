package com.lothrazar.cyclic.compat.jei;

import java.util.List;
import com.lothrazar.cyclic.lib.fluids.FluidStack;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.helpers.IJeiHelpers;

/**
 * Cyclic fluid amounts are millibuckets; JEI on Fabric works in droplets.
 */
final class JeiFluids {

  static final int CAPACITY_MB = 4000;
  private static long perMb = 81;

  private JeiFluids() {}

  static void init(IJeiHelpers helpers) {
    perMb = Math.max(1, helpers.getPlatformFluidHelper().bucketVolume() / 1000);
  }

  static long toJei(int mb) {
    return mb * perMb;
  }

  static IRecipeSlotBuilder addFluids(IRecipeSlotBuilder slot, List<FluidStack> fluids) {
    for (FluidStack fs : fluids) {
      if (!fs.isEmpty()) {
        slot.add(fs.getFluid(), toJei(fs.getAmount()), fs.getComponentsPatch());
      }
    }
    return slot.setFluidRenderer(toJei(CAPACITY_MB), false, 16, 16);
  }
}
