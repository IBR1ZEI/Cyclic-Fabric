package com.lothrazar.cyclic.lib.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public class LivingShieldBlockEvent extends LivingEvent {

  private final DamageSource source;
  private final float originalBlocked;
  private float blockedDamage;
  private final boolean originalBlock;
  private boolean blocked;
  private boolean shieldTakesDamage = true;

  public LivingShieldBlockEvent(LivingEntity blocker, DamageSource source, float blockedDamage, boolean originalBlockedState) {
    super(blocker);
    this.source = source;
    this.originalBlocked = this.blockedDamage = blockedDamage;
    this.originalBlock = this.blocked = originalBlockedState;
  }

  public DamageSource getDamageSource() {
    return source;
  }

  public float getOriginalBlockedDamage() {
    return originalBlocked;
  }

  public float getBlockedDamage() {
    return blockedDamage;
  }

  public void setBlockedDamage(float blocked) {
    this.blockedDamage = blocked;
  }

  public boolean getOriginalBlock() {
    return originalBlock;
  }

  public boolean getBlocked() {
    return blocked;
  }

  public void setBlocked(boolean isBlocked) {
    this.blocked = isBlocked;
  }

  public boolean shieldTakesDamage() {
    return shieldTakesDamage;
  }

  public void setShieldTakesDamage(boolean shieldTakesDamage) {
    this.shieldTakesDamage = shieldTakesDamage;
  }
}
