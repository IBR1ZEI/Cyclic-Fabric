package com.lothrazar.cyclic.lib.event.entity.player;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class AttackEntityEvent extends PlayerEvent implements ICancellableEvent {

  private final Entity target;
  private boolean canceled;

  public AttackEntityEvent(Player player, Entity target) {
    super(player);
    this.target = target;
  }

  public Entity getTarget() {
    return target;
  }

  @Override
  public void setCanceled(boolean canceled) {
    this.canceled = canceled;
  }

  @Override
  public boolean isCanceled() {
    return canceled;
  }
}
