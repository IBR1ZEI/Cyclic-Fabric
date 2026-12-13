package com.lothrazar.cyclic.lib.registries;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/**
 * Reference to an object that is registered when its {@link DeferredRegister} is registered. Acts as a {@link Holder} once bound.
 */
public class DeferredHolder<R, T extends R> implements Supplier<T>, Holder<R> {

  protected final ResourceKey<R> key;
  protected T value;
  protected Holder<R> holder;

  public DeferredHolder(ResourceKey<R> key) {
    this.key = key;
  }

  @Override
  public T get() {
    if (value == null) {
      throw new IllegalStateException("Registry object not present: " + key.identifier());
    }
    return value;
  }

  @Override
  public T value() {
    return get();
  }

  @Override
  public boolean isBound() {
    return value != null;
  }

  void bind(Registry<R> registry, T value) {
    this.value = value;
    this.holder = registry == null ? Holder.direct(value) : registry.wrapAsHolder(value);
  }

  private Holder<R> delegate() {
    if (holder == null) {
      throw new IllegalStateException("Registry object not present: " + key.identifier());
    }
    return holder;
  }

  public Holder<R> getDelegate() {
    return delegate();
  }

  public ResourceKey<R> getKey() {
    return key;
  }

  public Identifier getId() {
    return key.identifier();
  }

  @Override
  public boolean areComponentsBound() {
    return delegate().areComponentsBound();
  }

  @Override
  public boolean is(Identifier id) {
    return key.identifier().equals(id);
  }

  @Override
  public boolean is(ResourceKey<R> k) {
    return key.equals(k);
  }

  @Override
  public boolean is(Predicate<ResourceKey<R>> predicate) {
    return predicate.test(key);
  }

  @Override
  public boolean is(TagKey<R> tag) {
    return delegate().is(tag);
  }

  @Override
  public boolean is(Holder<R> other) {
    return other.is(key);
  }

  @Override
  public Stream<TagKey<R>> tags() {
    return delegate().tags();
  }

  @Override
  public DataComponentMap components() {
    return delegate().components();
  }

  @Override
  public Either<ResourceKey<R>, R> unwrap() {
    return Either.left(key);
  }

  @Override
  public Optional<ResourceKey<R>> unwrapKey() {
    return Optional.of(key);
  }

  @Override
  public Holder.Kind kind() {
    return Holder.Kind.REFERENCE;
  }

  @Override
  public boolean canSerializeIn(HolderOwner<R> owner) {
    return delegate().canSerializeIn(owner);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj instanceof Holder<?> h) {
      return h.unwrapKey().map(key::equals).orElse(false);
    }
    return false;
  }

  @Override
  public int hashCode() {
    return key.hashCode();
  }

  @Override
  public String toString() {
    return "DeferredHolder{" + key + "}";
  }
}
