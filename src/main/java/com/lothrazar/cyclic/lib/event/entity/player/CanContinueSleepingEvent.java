package com.lothrazar.cyclic.lib.event.entity.player;

import com.lothrazar.cyclic.lib.event.entity.living.LivingEvent;
import net.minecraft.world.entity.LivingEntity;

public class CanContinueSleepingEvent extends LivingEvent {

  private boolean mayContinue;

  public CanContinueSleepingEvent(LivingEntity entity, boolean mayContinue) {
    super(entity);
    this.mayContinue = mayContinue;
  }

  public boolean mayContinueSleeping() {
    return mayContinue;
  }

  public void setContinueSleeping(boolean sleeping) {
    this.mayContinue = sleeping;
  }
}
