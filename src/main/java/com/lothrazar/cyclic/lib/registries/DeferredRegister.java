package com.lothrazar.cyclic.lib.registries;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Collects registry entries and registers them in order when {@link #register()} is called during mod init.
 */
public class DeferredRegister<T> {

  private final ResourceKey<? extends Registry<T>> registryKey;
  private final String namespace;
  private final List<Entry<T, ?>> entries = new ArrayList<>();
  private final List<DeferredHolder<T, ? extends T>> holders = new ArrayList<>();
  private boolean registered = false;
  private boolean local = false;

  private record Entry<T, I extends T>(DeferredHolder<T, I> holder, Function<Identifier, ? extends I> factory) {}

  protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
    this.registryKey = registryKey;
    this.namespace = namespace;
  }

  public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String namespace) {
    return new DeferredRegister<>(key, namespace);
  }

  @SuppressWarnings("unchecked")
  public static <T> DeferredRegister<T> create(Registry<T> registry, String namespace) {
    return new DeferredRegister<>((ResourceKey<? extends Registry<T>>) registry.key(), namespace);
  }

  /** a register for objects that only live inside this mod (no vanilla registry backing) */
  public static <T> DeferredRegister<T> createLocal(String name, String namespace) {
    DeferredRegister<T> r = new DeferredRegister<>(ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(namespace, name)), namespace);
    r.local = true;
    return r;
  }

  public static Items createItems(String modid) {
    return new Items(modid);
  }

  public static Blocks createBlocks(String modid) {
    return new Blocks(modid);
  }

  public String getNamespace() {
    return namespace;
  }

  public ResourceKey<? extends Registry<T>> getRegistryKey() {
    return registryKey;
  }

  @SuppressWarnings("unchecked")
  protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<T> key) {
    return new DeferredHolder<>(key);
  }

  public <I extends T> DeferredHolder<T, I> register(final String name, final Supplier<? extends I> sup) {
    return register(name, id -> sup.get());
  }

  public <I extends T> DeferredHolder<T, I> register(final String name, final Function<Identifier, ? extends I> func) {
    if (registered) {
      throw new IllegalStateException("Cannot register new entries to DeferredRegister after it was registered");
    }
    Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
    @SuppressWarnings("unchecked")
    ResourceKey<T> key = ResourceKey.create((ResourceKey<? extends Registry<T>>) registryKey, id);
    DeferredHolder<T, I> holder = createHolder(key);
    entries.add(new Entry<>(holder, func));
    holders.add(holder);
    return holder;
  }

  public Collection<DeferredHolder<T, ? extends T>> getEntries() {
    return Collections.unmodifiableList(holders);
  }

  /** Perform the actual registration, in declaration order */
  @SuppressWarnings({ "unchecked", "rawtypes" })
  public void register() {
    if (registered) {
      return;
    }
    registered = true;
    if (local) {
      for (Entry e : entries) {
        DeferredHolder holder = e.holder();
        holder.bind(null, e.factory().apply(holder.getId()));
      }
      return;
    }
    Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.getValue(registryKey.identifier());
    if (registry == null) {
      throw new IllegalStateException("Unknown registry " + registryKey);
    }
    for (Entry e : entries) {
      registerEntry(registry, e);
    }
  }

  @SuppressWarnings({ "unchecked", "rawtypes" })
  private void registerEntry(Registry<T> registry, Entry e) {
    DeferredHolder holder = e.holder();
    Object value = e.factory().apply(holder.getId());
    Registry.register((Registry) registry, (ResourceKey) holder.getKey(), value);
    holder.bind(registry, value);
  }

  /** Same as {@link #register()}; parameter kept for source compatibility */
  public void register(Object ignoredBus) {
    register();
  }

  public static class Blocks extends DeferredRegister<Block> {

    protected Blocks(String namespace) {
      super(Registries.BLOCK, namespace);
    }

    @Override
    protected <I extends Block> DeferredHolder<Block, I> createHolder(ResourceKey<Block> key) {
      return new DeferredBlock<>(key);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <B extends Block> DeferredBlock<B> register(String name, Function<Identifier, ? extends B> func) {
      return (DeferredBlock<B>) super.register(name, func);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> sup) {
      return (DeferredBlock<B>) super.register(name, sup);
    }

    public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func, Supplier<BlockBehaviour.Properties> props) {
      return register(name, id -> func.apply(props.get().setId(ResourceKey.create(Registries.BLOCK, id))));
    }

    public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func, UnaryOperator<BlockBehaviour.Properties> props) {
      return register(name, id -> func.apply(props.apply(BlockBehaviour.Properties.of()).setId(ResourceKey.create(Registries.BLOCK, id))));
    }

    public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func) {
      return registerBlock(name, func, UnaryOperator.identity());
    }

    public DeferredBlock<Block> registerSimpleBlock(String name, UnaryOperator<BlockBehaviour.Properties> props) {
      return registerBlock(name, Block::new, props);
    }
  }

  public static class Items extends DeferredRegister<Item> {

    protected Items(String namespace) {
      super(Registries.ITEM, namespace);
    }

    @Override
    protected <I extends Item> DeferredHolder<Item, I> createHolder(ResourceKey<Item> key) {
      return new DeferredItem<>(key);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <I extends Item> DeferredItem<I> register(String name, Function<Identifier, ? extends I> func) {
      return (DeferredItem<I>) super.register(name, func);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> sup) {
      return (DeferredItem<I>) super.register(name, sup);
    }

    public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func, Supplier<Item.Properties> props) {
      return register(name, id -> func.apply(props.get().setId(ResourceKey.create(Registries.ITEM, id))));
    }

    public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func, UnaryOperator<Item.Properties> props) {
      return register(name, id -> func.apply(props.apply(new Item.Properties()).setId(ResourceKey.create(Registries.ITEM, id))));
    }

    public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func) {
      return registerItem(name, func, UnaryOperator.identity());
    }

    public DeferredItem<Item> registerSimpleItem(String name) {
      return registerItem(name, Item::new);
    }

    public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block) {
      return registerSimpleBlockItem(name, block, UnaryOperator.identity());
    }

    public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, UnaryOperator<Item.Properties> props) {
      return registerItem(name, p -> new BlockItem(block.get(), p), p -> props.apply(p).useBlockDescriptionPrefix());
    }

    public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredBlock<? extends Block> block) {
      return registerSimpleBlockItem(block.getId().getPath(), block);
    }
  }
}
