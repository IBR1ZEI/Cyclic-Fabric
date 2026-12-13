package com.lothrazar.cyclic.lib.event.entity.player;

import com.lothrazar.cyclic.lib.event.Event;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

public abstract class ItemEntityPickupEvent extends Event {

  private final Player player;
  private final ItemEntity item;

  public ItemEntityPickupEvent(Player player, ItemEntity item) {
    this.player = player;
    this.item = item;
  }

  public Player getPlayer() {
    return player;
  }

  public ItemEntity getItemEntity() {
    return item;
  }

  public static class Pre extends ItemEntityPickupEvent {

    private TriState canPickup = TriState.DEFAULT;

    public Pre(Player player, ItemEntity item) {
      super(player, item);
    }

    public void setCanPickup(TriState state) {
      this.canPickup = state;
    }

    public TriState canPickup() {
      return canPickup;
    }
  }
}
