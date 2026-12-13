package com.lothrazar.cyclic.lib.event.entity.player;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;

public abstract class PlayerXpEvent extends PlayerEvent {

  public PlayerXpEvent(Player player) {
    super(player);
  }

  public static class PickupXp extends PlayerXpEvent implements ICancellableEvent {

    private final ExperienceOrb orb;
    private boolean canceled;

    public PickupXp(Player player, ExperienceOrb orb) {
      super(player);
      this.orb = orb;
    }

    public ExperienceOrb getOrb() {
      return orb;
    }

    @Override
    public void setCanceled(boolean c) {
      canceled = c;
    }

    @Override
    public boolean isCanceled() {
      return canceled;
    }
  }
}
