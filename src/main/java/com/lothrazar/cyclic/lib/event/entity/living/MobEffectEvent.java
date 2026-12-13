package com.lothrazar.cyclic.lib.event.entity.living;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public abstract class MobEffectEvent extends LivingEvent {

  protected final MobEffectInstance effectInstance;

  protected MobEffectEvent(LivingEntity living, MobEffectInstance effectInstance) {
    super(living);
    this.effectInstance = effectInstance;
  }

  public MobEffectInstance getEffectInstance() {
    return effectInstance;
  }

  public static class Remove extends MobEffectEvent implements ICancellableEvent {

    private final Holder<MobEffect> effect;
    private boolean canceled;

    public Remove(LivingEntity living, Holder<MobEffect> effect, MobEffectInstance instance) {
      super(living, instance);
      this.effect = effect;
    }

    public Holder<MobEffect> getEffect() {
      return effect;
    }

    @Override
    public void setCanceled(boolean canceled) {
      this.canceled = canceled;
    }

    @Override
    public boolean isCanceled() {
      return canceled;
    }
  }

  public static class Applicable extends MobEffectEvent {

    public enum Result {
      APPLY, DO_NOT_APPLY, DEFAULT
    }

    private final Entity source;
    private Result result = Result.DEFAULT;

    public Applicable(LivingEntity living, MobEffectInstance effectInstance, Entity source) {
      super(living, effectInstance);
      this.source = source;
    }

    public void setResult(Result result) {
      this.result = result;
    }

    public Result getResult() {
      return result;
    }

    public Entity getEffectSource() {
      return source;
    }
  }

  public static class Added extends MobEffectEvent {

    private final MobEffectInstance oldEffectInstance;
    private final Entity source;

    public Added(LivingEntity living, MobEffectInstance oldEffectInstance, MobEffectInstance newEffectInstance, Entity source) {
      super(living, newEffectInstance);
      this.oldEffectInstance = oldEffectInstance;
      this.source = source;
    }

    public MobEffectInstance getOldEffectInstance() {
      return oldEffectInstance;
    }

    public Entity getEffectSource() {
      return source;
    }
  }

  public static class Expired extends MobEffectEvent implements ICancellableEvent {

    private boolean canceled;

    public Expired(LivingEntity living, MobEffectInstance effectInstance) {
      super(living, effectInstance);
    }

    @Override
    public void setCanceled(boolean canceled) {
      this.canceled = canceled;
    }

    @Override
    public boolean isCanceled() {
      return canceled;
    }
  }
}
