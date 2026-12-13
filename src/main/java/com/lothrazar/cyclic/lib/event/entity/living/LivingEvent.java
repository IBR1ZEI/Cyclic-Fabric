package com.lothrazar.cyclic.lib.event.entity.living;

import com.lothrazar.cyclic.lib.event.entity.EntityEvent;
import net.minecraft.world.entity.LivingEntity;

public abstract class LivingEvent extends EntityEvent {

  private final LivingEntity livingEntity;

  public LivingEvent(LivingEntity entity) {
    super(entity);
    livingEntity = entity;
  }

  @Override
  public LivingEntity getEntity() {
    return livingEntity;
  }

  public static class LivingJumpEvent extends LivingEvent {

    public LivingJumpEvent(LivingEntity e) {
      super(e);
    }
  }

  public static class LivingVisibilityEvent extends LivingEvent {

    private double visibilityModifier;
    private final net.minecraft.world.entity.Entity lookingEntity;

    public LivingVisibilityEvent(LivingEntity livingEntity, net.minecraft.world.entity.Entity lookingEntity, double originalMultiplier) {
      super(livingEntity);
      this.visibilityModifier = originalMultiplier;
      this.lookingEntity = lookingEntity;
    }

    public void modifyVisibility(double mod) {
      visibilityModifier *= mod;
    }

    public double getVisibilityModifier() {
      return visibilityModifier;
    }

    public net.minecraft.world.entity.Entity getLookingEntity() {
      return lookingEntity;
    }
  }
}
