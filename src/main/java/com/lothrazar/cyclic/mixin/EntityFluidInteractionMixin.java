package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lothrazar.cyclic.data.DataTags;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * Keeps the 26.3 entity physics of Cyclic fluids. Up to 26.3 entities only tracked fluids tagged minecraft:water or
 * minecraft:lava, so honey, biomass and XP juice (tagged water) moved, swam and drowned entities like water, and
 * magma, slime and wax did nothing to them. 26.4 tracks every fluid by its own type: water physics only apply to
 * vanilla water, and any other fluid moves entities like lava.
 */
@Mixin(EntityFluidInteraction.class)
public abstract class EntityFluidInteractionMixin {

  /** cyclic:no_entity_physics fluids are not seen by entities */
  @WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;isEmpty()Z"))
  private boolean cyclic$ignoreFluid(FluidState fluidState, Operation<Boolean> original) {
    return original.call(fluidState) || fluidState.is(DataTags.NO_ENTITY_PHYSICS);
  }

  /** cyclic:entity_water_physics fluids count as water */
  @WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;typeHolder()Lnet/minecraft/core/Holder;"))
  private Holder<Fluid> cyclic$asWater(FluidState fluidState, Operation<Holder<Fluid>> original) {
    return fluidState.is(DataTags.ENTITY_WATER_PHYSICS) ? Fluids.WATER.builtInRegistryHolder() : original.call(fluidState);
  }
}
