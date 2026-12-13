package com.lothrazar.cyclic.lib.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Fired when damage is about to reduce health (Pre, after armor and enchantment reductions) and after it was applied (Post).
 */
public abstract class LivingDamageEvent extends LivingEvent {

  protected final DamageSource source;
  protected final float originalDamage;

  protected LivingDamageEvent(LivingEntity entity, DamageSource source, float damage) {
    super(entity);
    this.source = source;
    this.originalDamage = damage;
  }

  public DamageSource getSource() {
    return source;
  }

  public float getOriginalDamage() {
    return originalDamage;
  }

  public static class Pre extends LivingDamageEvent {

    private float newDamage;

    public Pre(LivingEntity entity, DamageSource source, float damage) {
      super(entity, source, damage);
      this.newDamage = damage;
    }

    public float getNewDamage() {
      return newDamage;
    }

    public void setNewDamage(float newDamage) {
      this.newDamage = newDamage;
    }
  }

  public static class Post extends LivingDamageEvent {

    public Post(LivingEntity entity, DamageSource source, float damage) {
      super(entity, source, damage);
    }

    public float getNewDamage() {
      return originalDamage;
    }
  }
}
