package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.event.entity.player.CanContinueSleepingEvent;
import com.lothrazar.cyclic.lib.event.entity.player.CriticalHitEvent;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@Mixin(Player.class)
public abstract class PlayerEventsMixin {

  @Unique
  private float cyclic$critMultiplier = 1.5F;

  @WrapOperation(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;canCriticalAttack(Lnet/minecraft/world/entity/Entity;)Z"))
  private boolean cyclic$criticalHit(Player self, Entity target, Operation<Boolean> original) {
    boolean vanilla = original.call(self, target);
    CriticalHitEvent event = NeoForge.EVENT_BUS.post(new CriticalHitEvent(self, target, 1.5F, vanilla));
    cyclic$critMultiplier = event.getDamageMultiplier();
    return event.isCriticalHit();
  }

  @ModifyConstant(method = "attack", constant = @Constant(floatValue = 1.5F))
  private float cyclic$critMultiplier(float original) {
    return cyclic$critMultiplier;
  }

  @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/BedRule;canSleep(Lnet/minecraft/world/level/Level;)Z"))
  private boolean cyclic$continueSleeping(BedRule rule, Level level, Operation<Boolean> original) {
    boolean vanilla = original.call(rule, level);
    return NeoForge.EVENT_BUS.post(new CanContinueSleepingEvent((Player) (Object) this, vanilla)).mayContinueSleeping();
  }
}
