package com.lothrazar.cyclic.lib.util;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;

public class ServerLifecycleHooks {

  private static MinecraftServer server;

  public static void init() {
    ServerLifecycleEvents.SERVER_STARTING.register(s -> server = s);
    ServerLifecycleEvents.SERVER_STOPPED.register(s -> server = null);
  }

  public static MinecraftServer getCurrentServer() {
    return server;
  }
}
