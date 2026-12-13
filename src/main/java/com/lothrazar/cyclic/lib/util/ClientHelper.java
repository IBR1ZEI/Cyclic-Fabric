package com.lothrazar.cyclic.lib.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

/** safe access to client-only state from common code */
public class ClientHelper {

  public static boolean hasShiftDown() {
    if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) {
      return false;
    }
    return Client.hasShiftDown();
  }

  private static class Client {

    static boolean hasShiftDown() {
      return net.minecraft.client.Minecraft.getInstance().hasShiftDown();
    }
  }
}
