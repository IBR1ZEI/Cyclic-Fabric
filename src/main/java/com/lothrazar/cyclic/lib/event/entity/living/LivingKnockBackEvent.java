package com.lothrazar.cyclic.lib.event.entity.living;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.world.entity.LivingEntity;

public class LivingKnockBackEvent extends LivingEvent implements ICancellableEvent {

  protected float strength;
  protected double ratioX, ratioZ;
  protected final float originalStrength;
  protected final double originalRatioX, originalRatioZ;
  private boolean canceled;

  public LivingKnockBackEvent(LivingEntity target, float strength, double ratioX, double ratioZ) {
    super(target);
    this.strength = this.originalStrength = strength;
    this.ratioX = this.originalRatioX = ratioX;
    this.ratioZ = this.originalRatioZ = ratioZ;
  }

  public float getStrength() {
    return strength;
  }

  public double getRatioX() {
    return ratioX;
  }

  public double getRatioZ() {
    return ratioZ;
  }

  public float getOriginalStrength() {
    return originalStrength;
  }

  public double getOriginalRatioX() {
    return originalRatioX;
  }

  public double getOriginalRatioZ() {
    return originalRatioZ;
  }

  public void setStrength(float strength) {
    this.strength = strength;
  }

  public void setRatioX(double ratioX) {
    this.ratioX = ratioX;
  }

  public void setRatioZ(double ratioZ) {
    this.ratioZ = ratioZ;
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
