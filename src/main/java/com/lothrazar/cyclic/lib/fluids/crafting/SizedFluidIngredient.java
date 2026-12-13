package com.lothrazar.cyclic.lib.fluids.crafting;

import com.lothrazar.cyclic.lib.fluids.FluidStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

/**
 * A fluid ingredient plus an amount in mB. JSON: {"ingredient": "#c:honey", "amount": 250}
 */
public record SizedFluidIngredient(FluidIngredient ingredient, int amount) {

  public static final Codec<SizedFluidIngredient> CODEC = RecordCodecBuilder.create(i -> i.group(
      FluidIngredient.CODEC.fieldOf("ingredient").forGetter(SizedFluidIngredient::ingredient),
      ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(SizedFluidIngredient::amount)).apply(i, SizedFluidIngredient::new));
  public static final StreamCodec<RegistryFriendlyByteBuf, SizedFluidIngredient> STREAM_CODEC = StreamCodec.composite(
      FluidIngredient.STREAM_CODEC, SizedFluidIngredient::ingredient,
      ByteBufCodecs.VAR_INT, SizedFluidIngredient::amount,
      SizedFluidIngredient::new);

  /** true if the stack matches the fluid and has at least the required amount */
  public boolean test(FluidStack stack) {
    return ingredient.test(stack) && stack.getAmount() >= amount;
  }
}
