package com.lothrazar.cyclic.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.lothrazar.cyclic.lib.client.event.sound.PlaySoundEvent;
import com.lothrazar.cyclic.lib.event.NeoForge;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {

  @Unique
  private static final ThreadLocal<Boolean> CYCLIC_REENTRY = ThreadLocal.withInitial(() -> false);

  @Inject(method = "play", at = @At("HEAD"), cancellable = true)
  private void cyclic$onPlay(SoundInstance instance, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
    if (CYCLIC_REENTRY.get()) {
      return;
    }
    SoundEngine self = (SoundEngine) (Object) this;
    PlaySoundEvent event = NeoForge.EVENT_BUS.post(new PlaySoundEvent(self, instance));
    SoundInstance result = event.getSound();
    if (result == null) {
      cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
    }
    else if (result != instance) {
      CYCLIC_REENTRY.set(true);
      try {
        cir.setReturnValue(self.play(result));
      }
      finally {
        CYCLIC_REENTRY.set(false);
      }
    }
  }
}
