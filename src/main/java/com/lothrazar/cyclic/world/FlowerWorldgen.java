package com.lothrazar.cyclic.world;

import com.lothrazar.cyclic.ModCyclic;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.GenerationStep;

/** replaces the 1.20.1 forge:add_features biome modifiers (data/cyclic/forge/biome_modifier) */
public class FlowerWorldgen {

  public static void register() {
    for (String flower : new String[] { "absalon", "cyan", "lime", "purple" }) {
      BiomeModifications.addFeature(
          BiomeSelectors.tag(TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(ModCyclic.MODID, "has_flower/" + flower))),
          GenerationStep.Decoration.VEGETAL_DECORATION,
          ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(ModCyclic.MODID, "flower_" + flower)));
    }
  }
}
