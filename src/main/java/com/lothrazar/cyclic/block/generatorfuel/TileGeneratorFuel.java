package com.lothrazar.cyclic.block.generatorfuel;

import com.lothrazar.cyclic.block.TileBlockEntityCyclic;
import com.lothrazar.cyclic.block.battery.TileBattery;
import com.lothrazar.cyclic.registry.BlockRegistry;
import com.lothrazar.cyclic.registry.TileRegistry;
import com.lothrazar.library.cap.EnergyStorageWrapper;
import com.lothrazar.library.cap.ItemStackHandlerWrapper;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;
import com.lothrazar.cyclic.lib.config.ModConfigSpec;
import com.lothrazar.cyclic.lib.energy.IEnergyStorage;
import com.lothrazar.cyclic.lib.items.IItemHandler;
import com.lothrazar.cyclic.lib.items.ItemStackHandler;

public class TileGeneratorFuel extends TileBlockEntityCyclic implements MenuProvider, WorldlyContainer {

  static enum Fields {
    TIMER, REDSTONE, BURNMAX, FLOWING;
  }

  static final int MAX = TileBattery.MENERGY * 10;
  public static ModConfigSpec.IntValue RF_PER_TICK;
  EnergyStorageWrapper energy = new EnergyStorageWrapper(MAX, MAX);
  ItemStackHandler inputSlots = new ItemStackHandler(1) {

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      // 26.3: FuelValues is gone; furnace fuel is the COOKING_FUEL component (AbstractFurnaceMenu#isFuel)
      return stack.has(DataComponents.COOKING_FUEL);
    }
  };
  ItemStackHandler outputSlots = new ItemStackHandler(0);
  private ItemStackHandlerWrapper inventory = new ItemStackHandlerWrapper(inputSlots, outputSlots);
  final int factor = 1;
  private int burnTimeMax = 0; //only non zero if processing
  private int burnTime = 0; //how much of current fuel is left

  public TileGeneratorFuel(BlockPos pos, BlockState state) {
    super(TileRegistry.GENERATOR_FUEL.get(), pos, state);
    this.needsRedstone = 0;
  }

  public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, TileGeneratorFuel e) {
    e.tick();
  }

  public void tick() {
    this.syncEnergy();
    if (this.flowing == 1) {
      this.exportEnergyAllSides();
    }
    if (this.requiresRedstone() && !this.isPowered()) {
      setLitProperty(false);
      return;
    }
    if (this.burnTime == 0) {
      setLitProperty(false);
    }
    if (level.isClientSide()) {
      return;
    }
    //are we EMPTY
    if (this.burnTime == 0) {
      tryConsumeFuel();
    }
    if (this.burnTime > 0 && this.energy.getEnergyStored() + RF_PER_TICK.get() <= this.energy.getMaxEnergyStored()) {
      this.burnTime--;
      //we have room in the tank, burn one tck and fill up
      boolean burnt = energy.receiveEnergy(RF_PER_TICK.get(), false) > 0;
      setLitProperty(burnt);
    }
  }

  private void tryConsumeFuel() {
    this.burnTimeMax = 0;
    //pull in new fuel
    ItemStack stack = inputSlots.getStackInSlot(0);
    final int factor = 1;
    int burnTimeTicks = factor * getBurnDuration(stack);
    if (burnTimeTicks > 0) {
      // BURN IT
      this.burnTimeMax = burnTimeTicks;
      this.burnTime = this.burnTimeMax;
      net.minecraft.world.item.ItemStackTemplate remainderTemplate = stack.getItem().getCraftingRemainder(stack);
      if (stack.getCount() == 1 && remainderTemplate != null) {
        inputSlots.setStackInSlot(0, remainderTemplate.create());
      }
      else {
        stack.shrink(1);
      }
      updateComparatorOutputLevel();
    }
  }

  /** The furnace burn time of the stack, resolved like AbstractFurnaceBlockEntity#getBurnDuration. */
  private int getBurnDuration(ItemStack stack) {
    if (!(level instanceof ServerLevel serverLevel)) {
      return 0;
    }
    LootContext context = new LootContext.Builder(new LootParams.Builder(serverLevel)
        .withParameter(LootContextParams.BLOCK_STATE, this.getBlockState())
        .withParameter(LootContextParams.BLOCK_ENTITY, this)
        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.worldPosition))
        .withParameter(LootContextParams.CONTAINER, this)
        .create(LootContextParamSets.CONTAINER_PROCESS))
        .create(Optional.empty());
    return ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
  }

  @Override
  public Component getDisplayName() {
    return BlockRegistry.GENERATOR_FUEL.get().getName();
  }

  @Override
  public AbstractContainerMenu createMenu(int i, Inventory playerInventory, Player playerEntity) {
    return new ContainerGeneratorFuel(i, level, worldPosition, playerInventory, playerEntity);
  }

  @Override
  public void loadAdditional(ValueInput input) {
    energy.deserialize(input.childOrEmpty(NBTENERGY));
    inventory.deserialize(input.childOrEmpty(NBTINV));
    super.loadAdditional(input);
  }

  @Override
  public void saveAdditional(ValueOutput output) {
    energy.serialize(output.child(NBTENERGY));
    inventory.serialize(output.child(NBTINV));
    super.saveAdditional(output);
  }

  @Override
  public int getField(int id) {
    switch (Fields.values()[id]) {
      case REDSTONE:
        return this.needsRedstone;
      case TIMER:
        return this.burnTime;
      case BURNMAX:
        return this.burnTimeMax;
      case FLOWING:
        return this.flowing;
      default:
        break;
    }
    return 0;
  }

  @Override
  public void setField(int field, int value) {
    switch (Fields.values()[field]) {
      case REDSTONE:
        this.needsRedstone = value % 2;
        break;
      case TIMER:
        this.burnTime = value;
        break;
      case BURNMAX:
        this.burnTimeMax = value;
        break;
      case FLOWING:
        this.flowing = value;
        break;
    }
  }

  public int getEnergyMax() {
    return TileGeneratorFuel.MAX;
  }

  @Override
  public IItemHandler getItemHandler(Direction side) {
    return inventory;
  }

  @Override
  public IEnergyStorage getEnergyHandler(Direction side) {
    return energy;
  }

  @Override
  public int[] getSlotsForFace(Direction direction) {
    return inventory.getSlotsForFace(direction);
  }

  @Override
  public boolean canPlaceItemThroughFace(int i, ItemStack itemStack, Direction direction) {
    return inventory.canPlaceItemThroughFace(i, itemStack, direction);
  }

  @Override
  public boolean canTakeItemThroughFace(int i, ItemStack itemStack, Direction direction) {
    return inventory.canTakeItemThroughFace(i, itemStack, direction);
  }
}
