package com.lothrazar.cyclic.test.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

// Smoke test for the client test setup: the game starts with Cyclic, a world opens and renders.
@SuppressWarnings("UnstableApiUsage")
public class SmokeClientGameTest implements FabricClientGameTest {

  @Override
  public void runTest(ClientGameTestContext context) {
    if (ClientTestFilter.skip(this)) {
      return;
    }
    try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
      singleplayer.getConnection().waitForChunksRender();
      context.takeScreenshot("cyclic-smoke-world");
    }
  }
}
