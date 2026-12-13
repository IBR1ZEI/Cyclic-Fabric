package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.event.entity.player.PlayerXpEvent;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbPickupMixin {

  @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
  private void cyclic$pickupXp(Player player, CallbackInfo ci) {
    if (!player.level().isClientSide() && player.takeXpDelay == 0
        && NeoForge.EVENT_BUS.post(new PlayerXpEvent.PickupXp(player, (ExperienceOrb) (Object) this)).isCanceled()) {
      ci.cancel();
    }
  }
}
