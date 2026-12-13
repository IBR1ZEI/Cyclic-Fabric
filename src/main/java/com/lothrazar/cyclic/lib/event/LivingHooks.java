package com.lothrazar.cyclic.lib.event;

import com.lothrazar.cyclic.lib.event.entity.living.LivingDamageEvent;
import com.lothrazar.cyclic.lib.event.entity.living.MobEffectEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** helpers shared by the living entity mixins */
public class LivingHooks {

  public static float damagePre(LivingEntity entity, DamageSource source, float dmg) {
    return NeoForge.EVENT_BUS.post(new LivingDamageEvent.Pre(entity, source, dmg)).getNewDamage();
  }

  public static void damagePost(LivingEntity entity, DamageSource source, float dmg) {
    if (dmg > 0) {
      NeoForge.EVENT_BUS.post(new LivingDamageEvent.Post(entity, source, dmg));
    }
  }

  public static boolean effectApplicable(LivingEntity entity, MobEffectInstance effect, Entity source, boolean vanilla) {
    MobEffectEvent.Applicable event = NeoForge.EVENT_BUS.post(new MobEffectEvent.Applicable(entity, effect, source));
    return switch (event.getResult()) {
      case APPLY -> true;
      case DO_NOT_APPLY -> false;
      default -> vanilla;
    };
  }
}
