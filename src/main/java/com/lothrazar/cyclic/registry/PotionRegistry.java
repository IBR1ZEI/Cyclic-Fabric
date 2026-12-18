package com.lothrazar.cyclic.registry;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.potion.PotionRecipeEnabledCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import com.lothrazar.cyclic.lib.config.ModConfigSpec;
import com.lothrazar.cyclic.lib.registries.DeferredHolder;
import com.lothrazar.cyclic.lib.registries.DeferredRegister;

public class PotionRegistry {

  public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, ModCyclic.MODID);

  static final int normal = 3600;
  static final int smal = 1800;
  public static final DeferredHolder<Potion, Potion> ANTIGRAVITY = POTIONS.register("antigravity", () -> new Potion(ModCyclic.MODID + "_antigravity", new MobEffectInstance(PotionEffectRegistry.ANTIGRAVITY, normal, 3)));
  public static final DeferredHolder<Potion, Potion> ATTACK_RANGE = POTIONS.register("attack_range", () -> new Potion(ModCyclic.MODID + "_attack_range", new MobEffectInstance(PotionEffectRegistry.ATTACK_RANGE, normal)));
  public static final DeferredHolder<Potion, Potion> BLIND = POTIONS.register("blind", () -> new Potion(ModCyclic.MODID + "_blind", new MobEffectInstance(MobEffects.BLINDNESS, normal)));
  public static final DeferredHolder<Potion, Potion> BUTTERFINGERS = POTIONS.register("butter", () -> new Potion(ModCyclic.MODID + "_butter", new MobEffectInstance(PotionEffectRegistry.BUTTERFINGERS, normal)));
  public static final DeferredHolder<Potion, Potion> FLIGHT = POTIONS.register("flight", () -> new Potion(ModCyclic.MODID + "_flight", new MobEffectInstance(PotionEffectRegistry.FLIGHT, normal)));
  public static final DeferredHolder<Potion, Potion> FROST_WALKER = POTIONS.register("frost_walker", () -> new Potion(ModCyclic.MODID + "_frost_walker", new MobEffectInstance(PotionEffectRegistry.FROST_WALKER, normal)));
  public static final DeferredHolder<Potion, Potion> GRAVITY = POTIONS.register("gravity", () -> new Potion(ModCyclic.MODID + "_gravity", new MobEffectInstance(PotionEffectRegistry.GRAVITY, normal)));
  public static final DeferredHolder<Potion, Potion> HASTE = POTIONS.register("haste", () -> new Potion(ModCyclic.MODID + "_haste", new MobEffectInstance(MobEffects.HASTE, normal)));
  public static final DeferredHolder<Potion, Potion> HASTE_STRONG = POTIONS.register("strong_haste", () -> new Potion(ModCyclic.MODID + "_strong_haste", new MobEffectInstance(MobEffects.HASTE, smal, 1)));
  public static final DeferredHolder<Potion, Potion> HUNGER = POTIONS.register("hunger", () -> new Potion(ModCyclic.MODID + "_hunger", new MobEffectInstance(MobEffects.HUNGER, normal)));
  public static final DeferredHolder<Potion, Potion> LEVITATION = POTIONS.register("levitation", () -> new Potion(ModCyclic.MODID + "_levitation", new MobEffectInstance(MobEffects.LEVITATION, smal)));
  public static final DeferredHolder<Potion, Potion> MAGNETIC = POTIONS.register("magnetic", () -> new Potion(ModCyclic.MODID + "_magnetic", new MobEffectInstance(PotionEffectRegistry.MAGNETIC, normal)));
  // NoClip is intentionally a curse: shorter duration, no paired flight. Player either brings their own flight source
  // (Flight potion, creative, elytra, etc.) or they free-fall through bedrock when they phase. The HARMFUL category
  // gives the effect a red HUD tint as a warning; the chorus_spectral item tooltip spells it out further.
  public static final DeferredHolder<Potion, Potion> REACH_DISTANCE = POTIONS.register("reach_distance", () -> new Potion(ModCyclic.MODID + "_reach_distance", new MobEffectInstance(PotionEffectRegistry.REACH_DISTANCE, normal)));
  public static final DeferredHolder<Potion, Potion> RESISTANCE = POTIONS.register("resistance", () -> new Potion(ModCyclic.MODID + "_resistance", new MobEffectInstance(MobEffects.RESISTANCE, smal)));
  public static final DeferredHolder<Potion, Potion> STUN = POTIONS.register("stun", () -> new Potion(ModCyclic.MODID + "_stun", new MobEffectInstance(PotionEffectRegistry.STUN, smal)));
  public static final DeferredHolder<Potion, Potion> SWIMSPEED = POTIONS.register("swimspeed", () -> new Potion(ModCyclic.MODID + "_swimspeed", new MobEffectInstance(PotionEffectRegistry.SWIMSPEED, normal)));
  public static final DeferredHolder<Potion, Potion> STRONG_HUNGER = POTIONS.register("strong_hunger", () -> new Potion(ModCyclic.MODID + "_strong_hunger", new MobEffectInstance(MobEffects.HUNGER, smal, 1)));
  public static final DeferredHolder<Potion, Potion> SNOWWALK = POTIONS.register("snowwalk", () -> new Potion(ModCyclic.MODID + "_snow", new MobEffectInstance(PotionEffectRegistry.SNOWWALK, smal)));
  public static final DeferredHolder<Potion, Potion> WATERWALK = POTIONS.register("waterwalk", () -> new Potion(ModCyclic.MODID + "_waterwalk", new MobEffectInstance(PotionEffectRegistry.WATERWALK, smal)));
  public static final DeferredHolder<Potion, Potion> WITHER = POTIONS.register("wither", () -> new Potion(ModCyclic.MODID + "_wither", new MobEffectInstance(MobEffects.WITHER, smal)));

  public static class PotionRecipeConfig {

    public static ModConfigSpec.BooleanValue ANTIGRAVITY;
    public static ModConfigSpec.BooleanValue ATTACK_RANGE;
    public static ModConfigSpec.BooleanValue BLIND;
    public static ModConfigSpec.BooleanValue BUTTERFINGERS;
    public static ModConfigSpec.BooleanValue FLIGHT;
    public static ModConfigSpec.BooleanValue FROST_WALKER;
    public static ModConfigSpec.BooleanValue GRAVITY;
    public static ModConfigSpec.BooleanValue HASTE;
    public static ModConfigSpec.BooleanValue HUNGER;
    public static ModConfigSpec.BooleanValue LEVITATION;
    public static ModConfigSpec.BooleanValue MAGNETIC;
    public static ModConfigSpec.BooleanValue REACH_DISTANCE;
    public static ModConfigSpec.BooleanValue RESISTANCE;
    public static ModConfigSpec.BooleanValue STUN;
    public static ModConfigSpec.BooleanValue SWIMSPEED;
    public static ModConfigSpec.BooleanValue SNOWWALK;
    public static ModConfigSpec.BooleanValue WATERWALK;
    public static ModConfigSpec.BooleanValue WITHER;
  }

  /** 26.3: brewing mixes are recipes in data/cyclic/recipe/brewing; each base mix has a load condition on its config option. */
  public static void registerBrewing() {
    ResourceConditions.register(PotionRecipeEnabledCondition.TYPE);
  }
}
