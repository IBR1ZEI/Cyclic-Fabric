package com.lothrazar.cyclic.lib.event.entity.living;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.world.entity.LivingEntity;

public class LivingChangeTargetEvent extends LivingEvent implements ICancellableEvent {

  private final LivingEntity originalTarget;
  private LivingEntity newTarget;
  private boolean canceled;

  public LivingChangeTargetEvent(LivingEntity entity, LivingEntity aboutToBeSetTarget) {
    super(entity);
    this.originalTarget = this.newTarget = aboutToBeSetTarget;
  }

  public LivingEntity getNewAboutToBeSetTarget() {
    return newTarget;
  }

  public void setNewAboutToBeSetTarget(LivingEntity t) {
    newTarget = t;
  }

  public LivingEntity getOriginalAboutToBeSetTarget() {
    return originalTarget;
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
