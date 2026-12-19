package com.lothrazar.cyclic.test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/** Runs every /cyclic and /flib command as a player and checks what it changed. */
public class CommandGameTest {

  private static final Logger LOGGER = LoggerFactory.getLogger("cyclic-tests");
  private static final String OBJECTIVE = "cyclic_test";

  /** one run of a command: if it ran to the end, and the error messages it sent */
  private static class Run implements CommandSource {

    final List<String> messages = new ArrayList<>();
    boolean success;

    Run(CommandSourceStack source, PermissionSet permissions, String command) {
      source.getServer().getCommands().performPrefixedCommand(
          source.withSource(this).withPermission(permissions).withCallback((ok, result) -> success = ok), command);
    }

    @Override
    public void sendSystemMessage(Component message) {
      messages.add(message.getString());
    }

    @Override
    public boolean acceptsSuccess() {
      return true;
    }

    @Override
    public boolean acceptsFailure() {
      return true;
    }

    @Override
    public boolean shouldInformAdmins() {
      return false;
    }
  }

  /** runs commands for one player and collects what went wrong */
  private static class Session {

    final ServerPlayer player;
    final List<String> problems = new ArrayList<>();
    final List<String> commands = new ArrayList<>();

    Session(ServerPlayer player) {
      this.player = player;
    }

    void run(String command) {
      run(command, () -> true);
    }

    void run(String command, BooleanSupplier check) {
      commands.add(command);
      Run run = new Run(player.createCommandSourceStack(), PermissionSet.ALL_PERMISSIONS, command);
      if (!run.success) {
        problems.add("/" + command + " failed: " + run.messages);
      }
      else if (!check.getAsBoolean()) {
        problems.add("/" + command + " ran without the expected effect");
      }
    }
  }

  @GameTest
  public void runAll(GameTestHelper helper) {
    MinecraftServer server = helper.getLevel().getServer();
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    try {
      BlockPos home = helper.absolutePos(new BlockPos(1, 1, 1));
      player.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
      player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
      Session session = new Session(player);
      for (String root : new String[] { "cyclic", "flib" }) {
        health(session, root);
        hunger(session, root);
        hearts(session, root);
        attribute(session, root);
        scoreboard(session, root);
        session.run(root + " gamemode @s 0", () -> player.gameMode.getGameModeForPlayer() == GameType.SURVIVAL);
        session.run(root + " gamemode @s 1", () -> player.gameMode.getGameModeForPlayer() == GameType.CREATIVE);
      }
      cyclicOnly(session, home);
      flibOnly(session, home);
      helper.assertTrue(session.problems.isEmpty(), String.join("; ", session.problems));
      permissions(helper, session);
    }
    finally {
      server.getPlayerList().remove(player);
    }
    helper.succeed();
  }

  private static void health(Session s, String root) {
    s.run(root + " health set @s 10", () -> s.player.getHealth() == 10);
    s.run(root + " health add @s 4", () -> s.player.getHealth() == 14);
    s.run(root + " health factor @s 0.5", () -> s.player.getHealth() == 7);
    s.run(root + " health random @s 1 3", () -> s.player.getHealth() == 8 || s.player.getHealth() == 9);
  }

  private static void hunger(Session s, String root) {
    s.run(root + " hunger set @s 10", () -> s.player.getFoodData().getFoodLevel() == 10);
    s.run(root + " hunger add @s 4", () -> s.player.getFoodData().getFoodLevel() == 14);
    s.run(root + " hunger factor @s 0.5", () -> s.player.getFoodData().getFoodLevel() == 7);
    s.run(root + " hunger random @s 1 3", () -> s.player.getFoodData().getFoodLevel() == 1 || s.player.getFoodData().getFoodLevel() == 2);
  }

  private static void hearts(Session s, String root) {
    s.run(root + " hearts set @s 15", () -> s.player.getMaxHealth() == 30);
    s.run(root + " hearts add @s 4", () -> s.player.getMaxHealth() == 34);
    s.run(root + " hearts random @s 2 3", () -> s.player.getMaxHealth() == 36);
    // adds half of the base value: 20 + 10 + 4 + 2 base, then * 1.5
    s.run(root + " hearts factor @s 0.5", () -> s.player.getMaxHealth() == 54);
    s.run(root + " attribute minecraft:max_health reset @s", () -> s.player.getMaxHealth() == 20);
  }

  private static void attribute(Session s, String root) {
    String attribute = root + " attribute minecraft:luck ";
    s.run(attribute + "add @s 3", () -> s.player.getAttributeValue(Attributes.LUCK) == 3);
    s.run(attribute + "random @s 2 3", () -> s.player.getAttributeValue(Attributes.LUCK) == 5);
    s.run(attribute + "factor @s 1", () -> s.player.getAttributeValue(Attributes.LUCK) == 10);
    s.run(attribute + "reset @s", () -> s.player.getAttributeValue(Attributes.LUCK) == 0);
  }

  private static void scoreboard(Session s, String root) {
    s.run("scoreboard objectives add " + OBJECTIVE + " dummy");
    s.run("scoreboard objectives add " + OBJECTIVE + "_min dummy");
    s.run("scoreboard objectives add " + OBJECTIVE + "_max dummy");
    s.run(root + " scoreboard random @s 4 5 " + OBJECTIVE, () -> score(s) == 4);
    s.run(root + " scoreboard add @s 5 " + OBJECTIVE, () -> score(s) == 9);
    s.run(root + " scoreboard add * 1 " + OBJECTIVE, () -> score(s) == 10);
    s.run(root + " scoreboard test @s " + OBJECTIVE, () -> score(s) == 10);
    if (root.equals("cyclic")) {
      s.run("scoreboard players set @s " + OBJECTIVE + "_min 20");
      s.run("scoreboard players set @s " + OBJECTIVE + "_max 21");
      s.run("cyclic scoreboard orandom @s " + OBJECTIVE + "_min " + OBJECTIVE + "_max " + OBJECTIVE, () -> score(s) == 20);
    }
    for (String suffix : new String[] { "", "_min", "_max" }) {
      s.run("scoreboard objectives remove " + OBJECTIVE + suffix);
    }
  }

  private static int score(Session s) {
    var scoreboard = s.player.level().getServer().getScoreboard();
    return scoreboard.getOrCreatePlayerScore(s.player, scoreboard.getObjective(OBJECTIVE)).get();
  }

  private static void cyclicOnly(Session s, BlockPos home) {
    BlockPos other = home.east(2);
    s.run("cyclic home set @s %d %d %d".formatted(other.getX(), other.getY(), other.getZ()), () -> homeOf(s).equals(other));
    s.run("cyclic home teleport @s");
    s.run("cyclic home save @s", () -> homeOf(s).equals(s.player.blockPosition()));
    s.run("cyclic gethome");
    // the value is the no-gravity flag
    s.run("cyclic gravity set @s true", () -> s.player.isNoGravity());
    s.run("cyclic gravity toggle @s", () -> !s.player.isNoGravity());
    s.run("cyclic gravity random @s");
    s.run("cyclic gravity set @s false", () -> !s.player.isNoGravity());
    s.run("cyclic glowing set @s true", () -> s.player.hasGlowingTag());
    s.run("cyclic glowing toggle @s", () -> !s.player.hasGlowingTag());
    s.run("cyclic glowing random @s");
    s.run("cyclic dev nbt");
    s.run("cyclic dev tags");
    s.run("cyclic dev random 1 5");
    s.run("cyclic ping nether");
    s.run("cyclic ping here");
    s.run("cyclic todo add mine some diamonds");
    s.run("cyclic todo list");
    s.run("cyclic todo remove 0");
  }

  private static BlockPos homeOf(Session s) {
    return s.player.getRespawnConfig().respawnData().pos();
  }

  private static void flibOnly(Session s, BlockPos home) {
    s.run("flib help");
    s.run("flib debug itemheld nbt");
    s.run("flib debug itemheld tags");
    s.run("flib debug player @s info");
    s.run("flib tpx minecraft:overworld %d %d %d @s".formatted(home.getX(), home.getY(), home.getZ()));
  }

  /** the same commands without any permission: those for everyone run, the rest do not */
  private static void permissions(GameTestHelper helper, Session session) {
    List<String> open = new ArrayList<>();
    for (String command : session.commands) {
      if (command.startsWith("scoreboard ")) {
        continue;
      }
      if (new Run(session.player.createCommandSourceStack(), PermissionSet.NO_PERMISSIONS, command).success) {
        open.add(command);
      }
    }
    LOGGER.info("[command test] without op: {}", open);
    for (String command : open) {
      helper.assertTrue(!command.startsWith("cyclic gamemode") && !command.startsWith("flib gamemode") && !command.contains(" attribute "),
          "/" + command + " works without op");
    }
    helper.assertTrue(open.contains("flib help") && open.contains("cyclic todo list"), "commands for everyone are closed: " + open);
  }
}
