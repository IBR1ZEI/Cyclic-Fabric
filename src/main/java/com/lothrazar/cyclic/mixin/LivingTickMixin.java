package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.lothrazar.cyclic.event.PlayerAbilityEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Forge 1.20.1 LivingTickEvent position: start of LivingEntity.tick, which for players runs after Player.tick resets noPhysics, so spectral noclip sticks for the movement of this tick.
 */
@Mixin(LivingEntity.class)
public abstract class LivingTickMixin {

  @Inject(method = "tick", at = @At("HEAD"))
  private void cyclic$livingTick(CallbackInfo ci) {
    if ((Object) this instanceof Player player) {
      PlayerAbilityEvents.onLivingTick(player);
    }
  }
}
