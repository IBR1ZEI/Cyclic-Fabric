package com.lothrazar.cyclic.lib.capabilities.bridge;

import com.lothrazar.cyclic.lib.energy.IEnergyStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import team.reborn.energy.api.EnergyStorage;

/**
 * Bridges between {@link IEnergyStorage} and Team Reborn {@link EnergyStorage}.
 */
public class EnergyBridge {

  public static EnergyStorage toTeamReborn(IEnergyStorage handler) {
    return new ToTr(handler);
  }

  public static IEnergyStorage fromTeamReborn(EnergyStorage storage) {
    return new FromTr(storage);
  }

  /** TR storage wrapping our handler. Changes are applied directly and reverted if the transaction is aborted */
  static class ToTr extends SnapshotParticipant<Integer> implements EnergyStorage {

    final IEnergyStorage handler;

    ToTr(IEnergyStorage handler) {
      this.handler = handler;
    }

    @Override
    public boolean supportsInsertion() {
      return handler.canReceive();
    }

    @Override
    public boolean supportsExtraction() {
      return handler.canExtract();
    }

    @Override
    public long insert(long maxAmount, TransactionContext transaction) {
      int amt = (int) Math.min(maxAmount, Integer.MAX_VALUE);
      int sim = handler.receiveEnergy(amt, true);
      if (sim <= 0) {
        return 0;
      }
      updateSnapshots(transaction);
      return handler.receiveEnergy(sim, false);
    }

    @Override
    public long extract(long maxAmount, TransactionContext transaction) {
      int amt = (int) Math.min(maxAmount, Integer.MAX_VALUE);
      int sim = handler.extractEnergy(amt, true);
      if (sim <= 0) {
        return 0;
      }
      updateSnapshots(transaction);
      return handler.extractEnergy(sim, false);
    }

    @Override
    public long getAmount() {
      return handler.getEnergyStored();
    }

    @Override
    public long getCapacity() {
      return handler.getMaxEnergyStored();
    }

    @Override
    protected Integer createSnapshot() {
      return handler.getEnergyStored();
    }

    @Override
    protected void readSnapshot(Integer snapshot) {
      if (handler instanceof com.lothrazar.cyclic.lib.energy.ISettableEnergy s) {
        s.setEnergy(snapshot);
      }
      else {
        int diff = handler.getEnergyStored() - snapshot;
        if (diff > 0) {
          handler.extractEnergy(diff, false);
        }
        else if (diff < 0) {
          handler.receiveEnergy(-diff, false);
        }
      }
    }
  }

  static class FromTr implements IEnergyStorage {

    final EnergyStorage storage;

    FromTr(EnergyStorage storage) {
      this.storage = storage;
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
      if (!storage.supportsInsertion() || toReceive <= 0) {
        return 0;
      }
      try (Transaction tx = TransactionHelper.open()) {
        long done = storage.insert(toReceive, tx);
        if (!simulate) {
          tx.commit();
        }
        return (int) done;
      }
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
      if (!storage.supportsExtraction() || toExtract <= 0) {
        return 0;
      }
      try (Transaction tx = TransactionHelper.open()) {
        long done = storage.extract(toExtract, tx);
        if (!simulate) {
          tx.commit();
        }
        return (int) done;
      }
    }

    @Override
    public int getEnergyStored() {
      return (int) Math.min(Integer.MAX_VALUE, storage.getAmount());
    }

    @Override
    public int getMaxEnergyStored() {
      return (int) Math.min(Integer.MAX_VALUE, storage.getCapacity());
    }

    @Override
    public boolean canExtract() {
      return storage.supportsExtraction();
    }

    @Override
    public boolean canReceive() {
      return storage.supportsInsertion();
    }
  }
}
