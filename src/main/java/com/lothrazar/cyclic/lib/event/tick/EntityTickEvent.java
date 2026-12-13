package com.lothrazar.cyclic.lib.event.tick;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import com.lothrazar.cyclic.lib.event.entity.EntityEvent;
import net.minecraft.world.entity.Entity;

public abstract class EntityTickEvent extends EntityEvent {

  protected EntityTickEvent(Entity entity) {
    super(entity);
  }

  public static class Pre extends EntityTickEvent implements ICancellableEvent {

    private boolean canceled;

    public Pre(Entity entity) {
      super(entity);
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

  public static class Post extends EntityTickEvent {

    public Post(Entity entity) {
      super(entity);
    }
  }
}
