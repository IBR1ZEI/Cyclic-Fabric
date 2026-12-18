package com.lothrazar.cyclic.registry;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.fluid.FluidBiomassHolder;
import com.lothrazar.cyclic.fluid.FluidHoneyHolder;
import com.lothrazar.cyclic.fluid.FluidMagmaHolder;
import com.lothrazar.cyclic.fluid.FluidSlimeHolder;
import com.lothrazar.cyclic.fluid.FluidWaxHolder;
import com.lothrazar.cyclic.fluid.FluidXpJuiceHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.material.Fluid;
import com.lothrazar.cyclic.lib.fluids.FluidType;
import com.lothrazar.cyclic.lib.registries.DeferredRegister;

public class FluidRegistry {
  public static final DeferredRegister<Fluid> FLUID = DeferredRegister.create(Registries.FLUID, ModCyclic.MODID);
  public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.createLocal("fluid_type", ModCyclic.MODID);

  public static final int LIGHT_LEVELMAGMA = 8;
  public static final int TEMP_WATER = 300;
  public static final int DENSITY_WATER = 1000;
  public static final int VISCOSITY_WATER = 1000;
  public static final int TEMP_LAVA = 1300;
  public static final int DENSITY_LAVA = 3000;
  public static final int VISCOSITY_LAVA = 3000;

  /**
   * 26.4 vanilla fluid properties for Cyclic fluids that act as water for entities and the camera (in 26.3 they did
   * through the minecraft:water tag; see cyclic:entity_water_physics and EntityFluidInteractionMixin).
   */
  public static Fluid.Properties waterLikeProperties(String id) {
    return commonProperties(id)
        .drag(0.8F) // vanilla water
        .fogType(FogType.WATER)
        .useCameraPositionForFogDetection()
        .fallDistanceMultiplier(0.0F);
  }

  /**
   * 26.4 vanilla fluid properties for Cyclic fluids that entities ignore (magma, slime, wax: in 26.3 entities only
   * reacted to fluids tagged water or lava; see cyclic:no_entity_physics and EntityFluidInteractionMixin).
   */
  public static Fluid.Properties noEntityPhysicsProperties(String id) {
    return commonProperties(id)
        .fallDistanceMultiplier(1.0F); // touching the fluid must not reset the fall distance
  }

  /** bucket, the bucket fill sound and 26.3 defaults: explosion resistance 1, pathfindable like any non-lava fluid */
  private static Fluid.Properties commonProperties(String id) {
    return Fluid.Properties.of()
        .bucketItem(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ModCyclic.MODID, id + "_bucket")))
        .soundEvent(SoundEvents.BUCKET_FILL)
        .explosionResistance(1.0F)
        .pathfindable();
  }

  public static final FluidXpJuiceHolder XPJUICE = new FluidXpJuiceHolder();
  public static final FluidSlimeHolder SLIME = new FluidSlimeHolder();
  public static final FluidBiomassHolder BIOMASS = new FluidBiomassHolder();
  public static final FluidHoneyHolder HONEY = new FluidHoneyHolder();
  public static final FluidMagmaHolder MAGMA = new FluidMagmaHolder();
  public static final FluidWaxHolder WAX = new FluidWaxHolder();
}
