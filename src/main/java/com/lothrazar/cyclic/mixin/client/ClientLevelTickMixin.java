package com.lothrazar.cyclic.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lothrazar.cyclic.lib.event.EntityTickHooks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

/** fires EntityTickEvent.Pre/Post around entity ticks (same places as NeoForge) */
@Mixin(ClientLevel.class)
public abstract class ClientLevelTickMixin {

  @WrapOperation(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
  private void cyclic$tick(Entity entity, Operation<Void> original) {
    EntityTickHooks.tick(entity, () -> original.call(entity));
  }

  @WrapOperation(method = "tickPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;rideTick()V"))
  private void cyclic$rideTick(Entity entity, Operation<Void> original) {
    EntityTickHooks.tick(entity, () -> original.call(entity));
  }
}
