package com.lothrazar.library.recipe.conditions;

import com.lothrazar.library.FutureLibMod;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;

/**
 * Recipe condition that passes only if the given entity type is registered.
 * Example JSON:
 * "fabric:load_conditions": [{"condition": "flib:entity_exists", "value": "veincreeper:coal_creeper"}]
 */
public class EntityExistsCondition implements ResourceCondition {

  public static final MapCodec<EntityExistsCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
      Identifier.CODEC.fieldOf("value").forGetter(c -> c.entityId)).apply(instance, EntityExistsCondition::new));
  public static final ResourceConditionType<EntityExistsCondition> TYPE = ResourceConditionType.create(
      Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "entity_exists"), CODEC);
  private final Identifier entityId;

  public EntityExistsCondition(Identifier entityId) {
    this.entityId = entityId;
  }

  @Override
  public ResourceConditionType<?> getType() {
    return TYPE;
  }

  @Override
  public boolean test(RegistryOps.RegistryInfoLookup registryInfo) {
    return entityId != null && BuiltInRegistries.ENTITY_TYPE.containsKey(entityId);
  }

  @Override
  public String toString() {
    return "entity_exists(\"" + entityId + "\")";
  }
}
