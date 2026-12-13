package com.lothrazar.cyclic.lib.event.level;

import com.lothrazar.cyclic.lib.event.Event;
import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;

public abstract class ExplosionEvent extends Event {

  private final Level level;
  private final ServerExplosion explosion;

  public ExplosionEvent(Level level, ServerExplosion explosion) {
    this.level = level;
    this.explosion = explosion;
  }

  public Level getLevel() {
    return level;
  }

  public ServerExplosion getExplosion() {
    return explosion;
  }

  public static class Start extends ExplosionEvent implements ICancellableEvent {

    private boolean canceled;

    public Start(Level level, ServerExplosion explosion) {
      super(level, explosion);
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
}
