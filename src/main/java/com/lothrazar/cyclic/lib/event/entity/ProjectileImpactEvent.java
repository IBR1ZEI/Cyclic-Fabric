package com.lothrazar.cyclic.lib.event.entity;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;

public class ProjectileImpactEvent extends EntityEvent implements ICancellableEvent {

  private final HitResult ray;
  private final Projectile projectile;
  private boolean canceled;

  public ProjectileImpactEvent(Projectile projectile, HitResult ray) {
    super(projectile);
    this.ray = ray;
    this.projectile = projectile;
  }

  public HitResult getRayTraceResult() {
    return ray;
  }

  public Projectile getProjectile() {
    return projectile;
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
