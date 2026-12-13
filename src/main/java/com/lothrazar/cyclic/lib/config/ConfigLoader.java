package com.lothrazar.cyclic.lib.config;

import net.fabricmc.loader.api.FabricLoader;

public class ConfigLoader {

  /** loads (creating if missing) config/{fileName} */
  public static void register(ModConfigSpec spec, String fileName) {
    spec.load(FabricLoader.getInstance().getConfigDir().resolve(fileName));
  }
}
