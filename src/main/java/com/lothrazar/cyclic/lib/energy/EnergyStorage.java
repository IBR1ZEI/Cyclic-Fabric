package com.lothrazar.cyclic.lib.energy;

import com.lothrazar.cyclic.lib.util.ValueIOSerializable;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class EnergyStorage implements IEnergyStorage, ValueIOSerializable {

  protected int energy;
  protected int capacity;
  protected int maxReceive;
  protected int maxExtract;

  public EnergyStorage(int capacity) {
    this(capacity, capacity, capacity, 0);
  }

  public EnergyStorage(int capacity, int maxTransfer) {
    this(capacity, maxTransfer, maxTransfer, 0);
  }

  public EnergyStorage(int capacity, int maxReceive, int maxExtract) {
    this(capacity, maxReceive, maxExtract, 0);
  }

  public EnergyStorage(int capacity, int maxReceive, int maxExtract, int energy) {
    this.capacity = capacity;
    this.maxReceive = maxReceive;
    this.maxExtract = maxExtract;
    this.energy = Math.max(0, Math.min(capacity, energy));
  }

  @Override
  public int receiveEnergy(int toReceive, boolean simulate) {
    if (!canReceive() || toReceive <= 0) {
      return 0;
    }
    int energyReceived = Math.min(capacity - energy, Math.min(this.maxReceive, toReceive));
    if (!simulate) {
      energy += energyReceived;
    }
    return energyReceived;
  }

  @Override
  public int extractEnergy(int toExtract, boolean simulate) {
    if (!canExtract() || toExtract <= 0) {
      return 0;
    }
    int energyExtracted = Math.min(energy, Math.min(this.maxExtract, toExtract));
    if (!simulate) {
      energy -= energyExtracted;
    }
    return energyExtracted;
  }

  @Override
  public int getEnergyStored() {
    return energy;
  }

  @Override
  public int getMaxEnergyStored() {
    return capacity;
  }

  @Override
  public boolean canExtract() {
    return this.maxExtract > 0;
  }

  @Override
  public boolean canReceive() {
    return this.maxReceive > 0;
  }

  @Override
  public void serialize(ValueOutput output) {
    output.putInt("energy", this.getEnergyStored());
  }

  @Override
  public void deserialize(ValueInput input) {
    this.energy = input.getIntOr("energy", 0);
  }
}
