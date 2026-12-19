package com.lothrazar.cyclic.registry;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.command.CommandGamemode;
import com.lothrazar.cyclic.command.CommandGetHome;
import com.lothrazar.cyclic.command.CommandGlowing;
import com.lothrazar.cyclic.command.CommandGravity;
import com.lothrazar.cyclic.command.CommandHealth;
import com.lothrazar.cyclic.command.CommandHome;
import com.lothrazar.cyclic.command.CommandHunger;
import com.lothrazar.cyclic.command.CommandNbt;
import com.lothrazar.cyclic.command.CommandNetherping;
import com.lothrazar.cyclic.command.CommandScoreboard;
import com.lothrazar.cyclic.command.CommandTask;
import com.lothrazar.library.util.AttributesUtil;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.lothrazar.cyclic.lib.event.SubscribeEvent;
import com.lothrazar.cyclic.lib.config.ModConfigSpec.BooleanValue;
import com.lothrazar.cyclic.lib.event.RegisterCommandsEvent;

import java.util.Random;

public class CommandRegistry {

  public static final Random RAND = new Random();
  private static final String FORK_RESET = "reset";
  private static final String FORK_FACTOR = "factor";
  private static final String FORK_ADD = "add";
  private static final String FORK_TP = "teleport"; //so far only home
  private static final String FORK_SAVE = "save"; //new SAVE: like set but its save-current. ie players current position
  private static final String FORK_SET = "set";
  private static final String FORK_TOGGLE = "toggle";
  private static final String FORK_RANDOM = "random";
  private static final String ARG_OBJECTIVE = "objective";
  private static final String ARG_TARGETS = "targets";
  private static final String ARG_ATTR = "attribute";
  private static final String ARG_MIN = "min";
  private static final String ARG_MAX = "max";
  private static final String ARG_VALUE = "value";
  private static final String ARG_PLAYER = "player";
  private static final int PERM_EVERYONE = 0; // no restrictions
  private static final int PERM_ELEVATED = 2; // player with perms/creative OR function OR command block

  public enum CyclicCommands {

    HOME, GETHOME, HEALTH, HUNGER, DEV, PING, TODO, HEARTS, GAMEMODE, GRAVITY, GLOWING, SCOREBOARD, ATTRIBUTE, STEPHEIGHT;
    //step height
    //does the file format thing, same as DatFile

    @Override
    public String toString() {
      return this.name().toLowerCase();
    }
  }

  public static BooleanValue COMMANDDEV;
  public static BooleanValue COMMANDGETHOME;
  public static BooleanValue COMMANDHEALTH;
  public static BooleanValue COMMANDHOME;
  public static BooleanValue COMMANDHUNGER;
  public static BooleanValue COMMANDPING;

  @SubscribeEvent
  public void onRegisterCommandsEvent(RegisterCommandsEvent event) {
    CommandDispatcher<CommandSourceStack> r = event.getDispatcher();
    r.register(LiteralArgumentBuilder.<CommandSourceStack>literal(ModCyclic.MODID)
            // cyclic home teleport @p
            // cyclic home reset @p
            // cyclic home save @p
            // cyclic home set @p x y z
            .then(Commands.literal(CyclicCommands.HOME.toString())
                .requires((p) -> {
                  return (COMMANDHOME.get() ? CommandPermissionLevels.LEVEL_GAMEMASTERS : CommandPermissionLevels.LEVEL_ALL).check(p.permissions());
                })
                .then(Commands.literal(FORK_TP)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .executes(x -> {
                          return CommandHome.executeTp(x, EntityArgument.getPlayers(x, ARG_PLAYER));
                        })))
                .then(Commands.literal(FORK_RESET)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .executes(x -> {
                          return CommandHome.executeReset(x, EntityArgument.getPlayers(x, ARG_PLAYER));
                        })))
                .then(Commands.literal(FORK_SET)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument("x", IntegerArgument.integer())
                            .then(Commands.argument("y", IntegerArgument.integer())
                                .then(Commands.argument("z", IntegerArgument.integer())
                                    .executes(x -> {
                                      return CommandHome.executeSetHome(x, EntityArgument.getPlayers(x, ARG_PLAYER), new BlockPos(IntegerArgument.getInteger(x, "x"), IntegerArgument.getInteger(x, "y"), IntegerArgument.getInteger(x, "z")));
                                    }))))))
                .then(Commands.literal(FORK_SAVE)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .executes(x -> {
                          return CommandHome.executeSaveHome(x, EntityArgument.getPlayers(x, ARG_PLAYER));
                        }))))
            //cyclic gethome   !! this is player only, not command block
            .then(Commands.literal(CyclicCommands.GETHOME.toString())
                .requires((p) -> {
                  return (COMMANDGETHOME.get() ? CommandPermissionLevels.LEVEL_GAMEMASTERS : CommandPermissionLevels.LEVEL_ALL).check(p.permissions());
                })
                .executes(x -> {
                  return CommandGetHome.execute(x);
                }))
            // cyclic health add @p -1
            // cyclic health random @p -2 2
            // cyclic health factor @p 0.8
            .then(Commands.literal(CyclicCommands.HEALTH.toString())
                .requires((p) -> {
                  return (COMMANDHEALTH.get() ? CommandPermissionLevels.LEVEL_GAMEMASTERS : CommandPermissionLevels.LEVEL_ALL).check(p.permissions());
                })
                .then(Commands.literal(FORK_SET)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_VALUE, FloatArgument.floatArg(0, 100F))
                            .executes(x -> {
                              return CommandHealth.executeSet(x, EntityArgument.getPlayers(x, ARG_PLAYER), FloatArgument.getFloat(x, ARG_VALUE));
                            }))))
                .then(Commands.literal(FORK_ADD)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_VALUE, IntegerArgument.integer())
                            .executes(x -> {
                              return CommandHealth.executeAdd(x, EntityArgument.getPlayers(x, ARG_PLAYER), IntegerArgument.getInteger(x, ARG_VALUE));
                            }))))
                .then(Commands.literal(FORK_FACTOR)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_VALUE, DoubleArgument.doubleArg(0, 10))
                            .executes(x -> {
                              return CommandHealth.executeFactor(x, EntityArgument.getPlayers(x, ARG_PLAYER), DoubleArgument.getDouble(x, ARG_VALUE));
                            }))))
                .then(Commands.literal(FORK_RANDOM)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_MIN, IntegerArgument.integer(-20, 20))
                            .then(Commands.argument(ARG_MAX, IntegerArgument.integer(-20, 20))
                                .executes(x -> {
                                  return CommandHealth.addRandom(x, EntityArgument.getPlayers(x, ARG_PLAYER), IntegerArgument.getInteger(x, ARG_MIN), IntegerArgument.getInteger(x, ARG_MAX));
                                }))))))
            // cyclic hearts add @p -1
            // cyclic hearts random @p -2 2
            // cyclic hearts factor @p 0.8
            .then(Commands.literal(CyclicCommands.HEARTS.toString())
                .requires((p) -> {
                  return (COMMANDHEALTH.get() ? CommandPermissionLevels.LEVEL_GAMEMASTERS : CommandPermissionLevels.LEVEL_ALL).check(p.permissions());
                })
                .then(Commands.literal(FORK_SET)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_VALUE, IntegerArgument.integer())
                            .executes(x -> {
                              return AttributesUtil.setHearts(EntityArgument.getPlayers(x, ARG_PLAYER), IntegerArgument.getInteger(x, ARG_VALUE));
                            }))))
                .then(Commands.literal(FORK_ADD)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_VALUE, IntegerArgument.integer())
                            .executes(x -> {
                              return AttributesUtil.add(Attributes.MAX_HEALTH, EntityArgument.getPlayers(x, ARG_PLAYER), IntegerArgument.getInteger(x, ARG_VALUE));
                            }))))
                .then(Commands.literal(FORK_FACTOR)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_VALUE, DoubleArgument.doubleArg(0, 10))
                            .executes(x -> {
                              return AttributesUtil.multiply(Attributes.MAX_HEALTH, EntityArgument.getPlayers(x, ARG_PLAYER), DoubleArgument.getDouble(x, ARG_VALUE));
                            }))))
                .then(Commands.literal(FORK_RANDOM)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_MIN, IntegerArgument.integer(-100, 100))
                            .then(Commands.argument(ARG_MAX, IntegerArgument.integer(-100, 100))
                                .executes(x -> {
                                  return AttributesUtil.addRandom(Attributes.MAX_HEALTH, EntityArgument.getPlayers(x, ARG_PLAYER), IntegerArgument.getInteger(x, ARG_MIN), IntegerArgument.getInteger(x, ARG_MAX));
                                }))))))
            //cyclic scoreboard random @p 4 9 <objective>
            //cyclic scoreboard add @p 5 <objective>
            //cyclic scoreboard test @p <objective>
            .then(Commands.literal(CyclicCommands.SCOREBOARD.toString())
                .requires((p) -> {
                  return (CommandPermissionLevels.LEVEL_GAMEMASTERS).check(p.permissions());
                })
                .then(Commands.literal(FORK_RANDOM)
                    .then(Commands.argument(ARG_TARGETS, ScoreHolderArgument.scoreHolders())
                        .then(Commands.argument(ARG_MIN, IntegerArgument.integer())
                            .then(Commands.argument(ARG_MAX, IntegerArgument.integer())
                                .then(Commands.argument(ARG_OBJECTIVE, StringArgument.greedyString())
                                    .executes(x -> {
                                      return CommandScoreboard.scoreboardRng(x, ScoreHolderArgument.getNames(x, ARG_TARGETS, ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD),
                                          ObjectiveArgument.getObjective(x, ARG_OBJECTIVE),
                                          IntegerArgument.getInteger(x, ARG_MIN),
                                          IntegerArgument.getInteger(x, ARG_MAX));
                                    }))))))
                //test:
                // scoreboard
                .then(Commands.literal("orandom")
                    .then(Commands.argument(ARG_TARGETS, ScoreHolderArgument.scoreHolders())
                        .then(Commands.argument("omin", StringArgument.string())
                            .then(Commands.argument("omax", StringArgument.string())
                                .then(Commands.argument(ARG_OBJECTIVE, StringArgument.string())
                                    .executes(x -> {
                                      return CommandScoreboard.scoreboardObjectiveRng(x, ScoreHolderArgument.getNames(x, ARG_TARGETS, ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD),
                                          ObjectiveArgument.getObjective(x, ARG_OBJECTIVE),
                                          ObjectiveArgument.getObjective(x, "omin"),
                                          ObjectiveArgument.getObjective(x, "omax"));
                                    }))))))
                .then(Commands.literal(FORK_ADD)
                    .then(Commands.argument(ARG_TARGETS, ScoreHolderArgument.scoreHolders())
                        .then(Commands.argument(ARG_VALUE, IntegerArgument.integer())
                            .then(Commands.argument(ARG_OBJECTIVE, ObjectiveArgument.objective())
                                .executes(x -> {
                                  return CommandScoreboard.scoreboardAdd(x, ScoreHolderArgument.getNames(x, ARG_TARGETS, ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD),
                                      ObjectiveArgument.getObjective(x, ARG_OBJECTIVE), IntegerArgument.getInteger(x, ARG_VALUE));
                                })))))
                .then(Commands.literal("test")
                    .then(Commands.argument(ARG_TARGETS, ScoreHolderArgument.scoreHolders())
                        .then(Commands.argument(ARG_OBJECTIVE, ObjectiveArgument.objective())
                            .executes(x -> {
                              return CommandScoreboard.scoreboardRngTest(x, ScoreHolderArgument.getNames(x, ARG_TARGETS, ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD),
                                  ObjectiveArgument.getObjective(x, ARG_OBJECTIVE));
                            })))))
            // /cyclic attributes minecraft:reach_distance add @p 3
            // /cyclic attributes minecraft:reach_distance random @p 3 8
            // /cyclic attributes minecraft:reach_distance reset @p
            .then(Commands.literal(CyclicCommands.ATTRIBUTE.toString()) //same as hearts but subcommand again instead of just number
                .requires((p) -> {
                  return (CommandPermissionLevels.LEVEL_GAMEMASTERS).check(p.permissions());
                })
                .then(Commands.argument(ARG_ATTR, ResourceArgument.resource(Registries.ATTRIBUTE))
                    .then(Commands.literal(FORK_ADD)
                        .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                            .then(Commands.argument(ARG_VALUE, IntegerArgument.integer(-10000, 10000))
                                .executes(x -> {
                                  return AttributesUtil.add(ResourceArgument.getResource(x, ARG_ATTR, Registries.ATTRIBUTE), EntityArgument.getPlayers(x, ARG_PLAYER), IntegerArgument.getInteger(x, ARG_VALUE));
                                }))))
                    .then(Commands.literal(FORK_RANDOM)
                        .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                            .then(Commands.argument(ARG_MIN, IntegerArgument.integer(-10000, 10000))
                                .then(Commands.argument(ARG_MAX, IntegerArgument.integer(-10000, 10000))
                                    .executes(x -> {
                                      return AttributesUtil.addRandom(ResourceArgument.getResource(x, ARG_ATTR, Registries.ATTRIBUTE), EntityArgument.getPlayers(x, ARG_PLAYER), IntegerArgument.getInteger(x, ARG_MIN), IntegerArgument.getInteger(x, ARG_MAX));
                                    })))))
                    .then(Commands.literal(FORK_FACTOR)
                        .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                            .then(Commands.argument(ARG_VALUE, DoubleArgument.doubleArg(0, 100))
                                .executes(x -> {
                                  return AttributesUtil.multiply(ResourceArgument.getResource(x, ARG_ATTR, Registries.ATTRIBUTE), EntityArgument.getPlayers(x, ARG_PLAYER), DoubleArgument.getDouble(x, ARG_VALUE));
                                }))))
                    .then(Commands.literal(FORK_RESET)
                        .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                            .executes(x -> {
                              return AttributesUtil.reset(ResourceArgument.getResource(x, ARG_ATTR, Registries.ATTRIBUTE), EntityArgument.getPlayers(x, ARG_PLAYER));
                            })))))
            // cyclic gamemode @p 1
            .then(Commands.literal(CyclicCommands.GAMEMODE.toString())
                .requires((p) -> {
                  return (CommandPermissionLevels.LEVEL_GAMEMASTERS).check(p.permissions());
                })
                .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                    .then(Commands.argument(ARG_VALUE, IntegerArgument.integer(0, 3))
                        .executes(x -> {
                          return CommandGamemode.executeGamemode(x, EntityArgument.getPlayers(x, ARG_PLAYER), IntegerArgument.getInteger(x, ARG_VALUE));
                        }))))
            //  cyclic gravity set @p true
            //  cyclic gravity random @p
            //  cyclic gravity toggle @p
            .then(Commands.literal(CyclicCommands.GRAVITY.toString())
                .requires((p) -> {
                  return (CommandPermissionLevels.LEVEL_GAMEMASTERS).check(p.permissions());
                })
                .then(Commands.literal(FORK_SET)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_VALUE, BooleanArgument.bool())
                            .executes(x -> {
                              return CommandGravity.executeGravity(x, EntityArgument.getPlayers(x, ARG_PLAYER), BooleanArgument.getBool(x, ARG_VALUE));
                            }))))
                .then(Commands.literal(FORK_RANDOM)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .executes(x -> {
                          return CommandGravity.executeRandom(x, EntityArgument.getPlayers(x, ARG_PLAYER));
                        })))
                .then(Commands.literal(FORK_TOGGLE)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .executes(x -> {
                          return CommandGravity.executeToggle(x, EntityArgument.getPlayers(x, ARG_PLAYER));
                        }))))
            //       /cyclic glowing random @p
            //       /cyclic glowing set @p false
            //       /cyclic glowing toggle @p
            .then(Commands.literal(CyclicCommands.GLOWING.toString())
                .requires((p) -> {
                  return (CommandPermissionLevels.LEVEL_GAMEMASTERS).check(p.permissions());
                })
                .then(Commands.literal(FORK_SET)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_VALUE, BooleanArgument.bool())
                            .executes(x -> {
                              return CommandGlowing.executeGlowing(x, EntityArgument.getPlayers(x, ARG_PLAYER), BooleanArgument.getBool(x, ARG_VALUE));
                            }))))
                .then(Commands.literal(FORK_RANDOM)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .executes(x -> {
                          return CommandGlowing.executeRandom(x, EntityArgument.getPlayers(x, ARG_PLAYER));
                        })))
                .then(Commands.literal(FORK_TOGGLE)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .executes(x -> {
                          return CommandGlowing.executeToggle(x, EntityArgument.getPlayers(x, ARG_PLAYER));
                        }))))
            //   /cyclic hunger add @p -4
            //   /cyclic hunger set @p -4
            //   /cyclic hunger random @p -4 9
            //   /cyclic hunger factor @p 0.5
            .then(Commands.literal(CyclicCommands.HUNGER.toString())
                .requires((p) -> {
                  return (COMMANDHUNGER.get() ? CommandPermissionLevels.LEVEL_GAMEMASTERS : CommandPermissionLevels.LEVEL_ALL).check(p.permissions());
                })
                .then(Commands.literal(FORK_FACTOR)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_VALUE, DoubleArgument.doubleArg(0, 10))
                            .executes(x -> {
                              return CommandHunger.executeFactor(x, EntityArgument.getPlayers(x, ARG_PLAYER), DoubleArgument.getDouble(x, ARG_VALUE));
                            }))))
                .then(Commands.literal(FORK_ADD)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_VALUE, IntegerArgument.integer(-20, 20))
                            .executes(x -> {
                              return CommandHunger.executeAdd(x, EntityArgument.getPlayers(x, ARG_PLAYER), IntegerArgument.getInteger(x, ARG_VALUE));
                            }))))
                .then(Commands.literal(FORK_SET)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_VALUE, IntegerArgument.integer(0, 20))
                            .executes(x -> {
                              return CommandHunger.executeSet(x, EntityArgument.getPlayers(x, ARG_PLAYER), IntegerArgument.getInteger(x, ARG_VALUE));
                            }))))
                .then(Commands.literal(FORK_RANDOM)
                    .then(Commands.argument(ARG_PLAYER, EntityArgument.players())
                        .then(Commands.argument(ARG_MIN, IntegerArgument.integer(-20, 20))
                            .then(Commands.argument(ARG_MAX, IntegerArgument.integer(-20, 20))
                                .executes(x -> {
                                  return CommandHunger.executeRandom(x, EntityArgument.getPlayers(x, ARG_PLAYER), IntegerArgument.getInteger(x, ARG_MIN), IntegerArgument.getInteger(x, ARG_MAX));
                                }))))))
            .then(Commands.literal(CyclicCommands.DEV.toString())
                .requires((p) -> {
                  return (COMMANDDEV.get() ? CommandPermissionLevels.LEVEL_GAMEMASTERS : CommandPermissionLevels.LEVEL_ALL).check(p.permissions());
                })
                .then(Commands.literal("nbt")
                    .executes(x -> {
                      return CommandNbt.executePrintNbt(x);
                    }))
                .then(Commands.literal("tags")
                    .executes(x -> {
                      return CommandNbt.executePrintTags(x);
                    }))
                .then(Commands.literal(FORK_RANDOM)
                    .then(Commands.argument(ARG_MIN, IntegerArgument.integer())
                        .then(Commands.argument(ARG_MAX, IntegerArgument.integer())
                            .executes(x -> {
                              return CommandRegistry.returnIntRng(
                                  IntegerArgument.getInteger(x, ARG_MIN),
                                  IntegerArgument.getInteger(x, ARG_MAX));
                            })))))
            .then(Commands.literal(CyclicCommands.PING.toString())
                .requires((p) -> {
                  return (COMMANDPING.get() ? CommandPermissionLevels.LEVEL_GAMEMASTERS : CommandPermissionLevels.LEVEL_ALL).check(p.permissions());
                })
                .then(Commands.literal("nether")
                    .executes(x -> {
                      return CommandNetherping.exeNether(x);
                    }))
                .then(Commands.literal("here")
                    .executes(x -> {
                      return CommandNetherping.execute(x);
                    })))
            .then(Commands.literal(CyclicCommands.TODO.toString())
                .requires((p) -> {
                  return (CommandPermissionLevels.LEVEL_ALL).check(p.permissions());
                })
                .then(Commands.literal(FORK_ADD)
                    .then(Commands.argument("arguments", StringArgument.greedyString())
                        .executes(x -> {
                          return CommandTask.add(x, StringArgument.getString(x, "arguments"));
                        })))
                .then(Commands.literal("remove")
                    .then(Commands.argument(ARG_VALUE, IntegerArgument.integer(0, 20))
                        .executes(x -> {
                          return CommandTask.remove(x, IntegerArgument.getInteger(x, ARG_VALUE));
                        })))
                .then(Commands.literal("list")
                    .executes(x -> {
                      return CommandTask.list(x);
                    })))
        //new commands here
    );
  }

  private static int returnIntRng(int min, int max) {
    return RAND.nextInt(min, max);
  }
}
