package com.lothrazar.cyclic.test.client;

import java.util.ArrayList;
import java.util.List;
import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.block.cable.CableBase;
import com.lothrazar.cyclic.block.cable.EnumConnectType;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Opens the screen of every Cyclic block whose block entity is a menu provider, and of every item that opens a
 * screen, the way a player would (block use, item use). Each screen is rendered and saved as a screenshot
 * named gui-<id>. A screen that does not open is reported; a screen that throws while rendering crashes the
 * client and fails the run.
 */
@SuppressWarnings("UnstableApiUsage")
public class ScreensClientGameTest implements FabricClientGameTest {

  private static final int OPEN_TIMEOUT_TICKS = 40;

  /** Items that open a screen on use, and whether the player has to sneak for it. */
  private record ItemScreen(String path, boolean sneak) {}

  private static final List<ItemScreen> ITEM_SCREENS = List.of(
      new ItemScreen("crafting_bag", false),
      new ItemScreen("crafting_stick", false),
      new ItemScreen("storage_bag", false),
      new ItemScreen("ender_book", false),
      new ItemScreen("ender_bag", false),
      new ItemScreen("filter_data", false),
      new ItemScreen("lunchbox", true),
      new ItemScreen("inventory_cake", true));

  @Override
  public void runTest(ClientGameTestContext context) {
    if (ClientTestFilter.skip(this)) {
      return;
    }
    List<String> problems = new ArrayList<>();
    int opened = 0;
    try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
      singleplayer.getServer().runCommand("gamemode creative @a");
      singleplayer.getConnection().waitForChunksRender();
      BlockPos pos = singleplayer.getServer().computeOnServer(server -> player(server).blockPosition().east(2));
      List<Block> blocks = singleplayer.getServer().computeOnServer(server -> BuiltInRegistries.BLOCK.stream()
          .filter(b -> BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals(ModCyclic.MODID))
          .toList());
      for (Block block : blocks) {
        String id = BuiltInRegistries.BLOCK.getKey(block).toString();
        boolean hasMenu = singleplayer.getServer().computeOnServer(server -> {
          ServerPlayer player = player(server);
          ServerLevel level = player.level();
          level.setBlock(pos, placedState(block), Block.UPDATE_ALL);
          if (!(level.getBlockEntity(pos) instanceof MenuProvider)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            return false;
          }
          return true;
        });
        if (!hasMenu) {
          continue;
        }
        // menus read their block entity on the client, so it has to arrive before the screen does
        context.waitFor(mc -> mc.level != null && mc.level.getBlockState(pos).getBlock() == block && mc.level.getBlockEntity(pos) != null);
        singleplayer.getServer().runOnServer(server -> {
          ServerPlayer player = player(server);
          ServerLevel level = player.level();
          BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
          // same order as ServerPlayerGameMode.useItemOn with an empty main hand
          BlockState state = level.getBlockState(pos);
          InteractionResult result = state.useItemOn(ItemStack.EMPTY, level, player, InteractionHand.MAIN_HAND, hit);
          if (result instanceof InteractionResult.TryEmptyHandInteraction) {
            state.useWithoutItem(level, player, hit);
          }
        });
        if (openAndCapture(context, singleplayer, id, problems)) {
          opened++;
        }
        singleplayer.getServer().runOnServer(server -> player(server).level().setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL));
        // let the client drop the old block entity from its rendered sections before the next block takes the spot
        context.waitFor(mc -> mc.level != null && mc.level.getBlockState(pos).isAir());
        singleplayer.getConnection().waitForChunksRender();
      }
      for (ItemScreen entry : ITEM_SCREENS) {
        Identifier key = Identifier.fromNamespaceAndPath(ModCyclic.MODID, entry.path());
        String id = key.toString();
        Item item = BuiltInRegistries.ITEM.getOptional(key).orElse(null);
        if (item == null) {
          problems.add(id + ": item is not registered");
          continue;
        }
        singleplayer.getServer().runOnServer(server -> player(server).setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item)));
        // item menus read the held stack on the client, so it has to arrive before the screen does
        context.waitFor(mc -> mc.player != null && mc.player.getMainHandItem().getItem() == item);
        singleplayer.getServer().runOnServer(server -> {
          ServerPlayer player = player(server);
          ItemStack stack = player.getMainHandItem();
          if (entry.sneak()) {
            player.setPose(Pose.CROUCHING);
          }
          stack.use(player.level(), player, InteractionHand.MAIN_HAND);
          player.setPose(Pose.STANDING);
        });
        if (openAndCapture(context, singleplayer, id, problems)) {
          opened++;
        }
        singleplayer.getServer().runOnServer(server -> player(server).setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY));
      }
    }
    if (opened == 0) {
      problems.add("no screen opened at all");
    }
    if (!problems.isEmpty()) {
      throw new AssertionError(problems.size() + " screen problem(s), " + opened + " screen(s) opened:\n  " + String.join("\n  ", problems));
    }
  }

  /** Waits for a container screen, saves a screenshot and closes it. Returns false and records a problem if none opened. */
  private static boolean openAndCapture(ClientGameTestContext context, TestSingleplayerContext singleplayer, String id, List<String> problems) {
    singleplayer.getConnection().waitForClientboundPackets();
    try {
      context.waitFor(mc -> mc.gui.screen() instanceof AbstractContainerScreen<?>, OPEN_TIMEOUT_TICKS);
    }
    catch (AssertionError e) {
      String screen = context.computeOnClient(mc -> mc.gui.screen() == null ? "none" : mc.gui.screen().getClass().getName());
      problems.add(id + ": no container screen opened (current screen: " + screen + ")");
      context.runOnClient(mc -> mc.gui.setScreen(null));
      return false;
    }
    // let widgets and synced data settle for a couple of frames
    context.waitTicks(2);
    context.takeScreenshot("gui-" + id.replace(':', '-'));
    context.runOnClient(mc -> mc.player.closeContainer());
    context.waitForScreen(null);
    singleplayer.getConnection().waitForServerboundPackets();
    return true;
  }

  /** Item and fluid pipes open their screen only when a side extracts, so give them one. */
  private static BlockState placedState(Block block) {
    BlockState state = block.defaultBlockState();
    EnumProperty<EnumConnectType> down = CableBase.FACING_TO_PROPERTY_MAP.get(Direction.DOWN);
    if (block instanceof CableBase && state.hasProperty(down)) {
      state = state.setValue(down, EnumConnectType.CABLE);
    }
    return state;
  }

  private static ServerPlayer player(MinecraftServer server) {
    return server.getPlayerList().getPlayers().getFirst();
  }
}
