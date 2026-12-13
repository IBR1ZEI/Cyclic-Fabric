package com.lothrazar.cyclic.lib.event;

import com.lothrazar.cyclic.lib.event.tick.EntityTickEvent;
import net.minecraft.world.entity.Entity;

public class EntityTickHooks {

  public static void tick(Entity entity, Runnable tick) {
    if (NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(entity)).isCanceled()) {
      return;
    }
    tick.run();
    NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(entity));
  }
}
