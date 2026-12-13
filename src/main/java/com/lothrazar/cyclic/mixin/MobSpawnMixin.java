package com.lothrazar.cyclic.mixin;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.lothrazar.cyclic.lib.event.SpawnHooks;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;

@Mixin(Mob.class)
public abstract class MobSpawnMixin {

  @Inject(method = "finalizeSpawn", at = @At("HEAD"), cancellable = true)
  private void cyclic$finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData groupData,
      CallbackInfoReturnable<SpawnGroupData> cir) {
    if (SpawnHooks.onFinalizeSpawn((Mob) (Object) this, level, reason)) {
      cir.setReturnValue(groupData);
    }
  }
}
