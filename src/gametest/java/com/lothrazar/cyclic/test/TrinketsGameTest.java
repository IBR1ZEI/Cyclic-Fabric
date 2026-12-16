package com.lothrazar.cyclic.test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.lothrazar.cyclic.compat.CompatConstants;
import com.lothrazar.cyclic.item.bauble.CharmBase;
import com.lothrazar.cyclic.registry.ItemRegistry;
import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketInventory;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketSlotUtils;
import eu.pb4.trinkets.api.TrinketsApi;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Trinkets is how Cyclic charms are worn on Fabric. Checks that every Cyclic item in a trinkets slot tag
 * fits that slot on a player (the slot has to be given to players in data/trinkets/entities), and that a
 * charm worn in a trinket slot works.
 */
public class TrinketsGameTest {

  private static final String MODID = "cyclic";
  /** Same id CharmBase gives the speed modifier. */
  private static final Identifier SPEED_MODIFIER = Identifier.fromNamespaceAndPath(MODID,
      CharmBase.ID_SPEED.toString().replace("-", "_").substring(0, 20));

  @GameTest
  public void taggedItemsFitTheirSlots(GameTestHelper helper) {
    ServerPlayer player = newPlayer(helper);
    try {
      TrinketAttachment attachment = TrinketsApi.getAttachment(player);
      helper.assertTrue(attachment != null, "player has no trinket attachment");
      List<String> errors = new ArrayList<>();
      int checked = 0;
      for (HolderSet.Named<Item> tag : BuiltInRegistries.ITEM.getTags().toList()) {
        if (!tag.key().location().getNamespace().equals("trinkets")) {
          continue;
        }
        String slot = tag.key().location().getPath();
        if (!slot.contains("/")) {
          continue; // trinkets:trinkets, any_ring and the like group other tags, they are not slots
        }
        List<Item> cyclicItems = tag.stream()
            .map(Holder::value)
            .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(MODID))
            .toList();
        if (cyclicItems.isEmpty()) {
          continue;
        }
        TrinketInventory inventory = inventory(attachment, slot);
        if (inventory == null) {
          errors.add("trinkets:" + slot + " tags " + cyclicItems.size() + " cyclic items, but players have no such slot");
          continue;
        }
        TrinketSlotAccess access = inventory.getOrCreateSlotAccess(0);
        for (Item item : cyclicItems) {
          checked++;
          if (!TrinketSlotUtils.mayPlace(access, new ItemStack(item))) {
            errors.add(BuiltInRegistries.ITEM.getKey(item) + " does not fit slot " + slot);
          }
        }
      }
      helper.assertTrue(checked > 0, "no cyclic items found in any trinkets tag");
      helper.assertTrue(errors.isEmpty(), errors.size() + " problems: " + String.join("; ", errors));
      helper.succeed();
    }
    finally {
      removePlayer(helper, player);
    }
  }

  @GameTest(maxTicks = 40)
  public void speedCharmWorksFromCharmSlot(GameTestHelper helper) {
    ServerPlayer player = newPlayer(helper);
    TrinketInventory inventory = inventory(TrinketsApi.getAttachment(player), "chest/charm");
    helper.assertTrue(inventory != null, "player has no chest/charm slot");
    TrinketSlotAccess slot = inventory.getOrCreateSlotAccess(0);
    AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
    helper.assertTrue(speed.getModifier(SPEED_MODIFIER) == null, "speed modifier present before the charm is worn");
    helper.assertTrue(slot.set(new ItemStack(ItemRegistry.CHARM_SPEED.get())), "charm slot refused charm_speed");
    helper.startSequence()
        .thenWaitUntil(() -> helper.assertTrue(speed.getModifier(SPEED_MODIFIER) != null,
            "speed modifier missing while charm_speed is worn in the charm slot"))
        .thenExecute(() -> slot.set(ItemStack.EMPTY))
        .thenWaitUntil(() -> helper.assertTrue(speed.getModifier(SPEED_MODIFIER) == null,
            "speed modifier still present after charm_speed was taken off"))
        .thenExecute(() -> removePlayer(helper, player))
        .thenSucceed();
  }

  private static ServerPlayer newPlayer(GameTestHelper helper) {
    helper.assertTrue(FabricLoader.getInstance().isModLoaded(CompatConstants.TRINKETS), "Trinkets is not loaded");
    return helper.makeMockServerPlayerInLevel();
  }

  private static void removePlayer(GameTestHelper helper, ServerPlayer player) {
    helper.getLevel().getServer().getPlayerList().remove(player);
  }

  /** "group/slot", as in Trinkets data paths. */
  private static TrinketInventory inventory(TrinketAttachment attachment, String slot) {
    String[] parts = slot.split("/", 2);
    if (parts.length != 2) {
      return null;
    }
    Map<String, TrinketInventory> group = attachment.getInventory().get(parts[0]);
    return group == null ? null : group.get(parts[1]);
  }
}
