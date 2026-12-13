package com.lothrazar.cyclic.lib.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Hook for accessory/bauble mods (replaces Curios on Forge). Optional integrations register a provider
 * that lists the stacks worn in accessory slots.
 */
public class AccessorySlots {

  public static final String ID = "curios";
  private static final List<Function<Player, List<ItemStack>>> PROVIDERS = new ArrayList<>();

  public static void registerProvider(Function<Player, List<ItemStack>> provider) {
    PROVIDERS.add(provider);
  }

  public static List<ItemStack> getWorn(Player player) {
    if (PROVIDERS.isEmpty()) {
      return List.of();
    }
    List<ItemStack> all = new ArrayList<>();
    for (Function<Player, List<ItemStack>> p : PROVIDERS) {
      try {
        all.addAll(p.apply(player));
      }
      catch (Exception e) {
        // integration failed, ignore
      }
    }
    return all;
  }
}
