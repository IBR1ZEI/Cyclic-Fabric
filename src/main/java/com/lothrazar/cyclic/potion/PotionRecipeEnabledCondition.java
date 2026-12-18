package com.lothrazar.cyclic.potion;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.lib.config.ModConfigSpec;
import com.lothrazar.cyclic.registry.PotionRegistry.PotionRecipeConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;

/**
 * Passes when the potion recipe config option named by "value" is enabled (the "&lt;value&gt;.enabled" options).
 * Brewing recipes are data since 26.3; this keeps them switchable from the config.
 * Example JSON:
 * "fabric:load_conditions": [{"condition": "cyclic:potion_recipe_enabled", "value": "haste"}]
 */
public class PotionRecipeEnabledCondition implements ResourceCondition {

  public static final MapCodec<PotionRecipeEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
      Codec.STRING.fieldOf("value").forGetter(c -> c.option)).apply(instance, PotionRecipeEnabledCondition::new));
  public static final ResourceConditionType<PotionRecipeEnabledCondition> TYPE = ResourceConditionType.create(
      Identifier.fromNamespaceAndPath(ModCyclic.MODID, "potion_recipe_enabled"), CODEC);
  private final String option;

  public PotionRecipeEnabledCondition(String option) {
    this.option = option;
  }

  @Override
  public ResourceConditionType<?> getType() {
    return TYPE;
  }

  @Override
  public boolean test(RegistryOps.RegistryInfoLookup registryInfo) {
    ModConfigSpec.BooleanValue config = switch (option) {
      case "antigravity" -> PotionRecipeConfig.ANTIGRAVITY;
      case "attack_range" -> PotionRecipeConfig.ATTACK_RANGE;
      case "blind" -> PotionRecipeConfig.BLIND;
      case "butterfingers" -> PotionRecipeConfig.BUTTERFINGERS;
      case "flight" -> PotionRecipeConfig.FLIGHT;
      case "frost_walker" -> PotionRecipeConfig.FROST_WALKER;
      case "gravity" -> PotionRecipeConfig.GRAVITY;
      case "haste" -> PotionRecipeConfig.HASTE;
      case "hunger" -> PotionRecipeConfig.HUNGER;
      case "levitation" -> PotionRecipeConfig.LEVITATION;
      case "magnetic" -> PotionRecipeConfig.MAGNETIC;
      case "reach_distance" -> PotionRecipeConfig.REACH_DISTANCE;
      case "resistance" -> PotionRecipeConfig.RESISTANCE;
      case "stun" -> PotionRecipeConfig.STUN;
      case "swimspeed" -> PotionRecipeConfig.SWIMSPEED;
      case "snowwalk" -> PotionRecipeConfig.SNOWWALK;
      case "waterwalk" -> PotionRecipeConfig.WATERWALK;
      case "wither" -> PotionRecipeConfig.WITHER;
      default -> null;
    };
    if (config == null) {
      ModCyclic.LOGGER.error("Unknown potion recipe config option in a load condition: " + option);
      return false;
    }
    return config.get();
  }

  @Override
  public String toString() {
    return "potion_recipe_enabled(\"" + option + "\")";
  }
}
