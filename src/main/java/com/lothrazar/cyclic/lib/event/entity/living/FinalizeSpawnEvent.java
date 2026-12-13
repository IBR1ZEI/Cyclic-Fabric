package com.lothrazar.cyclic.lib.event.entity.living;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;

public class FinalizeSpawnEvent extends LivingEvent implements ICancellableEvent {

  private final ServerLevelAccessor level;
  private final EntitySpawnReason spawnType;
  private boolean spawnCancelled;
  private boolean canceled;

  public FinalizeSpawnEvent(Mob entity, ServerLevelAccessor level, EntitySpawnReason spawnType) {
    super(entity);
    this.level = level;
    this.spawnType = spawnType;
  }

  @Override
  public Mob getEntity() {
    return (Mob) super.getEntity();
  }

  public ServerLevelAccessor getLevel() {
    return level;
  }

  public EntitySpawnReason getSpawnType() {
    return spawnType;
  }

  public void setSpawnCancelled(boolean cancel) {
    this.spawnCancelled = cancel;
  }

  public boolean isSpawnCancelled() {
    return spawnCancelled;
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
