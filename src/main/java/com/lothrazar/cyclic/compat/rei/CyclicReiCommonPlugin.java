package com.lothrazar.cyclic.compat.rei;

import com.lothrazar.cyclic.ModCyclic;
import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import net.minecraft.resources.Identifier;

/**
 * Registered through the "rei_common" entrypoint in fabric.mod.json.
 */
public class CyclicReiCommonPlugin implements REICommonPlugin {

  @Override
  public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
    registry.register(id("melter"), ReiKinds.MELTER.serializer);
    registry.register(id("solidifier"), ReiKinds.SOLIDIFIER.serializer);
    registry.register(id("crusher"), ReiKinds.CRUSHER.serializer);
    registry.register(id("generator_item"), ReiKinds.GENERATOR_ITEM.serializer);
    registry.register(id("generator_fluid"), ReiKinds.GENERATOR_FLUID.serializer);
    registry.register(id("packager"), ReiKinds.PACKAGER.serializer);
  }

  private static Identifier id(String path) {
    return Identifier.fromNamespaceAndPath(ModCyclic.MODID, path);
  }
}
