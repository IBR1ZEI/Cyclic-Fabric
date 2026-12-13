package com.lothrazar.library.registry;

import com.lothrazar.library.item.BlockItemFlib;
import com.lothrazar.library.item.ItemFlib;
import net.fabricmc.fabric.api.registry.FuelValueEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

/** replaces the NeoForge IItemExtension#getBurnTime overrides of flib items */
public class FlibFuel {

  public static void init() {
    FuelValueEvents.BUILD.register((builder, context) -> {
      for (Item item : BuiltInRegistries.ITEM) {
        int burn = 0;
        if (item instanceof ItemFlib f) {
          burn = f.getBurnTime();
        }
        else if (item instanceof BlockItemFlib f) {
          burn = f.getBurnTime();
        }
        if (burn > 0) {
          builder.add(item, burn);
        }
      }
    });
  }
}
