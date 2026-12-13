package com.lothrazar.cyclic.lib.event.entity.living;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** fired at the start of LivingEntity#hurtServer, cancel to ignore the damage */
public class LivingIncomingDamageEvent extends LivingEvent implements ICancellableEvent {

  private final DamageSource source;
  private final float originalAmount;
  private float amount;
  private boolean canceled;

  public LivingIncomingDamageEvent(LivingEntity entity, DamageSource source, float amount) {
    super(entity);
    this.source = source;
    this.amount = amount;
    this.originalAmount = amount;
  }

  public DamageSource getSource() {
    return source;
  }

  public float getAmount() {
    return amount;
  }

  public float getOriginalAmount() {
    return originalAmount;
  }

  public void setAmount(float amount) {
    this.amount = amount;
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
