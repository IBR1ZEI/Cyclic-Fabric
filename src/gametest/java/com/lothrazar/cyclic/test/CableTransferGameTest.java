package com.lothrazar.cyclic.test;

import com.lothrazar.cyclic.block.cable.CableBase;
import com.lothrazar.cyclic.block.cable.EnumConnectType;
import com.lothrazar.cyclic.block.cable.energy.TileCableEnergy;
import com.lothrazar.cyclic.block.tank.TileTank;
import com.lothrazar.cyclic.lib.fluids.FluidStack;
import com.lothrazar.cyclic.lib.fluids.FluidType;
import com.lothrazar.cyclic.lib.fluids.capability.IFluidHandler;
import com.lothrazar.cyclic.registry.BlockRegistry;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import team.reborn.energy.api.EnergyStorage;

/**
 * Moves energy and fluid from a source through a line of three cables into a sink. The sink is read the
 * way other mods see it, through the Team Reborn energy and Fabric fluid lookups.
 */
public class CableTransferGameTest {

  private static final BlockPos SOURCE = new BlockPos(1, 1, 1);
  private static final BlockPos SINK = new BlockPos(5, 1, 1);
  private static final int FIRST_CABLE_X = 2;
  private static final int LAST_CABLE_X = 4;

  @GameTest(maxTicks = 100)
  public void energy(GameTestHelper helper) {
    helper.setBlock(SOURCE, BlockRegistry.BATTERY_INFINITE.get());
    helper.setBlock(SINK, BlockRegistry.BATTERY.get());
    placeCables(helper, BlockRegistry.ENERGY_PIPE.get());
    assertConnections(helper);
    // a full cable flow's worth, so a single stray transfer does not pass
    long expected = TileCableEnergy.TRANSFER_RATE.get();
    helper.succeedWhen(() -> {
      long stored = energyAt(helper, SINK);
      helper.assertTrue(stored >= expected, "battery holds " + stored + " energy, expected at least " + expected);
    });
  }

  @GameTest(maxTicks = 100)
  public void fluid(GameTestHelper helper) {
    helper.setBlock(SOURCE, BlockRegistry.TANK.get());
    helper.setBlock(SINK, BlockRegistry.TANK.get());
    int buckets = 10;
    int amount = buckets * FluidType.BUCKET_VOLUME;
    TileTank source = helper.getBlockEntity(SOURCE, TileTank.class);
    int filled = source.tank.fill(new FluidStack(Fluids.WATER, amount), IFluidHandler.FluidAction.EXECUTE);
    helper.assertTrue(filled == amount, "source tank took " + filled + " of " + amount);
    placeCables(helper, BlockRegistry.FLUID_PIPE.get());
    assertConnections(helper);
    // what the wrench does: the cable next to the source switches that side to extract
    ServerLevel level = helper.getLevel();
    BlockPos first = helper.absolutePos(new BlockPos(FIRST_CABLE_X, 1, 1));
    level.setBlockAndUpdate(first, level.getBlockState(first).setValue(CableBase.WEST, EnumConnectType.CABLE));
    long expected = buckets * FluidConstants.BUCKET;
    helper.succeedWhen(() -> {
      long left = waterAt(helper, SOURCE);
      long arrived = waterAt(helper, SINK);
      helper.assertTrue(left == 0 && arrived == expected,
          "source tank has " + left + " droplets left, sink tank has " + arrived + " of " + expected);
    });
  }

  /** Places the cables from source to sink and runs what placing them by hand runs. */
  private static void placeCables(GameTestHelper helper, Block cable) {
    ServerLevel level = helper.getLevel();
    for (int x = FIRST_CABLE_X; x <= LAST_CABLE_X; x++) {
      BlockPos rel = new BlockPos(x, 1, 1);
      helper.setBlock(rel, cable);
      BlockPos pos = helper.absolutePos(rel);
      BlockState state = level.getBlockState(pos);
      cable.setPlacedBy(level, pos, state, null, new ItemStack(cable));
    }
  }

  /** Every cable connects west and east, and nowhere else. */
  private static void assertConnections(GameTestHelper helper) {
    for (int x = FIRST_CABLE_X; x <= LAST_CABLE_X; x++) {
      BlockPos rel = new BlockPos(x, 1, 1);
      BlockState state = helper.getBlockState(rel);
      for (Direction side : Direction.values()) {
        EnumConnectType want = side.getAxis() == Direction.Axis.X ? EnumConnectType.INVENTORY : EnumConnectType.NONE;
        EnumConnectType got = state.getValue(CableBase.FACING_TO_PROPERTY_MAP.get(side));
        helper.assertTrue(got == want, "cable at " + rel + " side " + side + " is " + got + ", expected " + want);
      }
    }
  }

  private static long energyAt(GameTestHelper helper, BlockPos rel) {
    EnergyStorage storage = EnergyStorage.SIDED.find(helper.getLevel(), helper.absolutePos(rel), Direction.WEST);
    helper.assertTrue(storage != null, "no energy storage at " + rel);
    return storage.getAmount();
  }

  private static long waterAt(GameTestHelper helper, BlockPos rel) {
    Storage<FluidVariant> storage = FluidStorage.SIDED.find(helper.getLevel(), helper.absolutePos(rel), Direction.WEST);
    helper.assertTrue(storage != null, "no fluid storage at " + rel);
    long total = 0;
    for (StorageView<FluidVariant> view : storage.nonEmptyViews()) {
      if (view.getResource().isOf(Fluids.WATER)) {
        total += view.getAmount();
      }
    }
    return total;
  }
}
