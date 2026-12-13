package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.sugar.Local;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.event.level.ExplosionEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerExplosion;

@Mixin(ServerLevel.class)
public abstract class ServerLevelExplosionMixin {

  @Inject(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ServerExplosion;explode()I"), cancellable = true)
  private void cyclic$explosionStart(CallbackInfo ci, @Local ServerExplosion explosion) {
    if (NeoForge.EVENT_BUS.post(new ExplosionEvent.Start((ServerLevel) (Object) this, explosion)).isCanceled()) {
      ci.cancel();
    }
  }
}
