package com.lothrazar.cyclic.lib.event.entity;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.HitResult;

public class EntityTeleportEvent extends EntityEvent implements ICancellableEvent {

  protected double targetX, targetY, targetZ;
  private boolean canceled;

  public EntityTeleportEvent(Entity entity, double targetX, double targetY, double targetZ) {
    super(entity);
    this.targetX = targetX;
    this.targetY = targetY;
    this.targetZ = targetZ;
  }

  public double getTargetX() {
    return targetX;
  }

  public double getTargetY() {
    return targetY;
  }

  public double getTargetZ() {
    return targetZ;
  }

  @Override
  public void setCanceled(boolean c) {
    canceled = c;
  }

  @Override
  public boolean isCanceled() {
    return canceled;
  }

  public static class EnderPearl extends EntityTeleportEvent {

    private final ServerPlayer player;
    private final ThrownEnderpearl pearlEntity;
    private float attackDamage;
    private final HitResult hitResult;

    public EnderPearl(ServerPlayer entity, double targetX, double targetY, double targetZ, ThrownEnderpearl pearlEntity, float attackDamage, HitResult hitResult) {
      super(entity, targetX, targetY, targetZ);
      this.pearlEntity = pearlEntity;
      this.player = entity;
      this.attackDamage = attackDamage;
      this.hitResult = hitResult;
    }

    public ThrownEnderpearl getPearlEntity() {
      return pearlEntity;
    }

    public ServerPlayer getPlayer() {
      return player;
    }

    public HitResult getHitResult() {
      return hitResult;
    }

    public float getAttackDamage() {
      return attackDamage;
    }

    public void setAttackDamage(float attackDamage) {
      this.attackDamage = attackDamage;
    }
  }
}
