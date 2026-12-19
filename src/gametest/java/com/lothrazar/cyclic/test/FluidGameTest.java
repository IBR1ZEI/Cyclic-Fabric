package com.lothrazar.cyclic.test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import com.lothrazar.cyclic.ModCyclic;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonPrimitive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * How Cyclic fluids spread, dry up, fall, go in and out of buckets and act on entities, and which water waterlogs
 * Cyclic blocks. The expected values are what the 26.3 version does.
 */
public class FluidGameTest {

  private static final Logger LOGGER = LoggerFactory.getLogger("cyclic-tests");
  private static final String[] FLUIDS = { "biomass", "honey", "magma", "slime", "wax", "xpjuice" };
  private static final Set<String> WATER_FOR_ENTITIES = Set.of("biomass", "honey", "xpjuice");
  /** magma and slime push entities up, the rest let them sink */
  private static final Set<String> HOLDS_UP_ENTITIES = Set.of("magma", "slime");
  private static final int LAST = 7;
  private static final int CHANNEL_Z = 1;
  private static final int SHAFT_Z = 4;
  private static final int SHAFT_TOP = 4;
  /** long enough for slime, which moves one block per 30 ticks */
  private static final int SETTLE = 300;

  @GameTest(maxTicks = 2 * SETTLE + 20)
  public void spreadBiomass(GameTestHelper helper) {
    spread(helper, "biomass", "8 7 6 5 4 3", "8 8f 8f 8f");
  }

  @GameTest(maxTicks = 2 * SETTLE + 20)
  public void spreadHoney(GameTestHelper helper) {
    spread(helper, "honey", "8 7 6 5 4 3", "8 8f 8f 8f");
  }

  @GameTest(maxTicks = 2 * SETTLE + 20)
  public void spreadMagma(GameTestHelper helper) {
    spread(helper, "magma", "8 1 - - - -", "8 - - -");
  }

  @GameTest(maxTicks = 2 * SETTLE + 20)
  public void spreadSlime(GameTestHelper helper) {
    spread(helper, "slime", "8 6 4 2 - -", "8 - - -");
  }

  @GameTest(maxTicks = 2 * SETTLE + 20)
  public void spreadWax(GameTestHelper helper) {
    spread(helper, "wax", "8 7 6 5 4 3", "8 8f 8f 8f");
  }

  @GameTest(maxTicks = 2 * SETTLE + 20)
  public void spreadXpJuice(GameTestHelper helper) {
    spread(helper, "xpjuice", "8 7 6 5 4 3", "8 8f 8f 8f");
  }

  /** a source at the start of a closed channel, and one at the top of a shaft; both sources are removed later */
  private static void spread(GameTestHelper helper, String id, String expected, String expectedShaft) {
    fillStone(helper);
    List<BlockPos> channel = new ArrayList<>();
    for (int x = 1; x < LAST; x++) {
      channel.add(new BlockPos(x, 1, CHANNEL_Z));
    }
    List<BlockPos> shaft = new ArrayList<>();
    for (int y = SHAFT_TOP; y > 0; y--) {
      shaft.add(new BlockPos(1, y, SHAFT_Z));
    }
    channel.forEach(pos -> helper.setBlock(pos, Blocks.AIR));
    shaft.forEach(pos -> helper.setBlock(pos, Blocks.AIR));
    BlockState source = source(id);
    helper.setBlock(channel.getFirst(), source);
    helper.setBlock(shaft.getFirst(), source);
    helper.runAfterDelay(SETTLE, () -> {
      String channelLevels = levels(helper, id, channel);
      String shaftLevels = levels(helper, id, shaft);
      helper.assertTrue(channelLevels.equals(expected), id + " spreads as '" + channelLevels + "', expected '" + expected + "'");
      helper.assertTrue(shaftLevels.equals(expectedShaft), id + " falls as '" + shaftLevels + "', expected '" + expectedShaft + "'");
      helper.setBlock(channel.getFirst(), Blocks.AIR);
      helper.setBlock(shaft.getFirst(), Blocks.AIR);
    });
    helper.runAfterDelay(2 * SETTLE, () -> {
      String left = levels(helper, id, channel) + " / " + levels(helper, id, shaft);
      helper.assertTrue(left.equals("- - - - - - / - - - -"), id + " did not dry up: " + left);
      helper.succeed();
    });
  }

  private static void fillStone(GameTestHelper helper) {
    for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, LAST, SHAFT_TOP, SHAFT_Z + 1)) {
      helper.setBlock(pos.immutable(), Blocks.STONE);
    }
  }

  /** the amount in each position, with f for falling; - is empty and ! another fluid */
  private static String levels(GameTestHelper helper, String id, List<BlockPos> positions) {
    List<String> levels = new ArrayList<>();
    for (BlockPos pos : positions) {
      BlockState state = helper.getBlockState(pos);
      FluidState fluid = state.getFluidState();
      if (fluid.isEmpty()) {
        levels.add("-");
      }
      else if (!state.is(source(id).getBlock())) {
        levels.add("!");
      }
      else {
        levels.add(fluid.getAmount() + (state.getValue(LiquidBlock.LEVEL) >= 8 ? "f" : ""));
      }
    }
    return String.join(" ", levels);
  }

  @GameTest
  public void buckets(GameTestHelper helper) {
    BlockPos pos = new BlockPos(1, 1, 1);
    helper.setBlock(pos.below(), Blocks.STONE);
    BlockPos at = helper.absolutePos(pos);
    Player player = helper.makeMockPlayer(GameType.SURVIVAL);
    for (String id : FLUIDS) {
      Item bucket = BuiltInRegistries.ITEM.getValue(cyclic(id + "_bucket"));
      helper.assertTrue(((BucketItem) bucket).emptyContents(player, helper.getLevel(), at, null), id + " bucket was not emptied");
      BlockState placed = helper.getBlockState(pos);
      helper.assertTrue(placed == source(id), id + " bucket placed " + placed);
      ItemStack picked = ((LiquidBlock) placed.getBlock()).pickupBlock(player, helper.getLevel(), at, placed);
      helper.assertTrue(picked.is(bucket), id + " was picked up as " + picked);
      helper.assertTrue(helper.getBlockState(pos).isAir(), id + " source is still there");
      BlockState flowing = source(id).setValue(LiquidBlock.LEVEL, 1);
      helper.setBlock(pos, flowing);
      ItemStack fromFlowing = ((LiquidBlock) flowing.getBlock()).pickupBlock(player, helper.getLevel(), at, flowing);
      helper.assertTrue(fromFlowing.isEmpty(), "flowing " + id + " was picked up as " + fromFlowing);
      helper.setBlock(pos, Blocks.AIR);
    }
    helper.succeed();
  }

  /** pigs dropped into a shaft with two blocks of each fluid */
  @GameTest(maxTicks = 80)
  public void entities(GameTestHelper helper) {
    for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, LAST, 3, 6)) {
      helper.setBlock(pos.immutable(), Blocks.STONE);
    }
    List<Pig> pigs = new ArrayList<>();
    for (int i = 0; i < FLUIDS.length; i++) {
      // 2 blocks apart: pigs are narrower than a block and do not touch
      BlockPos bottom = new BlockPos(1 + 2 * (i % 3), 1, 1 + 2 * (i / 3));
      helper.setBlock(bottom, source(FLUIDS[i]));
      helper.setBlock(bottom.above(), source(FLUIDS[i]));
      helper.setBlock(bottom.above(2), Blocks.AIR);
      Pig pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, Vec3.atBottomCenterOf(bottom.above(4)));
      pigs.add(pig);
    }
    helper.runAfterDelay(60, () -> {
      double floor = helper.absoluteVec(new Vec3(0, 1, 0)).y;
      for (int i = 0; i < FLUIDS.length; i++) {
        Pig pig = pigs.get(i);
        String id = FLUIDS[i];
        double height = pig.getY() - floor;
        String seen = "pig in %s: water %s, lava %s, height %.2f".formatted(id, pig.isInWater(), pig.isInLava(), height);
        LOGGER.info("[fluid test] {}", seen);
        helper.assertTrue(pig.isInWater() == WATER_FOR_ENTITIES.contains(id) && !pig.isInLava(), seen);
        helper.assertTrue(HOLDS_UP_ENTITIES.contains(id) ? height > 1 : height < 0.1, seen);
      }
      helper.succeed();
    });
  }

  /** every Cyclic block that can hold water takes it from a source only */
  @GameTest
  public void waterlogging(GameTestHelper helper) {
    BlockPos pos = new BlockPos(1, 1, 1);
    helper.setBlock(pos.below(), Blocks.STONE);
    Player player = helper.makeMockPlayer(GameType.CREATIVE);
    List<String> fromSource = new ArrayList<>();
    List<String> fromFlowing = new ArrayList<>();
    for (Block block : BuiltInRegistries.BLOCK) {
      Identifier id = BuiltInRegistries.BLOCK.getKey(block);
      if (!id.getNamespace().equals(ModCyclic.MODID) || !block.defaultBlockState().hasProperty(BlockStateProperties.WATERLOGGED)
          || !(block.asItem() instanceof BlockItem)) {
        continue;
      }
      if (placedWet(helper, player, block, pos, 0)) {
        fromSource.add(id.getPath());
      }
      if (placedWet(helper, player, block, pos, 1)) {
        fromFlowing.add(id.getPath());
      }
    }
    LOGGER.info("[fluid test] waterlogged in a source {}, in flowing water {}", fromSource, fromFlowing);
    helper.assertTrue(!fromSource.isEmpty(), "no block was waterlogged in a water source");
    helper.assertTrue(fromFlowing.isEmpty(), "waterlogged in flowing water: " + fromFlowing);
    helper.succeed();
  }

  private static boolean placedWet(GameTestHelper helper, Player player, Block block, BlockPos pos, int waterLevel) {
    helper.setBlock(pos, Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, waterLevel));
    BlockPos at = helper.absolutePos(pos);
    ItemStack stack = new ItemStack(block);
    player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    ((BlockItem) block.asItem()).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack,
        new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
    BlockState placed = helper.getBlockState(pos);
    helper.setBlock(pos, Blocks.AIR);
    return placed.is(block) && placed.getValue(BlockStateProperties.WATERLOGGED);
  }

  /** ids of the separate flowing fluids of older versions, read the way a chunk reads its scheduled ticks */
  @GameTest
  public void oldFlowingIds(GameTestHelper helper) {
    for (String id : FLUIDS) {
      Fluid fluid = BuiltInRegistries.FLUID.getValue(cyclic(id));
      Fluid old = BuiltInRegistries.FLUID.byNameCodec().parse(JsonOps.INSTANCE, new JsonPrimitive(cyclic(id + "_flowing").toString())).result().orElse(null);
      helper.assertTrue(old == fluid, id + "_flowing is read as " + old);
    }
    helper.succeed();
  }

  private static BlockState source(String id) {
    return BuiltInRegistries.BLOCK.getValue(cyclic(id + "_block")).defaultBlockState();
  }

  private static Identifier cyclic(String path) {
    return Identifier.fromNamespaceAndPath(ModCyclic.MODID, path);
  }
}
