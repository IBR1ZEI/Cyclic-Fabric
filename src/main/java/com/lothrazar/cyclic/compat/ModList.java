package com.lothrazar.cyclic.compat;

import net.fabricmc.loader.api.FabricLoader;

/** NeoForge ModList stand-in */
public class ModList {

  private static final ModList INSTANCE = new ModList();

  public static ModList get() {
    return INSTANCE;
  }

  public boolean isLoaded(String modid) {
    return FabricLoader.getInstance().isModLoaded(modid);
  }
}
