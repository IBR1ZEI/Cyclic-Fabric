package com.lothrazar.cyclic.lib.energy;

/** energy storages that can be set directly, used to roll back aborted transactions */
public interface ISettableEnergy {

  void setEnergy(int energy);
}
