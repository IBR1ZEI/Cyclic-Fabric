package com.lothrazar.cyclic.lib.event.entity.living;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class LivingExperienceDropEvent extends LivingEvent implements ICancellableEvent {

  private final Player attackingPlayer;
  private final int originalExperiencePoints;
  private int droppedExperiencePoints;
  private boolean canceled;

  public LivingExperienceDropEvent(LivingEntity entity, Player attackingPlayer, int originalExperience) {
    super(entity);
    this.attackingPlayer = attackingPlayer;
    this.originalExperiencePoints = this.droppedExperiencePoints = originalExperience;
  }

  public int getDroppedExperience() {
    return droppedExperiencePoints;
  }

  public void setDroppedExperience(int droppedExperience) {
    this.droppedExperiencePoints = droppedExperience;
  }

  public Player getAttackingPlayer() {
    return attackingPlayer;
  }

  public int getOriginalExperience() {
    return originalExperiencePoints;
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
