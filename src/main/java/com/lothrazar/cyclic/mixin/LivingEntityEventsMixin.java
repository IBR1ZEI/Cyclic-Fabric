package com.lothrazar.cyclic.mixin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.lothrazar.cyclic.lib.event.LivingHooks;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.event.entity.living.LivingEntityUseItemEvent;
import com.lothrazar.cyclic.lib.event.entity.living.LivingEvent;
import com.lothrazar.cyclic.lib.event.entity.living.LivingExperienceDropEvent;
import com.lothrazar.cyclic.lib.event.entity.living.LivingIncomingDamageEvent;
import com.lothrazar.cyclic.lib.event.entity.living.LivingKnockBackEvent;
import com.lothrazar.cyclic.lib.event.entity.living.LivingShieldBlockEvent;
import com.lothrazar.cyclic.lib.event.entity.living.MobEffectEvent;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** fires the NeoForge living entity events used by cyclic */
@Mixin(LivingEntity.class)
public abstract class LivingEntityEventsMixin {

  @Shadow
  protected ItemStack useItem;
  @Shadow
  protected int useItemRemaining;
  @Shadow
  @Final
  private Map<Holder<MobEffect>, MobEffectInstance> activeEffects;

  @Shadow
  protected abstract void onEffectsRemoved(Collection<MobEffectInstance> effects);

  @Shadow
  public abstract boolean isInvulnerableTo(ServerLevel level, DamageSource source);

  @Shadow
  public abstract @Nullable Player getLastHurtByPlayer();

  private LivingEntity cyclic$self() {
    return (LivingEntity) (Object) this;
  }

  // ---- damage ----
  @WrapMethod(method = "hurtServer")
  private boolean cyclic$incomingDamage(ServerLevel level, DamageSource source, float damage, Operation<Boolean> original) {
    LivingIncomingDamageEvent event = NeoForge.EVENT_BUS.post(new LivingIncomingDamageEvent(cyclic$self(), source, damage));
    if (event.isCanceled()) {
      return false;
    }
    return original.call(level, source, event.getAmount());
  }

  @ModifyVariable(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setAbsorptionAmount(F)V", ordinal = 0, shift = At.Shift.AFTER), argsOnly = true)
  private float cyclic$damagePre(float dmg, ServerLevel level, DamageSource source) {
    return LivingHooks.damagePre(cyclic$self(), source, dmg);
  }

  @Inject(method = "actuallyHurt", at = @At("TAIL"))
  private void cyclic$damagePost(ServerLevel level, DamageSource source, float ignored, CallbackInfo ci, @Local(argsOnly = true) float dmg) {
    if (!isInvulnerableTo(level, source)) {
      LivingHooks.damagePost(cyclic$self(), source, dmg);
    }
  }

  // 26.4: ordinal 0 only asks if a hit without damage (a snowball) is blocked; the event never covered those hits
  @WrapOperation(method = "applyItemBlocking", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/BlocksAttacks;resolveBlockedDamage(Lnet/minecraft/world/damagesource/DamageSource;FD)Ljava/util/Optional;", ordinal = 1))
  private Optional<Float> cyclic$shieldBlock(net.minecraft.world.item.component.BlocksAttacks blocks, DamageSource source, float damage, double angle, Operation<Optional<Float>> original) {
    float blocked = original.call(blocks, source, damage, angle).orElse(0F);
    LivingShieldBlockEvent event = NeoForge.EVENT_BUS.post(new LivingShieldBlockEvent(cyclic$self(), source, blocked, blocked > 0));
    cyclic$shieldTakesDamage = event.getBlocked() && event.shieldTakesDamage();
    return event.getBlocked() && event.getBlockedDamage() > 0 ? Optional.of(event.getBlockedDamage()) : Optional.empty();
  }

  @Unique
  private boolean cyclic$shieldTakesDamage = true;

  @WrapOperation(method = "applyItemBlocking", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/BlocksAttacks;hurtBlockingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;F)V"))
  private void cyclic$shieldDamage(net.minecraft.world.item.component.BlocksAttacks blocks, Level level, ItemStack stack, LivingEntity entity, net.minecraft.world.InteractionHand hand, float dmg, Operation<Void> original) {
    if (cyclic$shieldTakesDamage) {
      original.call(blocks, level, stack, entity, hand, dmg);
    }
    cyclic$shieldTakesDamage = true;
  }

  // 26.2: knockback(power, xd, zd) became knockback(power, xd, zd, source, damage, comesFromEffect); the 5-arg overload
  // forwards to it, so wrapping this one still covers every knockback.
  @WrapMethod(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V")
  private void cyclic$knockback(double power, double xd, double zd, DamageSource source, float damage, boolean comesFromEffect, Operation<Void> original) {
    LivingKnockBackEvent event = NeoForge.EVENT_BUS.post(new LivingKnockBackEvent(cyclic$self(), (float) power, xd, zd));
    if (!event.isCanceled()) {
      original.call((double) event.getStrength(), event.getRatioX(), event.getRatioZ(), source, damage, comesFromEffect);
    }
  }

  // ---- experience ----
  @WrapOperation(method = "dropExperience", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"))
  private void cyclic$xpDrop(ServerLevel level, Vec3 pos, int amount, Operation<Void> original) {
    LivingExperienceDropEvent event = NeoForge.EVENT_BUS.post(new LivingExperienceDropEvent(cyclic$self(), getLastHurtByPlayer(), amount));
    if (!event.isCanceled()) {
      original.call(level, pos, event.getDroppedExperience());
    }
  }

  // ---- jump ----
  @Inject(method = "jumpFromGround", at = @At("TAIL"))
  private void cyclic$jump(CallbackInfo ci) {
    NeoForge.EVENT_BUS.post(new LivingEvent.LivingJumpEvent(cyclic$self()));
  }

  // ---- effects ----
  @WrapOperation(method = { "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", "forceAddEffect" },
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;canBeAffected(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
  private boolean cyclic$applicable(LivingEntity self, MobEffectInstance effect, Operation<Boolean> original, @Local(argsOnly = true) @Nullable Entity source) {
    return LivingHooks.effectApplicable(self, effect, source, original.call(self, effect));
  }

  @Inject(method = "onEffectAdded", at = @At("HEAD"))
  private void cyclic$effectAdded(MobEffectInstance effect, @Nullable Entity source, CallbackInfo ci) {
    NeoForge.EVENT_BUS.post(new MobEffectEvent.Added(cyclic$self(), null, effect, source));
  }

  @Inject(method = "removeEffect", at = @At("HEAD"), cancellable = true)
  private void cyclic$removeEffect(Holder<MobEffect> effect, CallbackInfoReturnable<Boolean> cir) {
    MobEffectInstance inst = activeEffects.get(effect);
    if (inst != null && NeoForge.EVENT_BUS.post(new MobEffectEvent.Remove(cyclic$self(), effect, inst)).isCanceled()) {
      cir.setReturnValue(false);
    }
  }

  @Inject(method = "removeAllEffects", at = @At("HEAD"), cancellable = true)
  private void cyclic$removeAllEffects(CallbackInfoReturnable<Boolean> cir) {
    Level level = cyclic$self().level();
    if (level.isClientSide() || activeEffects.isEmpty()) {
      return;
    }
    List<MobEffectInstance> removed = new ArrayList<>();
    boolean anyKept = false;
    for (var entry : new ArrayList<>(activeEffects.entrySet())) {
      if (NeoForge.EVENT_BUS.post(new MobEffectEvent.Remove(cyclic$self(), entry.getKey(), entry.getValue())).isCanceled()) {
        anyKept = true;
      }
      else {
        removed.add(entry.getValue());
      }
    }
    if (anyKept) {
      for (MobEffectInstance inst : removed) {
        activeEffects.remove(inst.getEffect());
      }
      if (!removed.isEmpty()) {
        onEffectsRemoved(removed);
      }
      cir.setReturnValue(!removed.isEmpty());
    }
  }

  @WrapOperation(method = "tickEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;onEffectsRemoved(Ljava/util/Collection;)V"))
  private void cyclic$effectExpired(LivingEntity self, Collection<MobEffectInstance> effects, Operation<Void> original) {
    for (MobEffectInstance inst : effects) {
      NeoForge.EVENT_BUS.post(new MobEffectEvent.Expired(self, inst));
    }
    original.call(self, effects);
  }

  // ---- item use ----
  @Inject(method = "startUsingItem", at = @At("HEAD"), cancellable = true)
  private void cyclic$useStart(net.minecraft.world.InteractionHand hand, CallbackInfo ci) {
    LivingEntity self = cyclic$self();
    ItemStack stack = self.getItemInHand(hand);
    if (!stack.isEmpty() && !self.isUsingItem()) {
      if (NeoForge.EVENT_BUS.post(new LivingEntityUseItemEvent.Start(self, stack, stack.getUseDuration(self))).isCanceled()) {
        ci.cancel();
      }
    }
  }

  @Inject(method = "updateUsingItem", at = @At("HEAD"), cancellable = true)
  private void cyclic$useTick(ItemStack stack, CallbackInfo ci) {
    if (stack.isEmpty()) {
      return;
    }
    LivingEntityUseItemEvent.Tick event = NeoForge.EVENT_BUS.post(new LivingEntityUseItemEvent.Tick(cyclic$self(), stack, useItemRemaining));
    if (event.isCanceled()) {
      cyclic$self().stopUsingItem();
      ci.cancel();
      return;
    }
    useItemRemaining = event.getDuration();
  }

  @WrapOperation(method = "completeUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
  private ItemStack cyclic$useFinish(ItemStack stack, Level level, LivingEntity entity, Operation<ItemStack> original) {
    ItemStack copy = stack.copy();
    ItemStack result = original.call(stack, level, entity);
    return NeoForge.EVENT_BUS.post(new LivingEntityUseItemEvent.Finish(entity, copy, useItemRemaining, result)).getResultStack();
  }

  @WrapOperation(method = "releaseUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;releaseUsing(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V"))
  private void cyclic$useStop(ItemStack stack, Level level, LivingEntity entity, int remaining, Operation<Void> original) {
    if (!NeoForge.EVENT_BUS.post(new LivingEntityUseItemEvent.Stop(entity, stack, remaining)).isCanceled()) {
      original.call(stack, level, entity, remaining);
    }
  }
}
