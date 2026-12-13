package com.lothrazar.cyclic.lib.fluids;

import java.util.Objects;
import java.util.function.Predicate;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * A quantity of fluid in millibuckets (1000 = one bucket), with optional data components.
 */
public final class FluidStack {

  public static final FluidStack EMPTY = new FluidStack(Fluids.EMPTY, 0);
  public static final Codec<FluidStack> CODEC = RecordCodecBuilder.create(i -> i.group(
      BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("id").forGetter(FluidStack::typeHolder),
      ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(FluidStack::getAmount),
      DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch))
      .apply(i, FluidStack::new));
  public static final MapCodec<FluidStack> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
      BuiltInRegistries.FLUID.holderByNameCodec().fieldOf("id").forGetter(FluidStack::typeHolder),
      ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(FluidStack::getAmount),
      DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStack::getComponentsPatch))
      .apply(i, FluidStack::new));
  public static final Codec<FluidStack> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC)
      .xmap(o -> o.orElse(EMPTY), s -> s.isEmpty() ? java.util.Optional.empty() : java.util.Optional.of(s));
  public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> OPTIONAL_STREAM_CODEC = new StreamCodec<>() {

    @Override
    public FluidStack decode(RegistryFriendlyByteBuf buf) {
      int amount = buf.readVarInt();
      if (amount <= 0) {
        return EMPTY;
      }
      Holder<Fluid> fluid = ByteBufCodecs.holderRegistry(net.minecraft.core.registries.Registries.FLUID).decode(buf);
      DataComponentPatch patch = DataComponentPatch.STREAM_CODEC.decode(buf);
      return new FluidStack(fluid, amount, patch);
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buf, FluidStack stack) {
      if (stack.isEmpty()) {
        buf.writeVarInt(0);
        return;
      }
      buf.writeVarInt(stack.getAmount());
      ByteBufCodecs.holderRegistry(net.minecraft.core.registries.Registries.FLUID).encode(buf, stack.typeHolder());
      DataComponentPatch.STREAM_CODEC.encode(buf, stack.getComponentsPatch());
    }
  };
  public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> STREAM_CODEC = OPTIONAL_STREAM_CODEC;
  private final Fluid fluid;
  private int amount;
  private final PatchedDataComponentMap components;

  public FluidStack(Fluid fluid, int amount) {
    this(fluid, amount, DataComponentPatch.EMPTY);
  }

  public FluidStack(Fluid fluid, int amount, DataComponentPatch patch) {
    this.fluid = fluid == null ? Fluids.EMPTY : fluid;
    this.amount = amount;
    this.components = PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, patch);
  }

  public FluidStack(Holder<Fluid> fluid, int amount) {
    this(fluid.value(), amount);
  }

  public FluidStack(Holder<Fluid> fluid, int amount, DataComponentPatch patch) {
    this(fluid.value(), amount, patch);
  }

  public static FluidStack of(FluidVariant variant, long droplets) {
    if (variant.isBlank() || droplets <= 0) {
      return EMPTY;
    }
    return new FluidStack(variant.getFluid(), FluidUnits.toMb(droplets), variant.getComponentsPatch());
  }

  public FluidVariant toVariant() {
    if (isEmpty()) {
      return FluidVariant.blank();
    }
    return FluidVariant.of(fluid, getComponentsPatch());
  }

  public boolean isEmpty() {
    return this == EMPTY || fluid == Fluids.EMPTY || amount <= 0;
  }

  public Fluid getFluid() {
    return isEmpty() ? Fluids.EMPTY : fluid;
  }

  @SuppressWarnings("deprecation")
  public Holder<Fluid> typeHolder() {
    return getFluid().builtInRegistryHolder();
  }

  public Holder<Fluid> getFluidHolder() {
    return typeHolder();
  }

  public int getAmount() {
    return isEmpty() ? 0 : amount;
  }

  public int amount() {
    return getAmount();
  }

  public void setAmount(int amount) {
    if (this == EMPTY) {
      throw new IllegalStateException("Can't modify the empty stack.");
    }
    this.amount = amount;
  }

  public void grow(int added) {
    setAmount(this.amount + added);
  }

  public void shrink(int removed) {
    setAmount(this.amount - removed);
  }

  public void limitSize(int max) {
    if (!isEmpty() && amount > max) {
      setAmount(max);
    }
  }

  public FluidStack split(int amount) {
    int i = Math.min(amount, this.amount);
    FluidStack copy = this.copyWithAmount(i);
    if (this != EMPTY) {
      this.shrink(i);
    }
    return copy;
  }

  public FluidStack copy() {
    if (isEmpty()) {
      return EMPTY;
    }
    return new FluidStack(fluid, amount, components.asPatch());
  }

  public FluidStack copyWithAmount(int amount) {
    if (isEmpty() || amount <= 0) {
      return EMPTY;
    }
    return new FluidStack(fluid, amount, components.asPatch());
  }

  public FluidStack copyAndClear() {
    FluidStack copy = copy();
    if (this != EMPTY) {
      setAmount(0);
    }
    return copy;
  }

  public boolean is(Fluid other) {
    return getFluid() == other;
  }

  public boolean is(TagKey<Fluid> tag) {
    return typeHolder().is(tag);
  }

  public boolean is(Holder<Fluid> holder) {
    return getFluid() == holder.value();
  }

  public boolean is(Predicate<Holder<Fluid>> predicate) {
    return predicate.test(typeHolder());
  }

  public DataComponentMap getComponents() {
    return components;
  }

  public DataComponentPatch getComponentsPatch() {
    return components.asPatch();
  }

  public <T> T get(DataComponentType<? extends T> type) {
    return components.get(type);
  }

  public <T> T set(DataComponentType<T> type, T value) {
    return components.set(type, value);
  }

  public Component getHoverName() {
    return FluidVariantAttributes.getName(toVariant());
  }

  public String getDescriptionId() {
    return getFluid().defaultFluidState().createLegacyBlock().getBlock().getDescriptionId();
  }

  public static boolean isSameFluid(FluidStack first, FluidStack second) {
    return first.getFluid() == second.getFluid();
  }

  public static boolean isSameFluidSameComponents(FluidStack first, FluidStack second) {
    if (!isSameFluid(first, second)) {
      return false;
    }
    if (first.isEmpty() && second.isEmpty()) {
      return true;
    }
    return Objects.equals(first.components, second.components);
  }

  public static boolean matches(FluidStack first, FluidStack second) {
    if (first == second) {
      return true;
    }
    return first.getAmount() == second.getAmount() && isSameFluidSameComponents(first, second);
  }

  /** old forge api */
  public boolean isFluidEqual(FluidStack other) {
    return isSameFluidSameComponents(this, other);
  }

  @Override
  public String toString() {
    return getAmount() + " " + BuiltInRegistries.FLUID.getKey(getFluid());
  }
}
