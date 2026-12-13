package com.lothrazar.cyclic.block.batteryclay;

import com.lothrazar.cyclic.block.TileBlockEntityCyclic;
import com.lothrazar.cyclic.block.battery.EnumBatteryPercent;
import com.lothrazar.cyclic.registry.BlockRegistry;
import com.lothrazar.cyclic.registry.TileRegistry;
import com.lothrazar.library.cap.EnergyStorageWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.lothrazar.cyclic.lib.config.ModConfigSpec;
import com.lothrazar.cyclic.lib.energy.IEnergyStorage;

public class TileClayBattery extends TileBlockEntityCyclic implements MenuProvider {

  public static ModConfigSpec.IntValue MAX;
  EnergyStorageWrapper energy;

  public TileClayBattery(BlockPos pos, BlockState state) {
    super(TileRegistry.BATTERY_CLAY.get(), pos, state);
    energy = new EnergyStorageWrapper(MAX.get(), MAX.get() / 4);
  }

  @Override
  public IEnergyStorage getEnergyHandler(Direction side) {
    return energy;
  }

  @Override
  public Component getDisplayName() {
    return BlockRegistry.BATTERY_CLAY.get().getName();
  }

  @Override
  public AbstractContainerMenu createMenu(int i, Inventory playerInventory, Player playerEntity) {
    return new ContainerClayBattery(i, level, worldPosition, playerInventory, playerEntity);
  }

  public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, TileClayBattery e) {
    e.tick();
  }

  public void tick() {
    this.syncEnergy();
    if (this.isPowered()) {
      moveEnergy(Direction.DOWN, MAX.get() / 4);
    }
  }




  @Override
  public void loadAdditional(ValueInput input) {
    energy.deserialize(input.childOrEmpty(NBTENERGY));
    super.loadAdditional(input);
  }

  @Override
  public void saveAdditional(ValueOutput output) {
    energy.serialize(output.child(NBTENERGY));
    super.saveAdditional(output);
  }

  @Override
  public void setField(int field, int value) {
  }

  @Override
  public int getField(int field) {
    return 0;
  }
}
