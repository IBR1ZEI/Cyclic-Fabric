package com.lothrazar.cyclic.lib.util;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Lets blocks keep farmland hydrated inside an area (checked from FarmlandBlockMixin).
 */
public class FarmlandWaterManager {

  private static final Map<LevelReader, Set<AABBTicket>> TICKETS = new WeakHashMap<>();

  public static synchronized AABBTicket addAABBTicket(Level level, AABB box) {
    AABBTicket t = new AABBTicket(level, box);
    return t;
  }

  public static synchronized boolean hasBlockWaterTicket(LevelReader level, BlockPos pos) {
    Set<AABBTicket> set = TICKETS.get(level);
    if (set == null || set.isEmpty()) {
      return false;
    }
    Vec3 center = Vec3.atCenterOf(pos);
    for (AABBTicket t : set) {
      if (t.box.contains(center)) {
        return true;
      }
    }
    return false;
  }

  public static class AABBTicket {

    private final Level level;
    public final AABB box;

    AABBTicket(Level level, AABB box) {
      this.level = level;
      this.box = box;
    }

    public void validate() {
      synchronized (FarmlandWaterManager.class) {
        TICKETS.computeIfAbsent(level, l -> ConcurrentHashMap.newKeySet()).add(this);
      }
    }

    public void invalidate() {
      synchronized (FarmlandWaterManager.class) {
        Set<AABBTicket> set = TICKETS.get(level);
        if (set != null) {
          set.remove(this);
        }
      }
    }
  }
}
