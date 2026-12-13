package com.lothrazar.cyclic.lib.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public class EventHooks {

  /** can this player harvest drops from this block with the current tool */
  public static boolean doPlayerHarvestCheck(Player player, BlockState state, BlockGetter level, BlockPos pos) {
    return !state.requiresCorrectToolForDrops() || player.hasCorrectToolForDrops(state);
  }

  /** Forge onFinalizeSpawn: the event fires from Mob#finalizeSpawn (MobSpawnMixin); null when the spawn was cancelled */
  public static net.minecraft.world.entity.SpawnGroupData finalizeMobSpawn(net.minecraft.world.entity.Mob mob, net.minecraft.world.level.ServerLevelAccessor level,
      net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason, net.minecraft.world.entity.SpawnGroupData spawnData) {
    net.minecraft.world.entity.SpawnGroupData result = mob.finalizeSpawn(level, difficulty, reason, spawnData);
    if (SpawnHooks.isSpawnCancelled(mob)) {
      return null;
    }
    return result == null ? new net.minecraft.world.entity.AgeableMob.AgeableMobGroupData(false) : result;
  }
}
