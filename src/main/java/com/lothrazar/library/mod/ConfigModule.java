package com.lothrazar.library.mod;

import com.lothrazar.library.FutureLibMod;
import com.lothrazar.cyclic.lib.config.ModConfigSpec;
import com.lothrazar.cyclic.lib.config.ModConfigSpec.BooleanValue;
import com.lothrazar.cyclic.lib.config.ModConfigSpec.Builder;

public class ConfigModule {

  private static final ModConfigSpec CONFIG;
  public static BooleanValue ENABLE_COMMANDS;

  static {
    final Builder builder = new ModConfigSpec.Builder();
    builder.comment("General settings").push(FutureLibMod.MODID);
    ENABLE_COMMANDS = builder.comment("If true, the /flib command will be registered").define("command.enabled", true);
    builder.pop();
    CONFIG = builder.build();
  }

  public ConfigModule() {
    com.lothrazar.cyclic.lib.config.ConfigLoader.register(CONFIG, FutureLibMod.MODID + "-common.toml");
  }
}
