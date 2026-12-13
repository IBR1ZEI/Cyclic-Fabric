package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.lothrazar.cyclic.lib.event.SpawnHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

@Mixin(ServerLevel.class)
public abstract class ServerLevelAddEntityMixin {

  @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
  private void cyclic$cancelledSpawn(Entity entity, CallbackInfoReturnable<Boolean> cir) {
    if (SpawnHooks.isSpawnCancelled(entity)) {
      cir.setReturnValue(false);
    }
  }
}
