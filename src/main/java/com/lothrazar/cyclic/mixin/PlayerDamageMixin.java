package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.sugar.Local;
import com.lothrazar.cyclic.lib.event.LivingHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;

/** Player overrides actuallyHurt, so LivingDamageEvent needs its own hooks here */
@Mixin(Player.class)
public abstract class PlayerDamageMixin {

  @ModifyVariable(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setAbsorptionAmount(F)V", ordinal = 0, shift = At.Shift.AFTER), argsOnly = true)
  private float cyclic$damagePre(float dmg, ServerLevel level, DamageSource source) {
    return LivingHooks.damagePre((Player) (Object) this, source, dmg);
  }

  @Inject(method = "actuallyHurt", at = @At("TAIL"))
  private void cyclic$damagePost(ServerLevel level, DamageSource source, float ignored, CallbackInfo ci, @Local(argsOnly = true) float dmg) {
    Player self = (Player) (Object) this;
    if (!self.isInvulnerableTo(level, source)) {
      LivingHooks.damagePost(self, source, dmg);
    }
  }
}
