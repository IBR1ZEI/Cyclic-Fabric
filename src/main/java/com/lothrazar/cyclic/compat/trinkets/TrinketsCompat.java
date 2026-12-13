package com.lothrazar.cyclic.compat.trinkets;

import java.util.ArrayList;
import java.util.List;
import com.lothrazar.cyclic.lib.compat.AccessorySlots;
import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketsApi;
import net.minecraft.world.item.ItemStack;

/**
 * Trinkets replaces Curios from 1.20.1: charms worn in trinket slots count as equipped (see CharmUtil). Slots and item tags live in data/trinkets. Only loaded when Trinkets is installed.
 */
public final class TrinketsCompat {

  private TrinketsCompat() {}

  public static void init() {
    AccessorySlots.registerProvider(player -> {
      TrinketAttachment attachment = TrinketsApi.getAttachment(player);
      if (attachment == null) {
        return List.of();
      }
      List<ItemStack> worn = new ArrayList<>();
      attachment.forEach((slot, stack) -> {
        if (!stack.isEmpty()) {
          worn.add(stack);
        }
      });
      return worn;
    });
  }
}
