package com.lothrazar.cyclic.test;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Goes over everything Cyclic registers, without a hand-written list, and checks the things that break
 * most often on a Minecraft version change: block entities (tick, save and load), loot tables, item
 * codecs, entities, and recipe parsing. All problems are collected and reported together.
 */
public class RegistrySweepGameTest {

  private static final String MODID = "cyclic";
  private static final int TICKS = 5;
  /**
   * Blocks that have no loot table in upstream Cyclic either (checked on 1.20.1, 1.21.1 and 26.1.2), so
   * they drop nothing when broken there too. Remove an entry here once its loot table is added.
   */
  private static final Set<String> KNOWN_WITHOUT_LOOT_TABLE = Set.of(
      "cyclic:beacon_redstone",
      "cyclic:battery_infinite",
      "cyclic:item_infinite",
      "cyclic:altar_destruction");

  @GameTest
  public void blocks(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    HolderLookup.Provider registries = level.registryAccess();
    BlockPos rel = new BlockPos(3, 2, 3);
    BlockPos pos = helper.absolutePos(rel);
    List<String> errors = new ArrayList<>();
    int count = 0;
    for (Block block : BuiltInRegistries.BLOCK) {
      Identifier id = BuiltInRegistries.BLOCK.getKey(block);
      if (!id.getNamespace().equals(MODID)) {
        continue;
      }
      count++;
      check(errors, "block " + id, () -> {
        BlockState state = block.defaultBlockState();
        level.setBlock(pos, state, Block.UPDATE_ALL);
        BlockState placed = level.getBlockState(pos);
        if (!placed.is(block)) {
          throw new AssertionError("did not stay placed, got " + placed);
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null) {
          tickBlockEntity(level, pos, placed, be);
          CompoundTag saved = be.saveWithFullMetadata(registries);
          BlockEntity loaded = BlockEntity.loadStatic(pos, placed, saved, registries);
          if (loaded == null) {
            throw new AssertionError("block entity could not be loaded from " + saved);
          }
          CompoundTag resaved = loaded.saveWithFullMetadata(registries);
          assertKept("block entity", saved, resaved);
        }
        Optional<ResourceKey<LootTable>> lootKey = block.getLootTable();
        if (lootKey.isPresent() && !KNOWN_WITHOUT_LOOT_TABLE.contains(id.toString())) {
          if (level.getServer().reloadableRegistries().getLootTable(lootKey.get()) == LootTable.EMPTY) {
            throw new AssertionError("missing loot table " + lootKey.get().identifier());
          }
          Block.getDrops(level.getBlockState(pos), level, pos, level.getBlockEntity(pos));
        }
      });
      level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
    }
    finish(helper, "blocks", count, errors);
  }

  @SuppressWarnings("unchecked")
  private static <T extends BlockEntity> void tickBlockEntity(ServerLevel level, BlockPos pos, BlockState state, T be) {
    BlockEntityTicker<T> ticker = state.getTicker(level, (BlockEntityType<T>) be.getType());
    if (ticker == null) {
      return;
    }
    for (int i = 0; i < TICKS; i++) {
      ticker.tick(level, pos, level.getBlockState(pos), be);
    }
  }

  @GameTest
  public void items(GameTestHelper helper) {
    RegistryAccess registries = helper.getLevel().registryAccess();
    RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
    List<String> errors = new ArrayList<>();
    int count = 0;
    for (Item item : BuiltInRegistries.ITEM) {
      Identifier id = BuiltInRegistries.ITEM.getKey(item);
      if (!id.getNamespace().equals(MODID)) {
        continue;
      }
      count++;
      check(errors, "item " + id, () -> {
        ItemStack stack = new ItemStack(item);
        if (stack.isEmpty()) {
          throw new AssertionError("new stack is empty");
        }
        Tag encoded = ItemStack.CODEC.encodeStart(ops, stack).getOrThrow();
        ItemStack decoded = ItemStack.CODEC.parse(ops, encoded).getOrThrow();
        if (!ItemStack.matches(stack, decoded)) {
          throw new AssertionError("codec round trip changed the stack: " + stack + " -> " + decoded);
        }
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries);
        try {
          ItemStack.STREAM_CODEC.encode(buf, stack);
          ItemStack synced = ItemStack.STREAM_CODEC.decode(buf);
          if (!ItemStack.matches(stack, synced)) {
            throw new AssertionError("network round trip changed the stack: " + stack + " -> " + synced);
          }
        }
        finally {
          buf.release();
        }
        stack.getHoverName();
      });
    }
    finish(helper, "items", count, errors);
  }

  @GameTest
  public void entities(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    HolderLookup.Provider registries = level.registryAccess();
    BlockPos rel = new BlockPos(3, 2, 3);
    List<String> errors = new ArrayList<>();
    int count = 0;
    for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
      Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
      if (!id.getNamespace().equals(MODID)) {
        continue;
      }
      count++;
      check(errors, "entity " + id, () -> {
        Entity entity = helper.spawn(type, rel);
        try {
          for (int i = 0; i < TICKS && !entity.isRemoved(); i++) {
            entity.tick();
          }
          CompoundTag saved = saveEntity(entity, registries);
          Entity loaded = EntityType.create(type, TagValueInput.create(ProblemReporter.DISCARDING, registries, saved), level, EntitySpawnReason.LOAD)
              .orElseThrow(() -> new AssertionError("could not be loaded from " + saved));
          CompoundTag resaved = saveEntity(loaded, registries);
          assertKept("entity", saved, resaved);
        }
        finally {
          entity.discard();
        }
      });
    }
    finish(helper, "entities", count, errors);
  }

  private static CompoundTag saveEntity(Entity entity, HolderLookup.Provider registries) {
    // saveWithoutId, not save: save() writes nothing for an entity that removed itself while ticking
    TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
    entity.saveWithoutId(output);
    return output.buildResult();
  }

  /**
   * Everything that was saved must come back after a load and a second save. New keys are allowed: a
   * field that was unset at first is often written with its default value after the load.
   */
  private static void assertKept(String what, CompoundTag saved, CompoundTag resaved) {
    List<String> lost = new ArrayList<>();
    for (String key : saved.keySet()) {
      if (!saved.get(key).equals(resaved.get(key))) {
        lost.add(key + ": " + saved.get(key) + " -> " + resaved.get(key));
      }
    }
    if (!lost.isEmpty()) {
      throw new AssertionError(what + " lost data after save and load: " + String.join(", ", lost));
    }
  }

  /**
   * Every recipe file in data/cyclic/recipe must be loaded, unless its fabric:load_conditions say it
   * should not be. A recipe that fails to parse is only logged by the game, so this is the only place
   * that notices it.
   */
  @GameTest
  public void recipes(GameTestHelper helper) {
    MinecraftServer server = helper.getLevel().getServer();
    RegistryAccess registries = server.registryAccess();
    RegistryOps<JsonElement> ops = registries.createSerializationContext(JsonOps.INSTANCE);
    RegistryOps.RegistryInfoLookup lookup = infoLookup(registries);
    Map<Identifier, Resource> files = server.getResourceManager().listResources("recipe",
        file -> file.getNamespace().equals(MODID) && file.getPath().endsWith(".json"));
    List<String> errors = new ArrayList<>();
    int expected = 0;
    for (Map.Entry<Identifier, Resource> file : files.entrySet()) {
      String path = file.getKey().getPath();
      Identifier recipeId = Identifier.fromNamespaceAndPath(MODID, path.substring("recipe/".length(), path.length() - ".json".length()));
      boolean[] shouldLoad = { true };
      check(errors, "recipe " + recipeId, () -> {
        JsonElement json;
        try (Reader reader = file.getValue().openAsReader()) {
          json = JsonParser.parseReader(reader);
        }
        JsonElement conditions = json.getAsJsonObject().get(ResourceConditions.CONDITIONS_KEY);
        if (conditions != null) {
          List<ResourceCondition> list = ResourceCondition.LIST_CODEC.parse(ops, conditions).getOrThrow();
          shouldLoad[0] = list.stream().allMatch(c -> c.test(lookup));
        }
        boolean loaded = server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, recipeId)).isPresent();
        if (shouldLoad[0] && !loaded) {
          throw new AssertionError("was not loaded, see the log for the parse error");
        }
        if (!shouldLoad[0] && loaded) {
          throw new AssertionError("was loaded although its load conditions are false");
        }
      });
      if (shouldLoad[0]) {
        expected++;
      }
    }
    if (files.isEmpty()) {
      errors.add("no recipe files found in data/cyclic/recipe");
    }
    finish(helper, "recipes (" + files.size() + " files)", expected, errors);
  }

  private static RegistryOps.RegistryInfoLookup infoLookup(HolderLookup.Provider registries) {
    return new RegistryOps.RegistryInfoLookup() {

      @Override
      @SuppressWarnings({ "unchecked", "rawtypes" })
      public <T> Optional<HolderGetter<T>> lookup(ResourceKey<? extends Registry<? extends T>> key) {
        // 26.3: RegistryInfoLookup returns the HolderGetter directly (RegistryOps.RegistryInfo is gone)
        return (Optional) registries.lookup(key);
      }
    };
  }

  private interface Check {

    void run() throws Exception;
  }

  private static void check(List<String> errors, String what, Check check) {
    try {
      check.run();
    }
    catch (Throwable t) {
      errors.add(what + ": " + t);
    }
  }

  private static void finish(GameTestHelper helper, String what, int count, List<String> errors) {
    if (count == 0) {
      errors.add("nothing checked, the registry sweep found no " + what);
    }
    if (errors.isEmpty()) {
      helper.succeed();
      return;
    }
    String report = errors.size() + " problem(s) in " + count + " " + what + ":\n  " + String.join("\n  ", errors);
    helper.fail(report);
  }
}
