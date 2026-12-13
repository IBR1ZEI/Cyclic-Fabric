package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.event.entity.player.CanContinueSleepingEvent;
import net.minecraft.world.entity.LivingEntity;

/** sleeping without a bed (sleeping mat): NeoForge fires CanContinueSleepingEvent from the bed check */
@Mixin(LivingEntity.class)
public abstract class LivingSleepMixin {

  @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;checkBedExists()Z"))
  private boolean cyclic$bedCheck(LivingEntity self, Operation<Boolean> original) {
    boolean vanilla = original.call(self);
    return NeoForge.EVENT_BUS.post(new CanContinueSleepingEvent(self, vanilla)).mayContinueSleeping();
  }
}
