package com.lothrazar.cyclic.lib.energy;

public interface IEnergyStorage {

  int receiveEnergy(int toReceive, boolean simulate);

  int extractEnergy(int toExtract, boolean simulate);

  int getEnergyStored();

  int getMaxEnergyStored();

  boolean canExtract();

  boolean canReceive();
}
