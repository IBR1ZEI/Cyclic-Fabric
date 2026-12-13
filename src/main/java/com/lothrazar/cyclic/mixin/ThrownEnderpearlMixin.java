package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import com.llamalad7.mixinextras.sugar.Local;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.event.entity.EntityTeleportEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.HitResult;

@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlMixin {

  @ModifyArg(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"), index = 2)
  private float cyclic$pearlDamage(float damage, @Local(argsOnly = true) HitResult hit, @Local(ordinal = 1) ServerPlayer newOwner) {
    ThrownEnderpearl pearl = (ThrownEnderpearl) (Object) this;
    EntityTeleportEvent.EnderPearl event = NeoForge.EVENT_BUS.post(new EntityTeleportEvent.EnderPearl(newOwner, newOwner.getX(), newOwner.getY(), newOwner.getZ(), pearl, damage, hit));
    return event.getAttackDamage();
  }
}
