package com.lothrazar.cyclic.test.client;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import com.lothrazar.library.render.type.FakeBlockRenderTypes;
import com.lothrazar.library.render.type.FluidTankRenderType;
import com.lothrazar.library.render.type.LaserRenderType;
import com.lothrazar.library.render.type.LineRenderType;
import com.lothrazar.library.render.type.OverlayRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Draws one panel with every custom render type, with "Improved Transparency" off and on (screenshots
 * render-types-classic and render-types-improved). With the option on the game throws for a blended render type
 * without order-independent transparency pipelines. A stone wall hides the lower part of the panels: only the fluid
 * panel may disappear behind it.
 */
@SuppressWarnings("UnstableApiUsage")
public class RenderTypesClientGameTest implements FabricClientGameTest {

  private static final float PANEL = 1F;
  private static final float HEIGHT = 4F;
  private static final int LIGHT = 0xF000F0;

  private static volatile Vec3 corner;
  private static final AtomicInteger DRAWN = new AtomicInteger();

  @Override
  public void runTest(ClientGameTestContext context) {
    if (ClientTestFilter.skip(this)) {
      return;
    }
    LevelRenderEvents.COLLECT_SUBMITS.register(ctx -> {
      if (corner != null) {
        submitAll(ctx.submitNodeCollector(), ctx.poseStack(), corner);
      }
    });
    boolean before = context.computeOnClient(mc -> mc.options.improvedTransparency().get());
    try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
      singleplayer.getServer().runCommand("gamemode creative @a");
      singleplayer.getServer().runCommand("time set noon");
      singleplayer.getConnection().waitForChunksRender();
      BlockPos pos = singleplayer.getServer().computeOnServer(server -> {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        return player.blockPosition();
      });
      int x = pos.getX();
      int y = pos.getY();
      int z = pos.getZ();
      singleplayer.getServer().runCommand("fill %d %d %d %d %d %d stone".formatted(x - 8, y, z + 6, x + 8, y + 1, z + 6));
      singleplayer.getServer().runCommand("tp @a %d %d %d 0 0".formatted(x, y, z));
      singleplayer.getConnection().waitForClientboundPackets();
      singleplayer.getConnection().waitForChunksRender();
      corner = new Vec3(x + 7, y, z + 8);
      for (boolean improved : new boolean[] { false, true }) {
        context.runOnClient(mc -> mc.options.improvedTransparency().set(improved));
        singleplayer.getConnection().waitForChunksRender();
        DRAWN.set(0);
        context.waitTicks(5);
        if (DRAWN.get() == 0) {
          throw new AssertionError("no panel was drawn, improved transparency " + improved);
        }
        context.takeScreenshot(improved ? "render-types-improved" : "render-types-classic");
      }
    }
    finally {
      corner = null;
      context.runOnClient(mc -> mc.options.improvedTransparency().set(before));
    }
  }

  private static Map<String, RenderType> types() {
    Map<String, RenderType> types = new LinkedHashMap<>();
    types.put("fakeblock beam", FakeBlockRenderTypes.LASER_MAIN_BEAM);
    types.put("fakeblock", FakeBlockRenderTypes.FAKE_BLOCK);
    types.put("transparent colour", FakeBlockRenderTypes.TRANSPARENT_COLOUR);
    types.put("solid colour", FakeBlockRenderTypes.SOLID_COLOUR);
    types.put("lines", FakeBlockRenderTypes.TOMB_LINES);
    types.put("tomb lines", LineRenderType.tombLinesType());
    types.put("laser beam", LaserRenderType.LASER_MAIN_BEAM);
    types.put("laser additive", LaserRenderType.LASER_MAIN_ADDITIVE);
    types.put("laser core", LaserRenderType.LASER_MAIN_CORE);
    types.put("fluid", FluidTankRenderType.RESIZABLE);
    types.put("overlay", OverlayRenderType.overlayRenderer("cyclic_tests:overlay", Identifier.withDefaultNamespace("textures/block/stone.png")));
    return types;
  }

  private static void submitAll(SubmitNodeCollector collector, PoseStack poses, Vec3 at) {
    Vec3 camera = Minecraft.getInstance().gameRenderer.mainCamera().position();
    poses.pushPose();
    poses.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
    float left = 0;
    for (RenderType type : types().values()) {
      float x = left;
      boolean lines = type.primitiveTopology() == PrimitiveTopology.LINES;
      collector.submitCustomGeometry(poses, type, (pose, buffer) -> {
        if (lines) {
          line(buffer, pose, x, 0, x - PANEL, HEIGHT);
          line(buffer, pose, x - PANEL, 0, x, HEIGHT);
        }
        else {
          boolean textured = type != FakeBlockRenderTypes.SOLID_COLOUR && type != FakeBlockRenderTypes.TRANSPARENT_COLOUR;
          vertex(buffer, pose, x, 0, 0, 1, textured);
          vertex(buffer, pose, x - PANEL, 0, 1, 1, textured);
          vertex(buffer, pose, x - PANEL, HEIGHT, 1, 0, textured);
          vertex(buffer, pose, x, HEIGHT, 0, 0, textured);
        }
        DRAWN.incrementAndGet();
      });
      left -= PANEL * 1.25F;
    }
    poses.popPose();
  }

  private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v, boolean textured) {
    buffer.addVertex(pose, x, y, 0).setColor(0.2F, 0.6F, 1F, 0.5F);
    if (textured) {
      buffer.setUv(u, v).setLight(LIGHT);
    }
  }

  private static void line(VertexConsumer buffer, PoseStack.Pose pose, float x1, float y1, float x2, float y2) {
    float length = (float) Math.hypot(x2 - x1, y2 - y1);
    for (int end = 0; end < 2; end++) {
      buffer.addVertex(pose, end == 0 ? x1 : x2, end == 0 ? y1 : y2, 0).setColor(1F, 0F, 0F, 1F)
          .setNormal(pose, (x2 - x1) / length, (y2 - y1) / length, 0).setLineWidth(4F);
    }
  }
}
