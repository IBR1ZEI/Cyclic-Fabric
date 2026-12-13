package com.lothrazar.cyclic.lib.fluids;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;

/** Conversion between millibuckets (used internally) and Fabric droplets */
public class FluidUnits {

  public static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000L;

  public static long toDroplets(int mb) {
    return mb * DROPLETS_PER_MB;
  }

  public static int toMb(long droplets) {
    long mb = droplets / DROPLETS_PER_MB;
    return mb > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) mb;
  }
}
