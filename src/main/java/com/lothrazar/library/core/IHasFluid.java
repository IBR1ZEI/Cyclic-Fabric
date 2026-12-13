package com.lothrazar.library.core;

import com.lothrazar.cyclic.lib.fluids.FluidStack;

public interface IHasFluid {

  public FluidStack getFluid();

  public void setFluid(FluidStack fluid);
}
