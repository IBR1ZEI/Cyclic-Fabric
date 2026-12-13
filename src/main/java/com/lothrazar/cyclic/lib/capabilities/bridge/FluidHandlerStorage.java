package com.lothrazar.cyclic.lib.capabilities.bridge;

import java.util.ArrayList;
import java.util.List;
import com.lothrazar.cyclic.lib.fluids.FluidStack;
import com.lothrazar.cyclic.lib.fluids.FluidUnits;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandler;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandler.FluidAction;
import com.lothrazar.cyclic.lib.fluids.capability.templates.FluidTank;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;

/**
 * Exposes an {@link IFluidHandler} (millibuckets) as a Fabric fluid storage (droplets).
 */
public class FluidHandlerStorage extends CombinedSlottedStorage<FluidVariant, SingleSlotStorage<FluidVariant>> {

  public FluidHandlerStorage(IFluidHandler handler) {
    super(createTanks(handler));
  }

  private static List<SingleSlotStorage<FluidVariant>> createTanks(IFluidHandler handler) {
    List<SingleSlotStorage<FluidVariant>> list = new ArrayList<>();
    for (int i = 0; i < handler.getTanks(); i++) {
      list.add(new TankStorage(handler, i));
    }
    return list;
  }

  static class TankStorage extends SnapshotParticipant<FluidStack> implements SingleSlotStorage<FluidVariant> {

    private final IFluidHandler handler;
    private final int tank;

    TankStorage(IFluidHandler handler, int tank) {
      this.handler = handler;
      this.tank = tank;
    }

    private boolean snapshots() {
      return handler instanceof FluidTank && handler.getTanks() == 1;
    }

    @Override
    public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
      StoragePreconditions.notBlankNotNegative(resource, maxAmount);
      int mb = FluidUnits.toMb(maxAmount);
      if (mb <= 0) {
        return 0;
      }
      FluidStack stack = new FluidStack(resource.getFluid(), mb, resource.getComponentsPatch());
      int sim = handler.fill(stack, FluidAction.SIMULATE);
      if (sim <= 0) {
        return 0;
      }
      if (snapshots()) {
        updateSnapshots(transaction);
        int done = handler.fill(stack.copyWithAmount(sim), FluidAction.EXECUTE);
        return FluidUnits.toDroplets(done);
      }
      transaction.addOuterCloseCallback(result -> {
        if (result.wasCommitted()) {
          handler.fill(stack.copyWithAmount(sim), FluidAction.EXECUTE);
        }
      });
      return FluidUnits.toDroplets(sim);
    }

    @Override
    public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
      StoragePreconditions.notBlankNotNegative(resource, maxAmount);
      int mb = FluidUnits.toMb(maxAmount);
      FluidStack inTank = handler.getFluidInTank(tank);
      if (mb <= 0 || inTank.isEmpty() || inTank.getFluid() != resource.getFluid()) {
        return 0;
      }
      FluidStack req = new FluidStack(resource.getFluid(), mb, resource.getComponentsPatch());
      FluidStack sim = handler.drain(req, FluidAction.SIMULATE);
      if (sim.isEmpty()) {
        return 0;
      }
      if (snapshots()) {
        updateSnapshots(transaction);
        return FluidUnits.toDroplets(handler.drain(req.copyWithAmount(sim.getAmount()), FluidAction.EXECUTE).getAmount());
      }
      int amt = sim.getAmount();
      transaction.addOuterCloseCallback(result -> {
        if (result.wasCommitted()) {
          handler.drain(req.copyWithAmount(amt), FluidAction.EXECUTE);
        }
      });
      return FluidUnits.toDroplets(amt);
    }

    @Override
    public boolean isResourceBlank() {
      return handler.getFluidInTank(tank).isEmpty();
    }

    @Override
    public FluidVariant getResource() {
      return handler.getFluidInTank(tank).toVariant();
    }

    @Override
    public long getAmount() {
      return FluidUnits.toDroplets(handler.getFluidInTank(tank).getAmount());
    }

    @Override
    public long getCapacity() {
      return FluidUnits.toDroplets(handler.getTankCapacity(tank));
    }

    @Override
    protected FluidStack createSnapshot() {
      return handler.getFluidInTank(tank).copy();
    }

    @Override
    protected void readSnapshot(FluidStack snapshot) {
      ((FluidTank) handler).setFluid(snapshot);
    }
  }
}
