package com.lothrazar.cyclic.lib.event;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import com.lothrazar.cyclic.lib.event.entity.living.FinalizeSpawnEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;

/** FinalizeSpawnEvent support: fired from Mob#finalizeSpawn, cancelled spawns are refused by ServerLevel#addEntity */
public class SpawnHooks {

  private static final Set<Entity> CANCELLED = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

  /** @return true if finalizeSpawn itself should be skipped */
  public static boolean onFinalizeSpawn(Mob mob, ServerLevelAccessor level, EntitySpawnReason reason) {
    FinalizeSpawnEvent event = NeoForge.EVENT_BUS.post(new FinalizeSpawnEvent(mob, level, reason));
    if (event.isSpawnCancelled()) {
      CANCELLED.add(mob);
    }
    return event.isCanceled();
  }

  public static boolean isSpawnCancelled(Entity entity) {
    return CANCELLED.remove(entity);
  }
}
