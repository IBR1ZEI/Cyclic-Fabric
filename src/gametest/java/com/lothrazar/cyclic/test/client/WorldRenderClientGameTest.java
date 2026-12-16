package com.lothrazar.cyclic.test.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.block.TileBlockEntityCyclic;
import com.lothrazar.cyclic.registry.BlockRegistry;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

/**
 * Places every Cyclic block and every Cyclic source fluid in rows and takes a screenshot of each row, so block
 * entity renderers and fluid rendering run on the real client (world-row-N). Then saves the world, opens it
 * again and checks that every block, its block entity and the items in a crate are still there.
 */
@SuppressWarnings("UnstableApiUsage")
public class WorldRenderClientGameTest implements FabricClientGameTest {

  private static final int PER_ROW = 10;
  private static final int SPACING = 2;
  private static final int ROW_GAP = 4;
  private static final int CRATE_DIAMONDS = 5;

  /** What is at a position just before the world is saved. */
  private record Placed(String block, boolean hasBlockEntity) {}

  @Override
  public void runTest(ClientGameTestContext context) {
    if (ClientTestFilter.skip(this)) {
      return;
    }
    TestWorldSave save;
    Map<BlockPos, Placed> expected;
    BlockPos crate;
    try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
      save = singleplayer.getWorldSave();
      singleplayer.getServer().runCommand("gamemode creative @a");
      singleplayer.getConnection().waitForChunksRender();
      BlockPos origin = singleplayer.getServer().computeOnServer(server -> player(server).blockPosition().south(6));
      // rows of blocks, then one row of fluids set into the ground so they stay one block pools
      List<List<BlockPos>> rows = singleplayer.getServer().computeOnServer(server -> placeAll(level(server), origin));
      crate = rows.getFirst().getFirst().west(2);
      BlockPos cratePos = crate;
      singleplayer.getServer().runOnServer(server -> {
        ServerLevel level = level(server);
        level.setBlock(cratePos, BlockRegistry.CRATE.get().defaultBlockState(), Block.UPDATE_ALL);
        if (level.getBlockEntity(cratePos) instanceof TileBlockEntityCyclic tile) {
          tile.getItemHandler(null).insertItem(0, new ItemStack(Items.DIAMOND, CRATE_DIAMONDS), false);
          tile.setChanged();
        }
      });
      for (int i = 0; i < rows.size(); i++) {
        List<BlockPos> row = rows.get(i);
        BlockPos first = row.getFirst();
        BlockPos last = row.getLast();
        double centerX = (first.getX() + last.getX()) / 2.0 + 0.5;
        int z = first.getZ();
        int y = first.getY();
        singleplayer.getServer().runCommand(String.format(Locale.ROOT, "tp @a %.1f %d %d facing %.1f %d %d",
            centerX, y + 3, z - 9, centerX, y, z));
        singleplayer.getConnection().waitForChunksRender();
        context.waitTicks(5);
        context.takeScreenshot("world-row-" + i);
      }
      // stop block entities and random ticks so the snapshot is what gets saved
      singleplayer.getServer().runCommand("tick freeze");
      expected = singleplayer.getServer().computeOnServer(server -> snapshot(level(server), rows, cratePos));
    }
    List<String> problems = new ArrayList<>();
    try (TestSingleplayerContext singleplayer = save.open()) {
      singleplayer.getServer().runCommand("tick freeze");
      singleplayer.getConnection().waitForChunksRender();
      BlockPos cratePos = crate;
      singleplayer.getServer().runOnServer(server -> {
        ServerLevel level = level(server);
        expected.forEach((pos, placed) -> {
          BlockState state = level.getBlockState(pos);
          String now = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
          if (!now.equals(placed.block())) {
            problems.add(pos.toShortString() + ": was " + placed.block() + ", after reopening " + now);
          }
          else if (placed.hasBlockEntity() && level.getBlockEntity(pos) == null) {
            problems.add(pos.toShortString() + ": " + placed.block() + " lost its block entity after reopening");
          }
        });
        if (level.getBlockEntity(cratePos) instanceof TileBlockEntityCyclic tile) {
          ItemStack inSlot = tile.getItemHandler(null).getStackInSlot(0);
          if (inSlot.getItem() != Items.DIAMOND || inSlot.getCount() != CRATE_DIAMONDS) {
            problems.add("crate: expected " + CRATE_DIAMONDS + " diamonds in slot 0 after reopening, found " + inSlot);
          }
        }
        else {
          problems.add("crate: no crate block entity after reopening");
        }
      });
      singleplayer.getServer().runCommand("tick unfreeze");
      context.takeScreenshot("world-reopened");
    }
    if (!problems.isEmpty()) {
      throw new AssertionError(problems.size() + " problem(s) after reopening the world:\n  " + String.join("\n  ", problems));
    }
  }

  private static List<List<BlockPos>> placeAll(ServerLevel level, BlockPos origin) {
    List<BlockState> states = new ArrayList<>();
    BuiltInRegistries.BLOCK.stream()
        .filter(b -> BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals(ModCyclic.MODID))
        // fluid blocks get their own contained row below
        .filter(b -> !(b instanceof LiquidBlock))
        .forEach(b -> states.add(b.defaultBlockState()));
    List<BlockState> fluids = new ArrayList<>();
    for (Fluid fluid : BuiltInRegistries.FLUID) {
      if (BuiltInRegistries.FLUID.getKey(fluid).getNamespace().equals(ModCyclic.MODID) && fluid.defaultFluidState().isSource()) {
        fluids.add(fluid.defaultFluidState().createLegacyBlock());
      }
    }
    List<List<BlockPos>> rows = new ArrayList<>();
    int rowIndex = 0;
    for (int start = 0; start < states.size(); start += PER_ROW) {
      rows.add(placeRow(level, origin.south(rowIndex++ * ROW_GAP), states.subList(start, Math.min(start + PER_ROW, states.size()))));
    }
    if (!fluids.isEmpty()) {
      List<BlockPos> row = placeRow(level, origin.south(rowIndex * ROW_GAP), fluids);
      // a glass ring keeps each source a single block, so the screenshot shows one pool per fluid
      for (BlockPos pos : row) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
          level.setBlock(pos.relative(side), Blocks.GLASS.defaultBlockState(), Block.UPDATE_ALL);
        }
      }
      rows.add(row);
    }
    return rows;
  }

  private static List<BlockPos> placeRow(ServerLevel level, BlockPos start, List<BlockState> states) {
    List<BlockPos> row = new ArrayList<>();
    for (int i = 0; i < states.size(); i++) {
      BlockPos pos = start.east(i * SPACING);
      level.setBlock(pos, states.get(i), Block.UPDATE_ALL);
      row.add(pos);
    }
    return row;
  }

  private static Map<BlockPos, Placed> snapshot(ServerLevel level, List<List<BlockPos>> rows, BlockPos crate) {
    Map<BlockPos, Placed> map = new LinkedHashMap<>();
    for (List<BlockPos> row : rows) {
      for (BlockPos pos : row) {
        map.put(pos, placed(level, pos));
      }
    }
    map.put(crate, placed(level, crate));
    return map;
  }

  private static Placed placed(ServerLevel level, BlockPos pos) {
    BlockEntity be = level.getBlockEntity(pos);
    return new Placed(BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).toString(), be != null);
  }

  private static ServerLevel level(MinecraftServer server) {
    return player(server).level();
  }

  private static ServerPlayer player(MinecraftServer server) {
    return server.getPlayerList().getPlayers().getFirst();
  }
}
