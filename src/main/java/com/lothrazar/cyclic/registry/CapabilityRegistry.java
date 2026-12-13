package com.lothrazar.cyclic.registry;

import com.lothrazar.cyclic.block.TileBlockEntityCyclic;
import com.lothrazar.cyclic.block.battery.TileBattery;
import com.lothrazar.cyclic.block.batteryclay.TileClayBattery;
import com.lothrazar.cyclic.block.expcollect.TileExpPylon;
import com.lothrazar.cyclic.block.tank.TileTank;
import com.lothrazar.cyclic.block.tankcask.TileCask;
import com.lothrazar.cyclic.capabilities.item.ItemEnergyCap;
import com.lothrazar.cyclic.capabilities.item.ItemFluidCap;
import com.lothrazar.cyclic.config.ConfigRegistry;
import com.lothrazar.cyclic.item.WandHypnoItem;
import com.lothrazar.cyclic.item.crafting.CraftingBagCapability;
import com.lothrazar.cyclic.item.datacard.filter.FilterCardCapability;
import com.lothrazar.cyclic.item.enderbook.EnderBookCapability;
import com.lothrazar.cyclic.item.lunchbox.LunchboxCapability;
import com.lothrazar.cyclic.item.missile.WandMissileItem;
import com.lothrazar.cyclic.item.storagebag.StorageBagCapability;
import com.lothrazar.cyclic.lib.capabilities.CapabilityBridge;
import com.lothrazar.cyclic.lib.capabilities.ItemCapabilityRegistrar;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class CapabilityRegistry {

  @SuppressWarnings("unchecked")
  public static void register() {
    for (var holder : TileRegistry.TILES.getEntries()) {
      BlockEntityType<TileBlockEntityCyclic> type = (BlockEntityType<TileBlockEntityCyclic>) (Object) holder.get();
      CapabilityBridge.registerItem(type, (be, side) -> be instanceof TileBlockEntityCyclic c ? c.getItemHandler(side) : null);
      CapabilityBridge.registerFluid(type, (be, side) -> be instanceof TileBlockEntityCyclic c ? c.getFluidHandler(side) : null);
      CapabilityBridge.registerEnergy(type, (be, side) -> be instanceof TileBlockEntityCyclic c ? c.getEnergyHandler(side) : null);
    }
    ItemCapabilityRegistrar.registerItem(StorageBagCapability::new, ItemRegistry.STORAGE_BAG.get());
    ItemCapabilityRegistrar.registerItem(CraftingBagCapability::new, ItemRegistry.CRAFTING_BAG.get());
    ItemCapabilityRegistrar.registerItem(FilterCardCapability::new, ItemRegistry.FILTER_DATA.get());
    ItemCapabilityRegistrar.registerItem(LunchboxCapability::new, ItemRegistry.LUNCHBOX.get());
    ItemCapabilityRegistrar.registerItem(EnderBookCapability::new, ItemRegistry.ENDER_BOOK.get());
    // energy on block items: persists into CUSTOM_DATA so place/break round-trips work
    ItemCapabilityRegistrar.registerEnergy(stack -> new ItemEnergyCap(stack, TileBattery.MAX.get()), ItemRegistry.BATTERY.get());
    ItemCapabilityRegistrar.registerEnergy(stack -> new ItemEnergyCap(stack, TileClayBattery.MAX.get()), ItemRegistry.BATTERY_CLAY.get());
    // energy on handheld tools that consume RF per use
    ItemCapabilityRegistrar.registerEnergy(stack -> new ItemEnergyCap(stack, WandMissileItem.MAX.get()), ItemRegistry.SCEPTER_MISSILE.get());
    ItemCapabilityRegistrar.registerEnergy(stack -> new ItemEnergyCap(stack, WandHypnoItem.MAX.get()), ItemRegistry.SCEPTER_HYPNO.get());
    ItemCapabilityRegistrar.registerEnergy(stack -> new ItemEnergyCap(stack, ConfigRegistry.LaserItemEnergyMax.get()), ItemRegistry.LASER_CANNON.get());
    // fluid on block items
    ItemCapabilityRegistrar.registerFluid(stack -> new ItemFluidCap(stack, TileTank.CAPACITY), ItemRegistry.TANK.get());
    ItemCapabilityRegistrar.registerFluid(stack -> new ItemFluidCap(stack, TileCask.CAPACITY), ItemRegistry.CASK.get());
    ItemCapabilityRegistrar.registerFluid(stack -> new ItemFluidCap(stack, TileExpPylon.CAPACITY), ItemRegistry.EXPERIENCE_PYLON.get());
  }
}
