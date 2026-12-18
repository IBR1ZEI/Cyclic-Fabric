package com.lothrazar.cyclic.lib.fluids.crafting;

import java.util.List;
import java.util.function.Predicate;
import com.lothrazar.cyclic.lib.fluids.FluidStack;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;

/**
 * Matches fluids by id, list or tag. JSON: "minecraft:water", "#c:honey" or ["a:b", "c:d"].
 */
public record FluidIngredient(HolderSet<Fluid> values) implements Predicate<FluidStack> {

  public static final Codec<FluidIngredient> CODEC = RegistryCodecs.holderSet(Registries.FLUID).xmap(FluidIngredient::new, FluidIngredient::values);
  public static final StreamCodec<RegistryFriendlyByteBuf, FluidIngredient> STREAM_CODEC = ByteBufCodecs.holderSet(Registries.FLUID).map(FluidIngredient::new, FluidIngredient::values);

  @Override
  public boolean test(FluidStack stack) {
    return stack != null && !stack.isEmpty() && values.contains(stack.typeHolder());
  }

  public List<Holder<Fluid>> fluids() {
    return values.stream().toList();
  }

  public boolean isEmpty() {
    return values.size() == 0;
  }
}
