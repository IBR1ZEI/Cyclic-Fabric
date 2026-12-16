package com.lothrazar.library.util;

import net.minecraft.client.renderer.SubmitNodeCollector;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.joml.Matrix4f;
import com.lothrazar.library.data.Model3D;
import com.lothrazar.library.render.RenderResizableCuboid;
import com.lothrazar.library.render.type.FakeBlockRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import com.lothrazar.cyclic.lib.fluids.FluidStack;

/**
 * legacy ref https://www.minecraftforge.net/forum/topic/79556-1151-rendering-block-manually-clientside/?tab=comments#comment-379808
 */
public class RenderBlockUtils {

  // Replace various usages of this with the getter for calculating glow light, at least if we end up making it only
  // effect block light for the glow rather than having it actually become full light
  public static final int FULL_LIGHT = 0xF000F0;

  public static void renderCube(Matrix4f matrix, VertexConsumer builder, BlockPos pos, Color color, float alpha) {
    float red = color.getRed() / 255f, green = color.getGreen() / 255f, blue = color.getBlue() / 255f;
    float startX = 0, startY = 0, startZ = -1, endX = 1, endY = 1, endZ = 0;
    //RenderTypes used here (FakeBlockRenderTypes.SOLID_COLOUR / TOMB_LINES) declare
    //POSITION_COLOR_TEX_LIGHTMAP, so each vertex must also supply UV0 + UV2 or BufferBuilder
    //rejects it with "Missing elements in vertex: UV0, UV2".
    //down
    addCubeVertex(builder, matrix, startX, startY, startZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, endX, startY, startZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, endX, startY, endZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, startX, startY, endZ, red, green, blue, alpha);
    //up
    addCubeVertex(builder, matrix, startX, endY, startZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, startX, endY, endZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, endX, endY, endZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, endX, endY, startZ, red, green, blue, alpha);
    //east
    addCubeVertex(builder, matrix, startX, startY, startZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, startX, endY, startZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, endX, endY, startZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, endX, startY, startZ, red, green, blue, alpha);
    //west
    addCubeVertex(builder, matrix, startX, startY, endZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, endX, startY, endZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, endX, endY, endZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, startX, endY, endZ, red, green, blue, alpha);
    //south
    addCubeVertex(builder, matrix, endX, startY, startZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, endX, endY, startZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, endX, endY, endZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, endX, startY, endZ, red, green, blue, alpha);
    //north
    addCubeVertex(builder, matrix, startX, startY, startZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, startX, startY, endZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, startX, endY, endZ, red, green, blue, alpha);
    addCubeVertex(builder, matrix, startX, endY, startZ, red, green, blue, alpha);
  }

  private static void addCubeVertex(VertexConsumer builder, Matrix4f matrix, float x, float y, float z, float r, float g, float b, float a) {
    //SOLID_COLOUR is QUADS with the lines shader; normal is required by the shader.
    //For face quads a +Y normal is fine (faces are colored fills, not widened lines).
    builder.addVertex(matrix, x, y, z).setColor(r, g, b, a).setNormal(0f, 1f, 0f);
  }

  /**
   * This block-rendering function from direwolf20 MIT open source project https://github.com/Direwolf20-MC/BuildingGadgets/blob/1.15/LICENSE.md
   */
  public static void renderModelBrightnessColorQuads(PoseStack.Pose matrixEntry, VertexConsumer builder, float red, float green, float blue, float alpha,
      List<BakedQuad> quads, int combinedLights, int combinedOverlay) {
    QuadInstance instance = new QuadInstance();
    instance.setLightCoords(combinedLights);
    instance.setOverlayCoords(combinedOverlay);
    for (BakedQuad quad : quads) {
      float r = quad.materialInfo().isTinted() ? red : 1f;
      float g = quad.materialInfo().isTinted() ? green : 1f;
      float b = quad.materialInfo().isTinted() ? blue : 1f;
      instance.setColor(ARGB.color((int) (alpha * 255f), (int) (r * 255f), (int) (g * 255f), (int) (b * 255f)));
      builder.putBakedQuad(matrixEntry, quad, instance);
    }
  }

  /**
   * Used for in-world fluid rendering Source reference from MIT open source https://github.com/mekanism/Mekanism/tree/1.15x
   * <p>
   * https://github.com/mekanism/Mekanism/blob/1.15x/LICENSE
   * <p>
   * See MekanismRenderer.
   **/
  public static void renderObject(Model3D object, PoseStack matrix, VertexConsumer buffer, int argb, int light) {
    if (object != null) {
      RenderResizableCuboid.INSTANCE.renderCube(object, matrix, buffer, argb, light);
    }
  }

  /**
   * 26.2: deferred version of {@link #renderObject} for BlockEntityRenderers (no immediate buffers any more).
   * The cuboid is drawn later with a copy of the current pose.
   */
  public static void submitObject(SubmitNodeCollector collector, PoseStack matrix, net.minecraft.client.renderer.rendertype.RenderType renderType,
      Model3D object, int argb, int light) {
    if (object == null) {
      return;
    }
    collector.submitCustomGeometry(matrix, renderType, (pose, buffer) -> {
      PoseStack local = new PoseStack();
      local.last().set(pose);
      RenderResizableCuboid.INSTANCE.renderCube(object, local, buffer, argb, light);
    });
  }

  /**
   * used for fluid in-world render lighting
   *
   * @param light
   * @param fluid
   * @return
   */
  public static int calculateGlowLight(int light, FluidStack fluid) {
    return fluid.isEmpty() ? light
        : calculateGlowLight(light,
            net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes.getLuminance(fluid.toVariant()));
  }

  public static int calculateGlowLight(int light, int glow) {
    if (glow >= 15) {
      return FULL_LIGHT;
    }
    int blockLight = LightCoordsUtil.block(light);
    int skyLight = LightCoordsUtil.sky(light);
    return LightCoordsUtil.pack(Math.max(blockLight, glow), Math.max(skyLight, glow));
  }

  @Deprecated
  public static int getColorARGB(FluidStack fluidStack, float fluidScale) {
    if (fluidStack.isEmpty()) {
      return -1;
    }
    return getColorARGB(fluidStack);
  }

  // 26.1 port: IClientFluidTypeExtensions#getTintColor was removed. Fluid tint is now provided by
  // the fluid's baked FluidModel's FluidTintSource (same model FluidRenderMap resolves sprites from).
  public static int getColorARGB(FluidStack fluidStack) {
    if (fluidStack.isEmpty()) {
      return -1;
    }
    return net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering.getColor(fluidStack.toVariant());
  }

  public static float getRed(int color) {
    return (color >> 16 & 0xFF) / 255.0F;
  }

  public static float getGreen(int color) {
    return (color >> 8 & 0xFF) / 255.0F;
  }

  public static float getBlue(int color) {
    return (color & 0xFF) / 255.0F;
  }

  public static float getAlpha(int color) {
    return (color >> 24 & 0xFF) / 255.0F;
  }

  public static BlockHitResult getLookingAt(Player player, int range) {
    return (BlockHitResult) player.pick(range, 0F, false);
  }

  /**
   * One deferred geometry node
   * for the whole shape, positioned by the BER pose (origin = tile position, camera transform applied by vanilla).
   */
  public static void submitOutline(SubmitNodeCollector collector, PoseStack matrix, BlockPos view, List<BlockPos> coords, float scale, Color color) {
    if (coords == null || coords.isEmpty()) {
      return;
    }
    final List<BlockPos> copy = new ArrayList<>(coords);
    final float ctr = (1 - scale) / 2;
    collector.submitCustomGeometry(matrix, FakeBlockRenderTypes.SOLID_COLOUR, (pose, builder) -> {
      for (BlockPos e : copy) {
        if (e == null) {
          continue;
        }
        Matrix4f m = new Matrix4f(pose.pose())
            .translate(e.getX() - view.getX() + ctr - 0.005f, e.getY() - view.getY() + ctr - 0.005f, e.getZ() - view.getZ() + ctr - 0.005f)
            .scale(scale)
            .rotateY((float) Math.toRadians(-90.0));
        renderCube(m, builder, e, color, .125F);
      }
    });
  }

  public static void submitOutline(SubmitNodeCollector collector, PoseStack matrix, BlockPos view, BlockPos pos, float scale, Color color) {
    List<BlockPos> coords = new ArrayList<>();
    coords.add(pos);
    submitOutline(collector, matrix, view, coords, scale, color);
  }

  /**
   * Wireframe boxes as one deferred lines node, positioned by the BER pose.
   */
  public static void submitBoxes(SubmitNodeCollector collector, PoseStack matrix, BlockPos view, List<BlockPos> coords) {
    if (coords == null || coords.isEmpty()) {
      return;
    }
    final List<BlockPos> copy = new ArrayList<>(coords);
    collector.submitCustomGeometry(matrix, FakeBlockRenderTypes.TOMB_LINES, (pose, vc) -> {
      for (BlockPos e : copy) {
        if (e == null) {
          continue;
        }
        boxLines(vc, pose, e.getX() - view.getX(), e.getY() - view.getY(), e.getZ() - view.getZ(), 1.0F, getRandomColour());
      }
    });
  }

  public static void submitBox(SubmitNodeCollector collector, PoseStack matrix, BlockPos view, BlockPos pos) {
    List<BlockPos> coords = new ArrayList<>();
    coords.add(pos);
    submitBoxes(collector, matrix, view, coords);
  }

  private static void boxLines(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z, float offset, float[] color) {
    float r = color[0], g = color[1], b = color[2];
    line(vc, pose, x, y, z, x + offset, y, z, r, g, b, 1f, 0f, 0f);
    line(vc, pose, x + offset, y, z, x + offset, y, z + offset, r, g, b, 0f, 0f, 1f);
    line(vc, pose, x + offset, y, z + offset, x, y, z + offset, r, g, b, -1f, 0f, 0f);
    line(vc, pose, x, y, z + offset, x, y, z, r, g, b, 0f, 0f, -1f);
    line(vc, pose, x, y + offset, z, x + offset, y + offset, z, r, g, b, 1f, 0f, 0f);
    line(vc, pose, x + offset, y + offset, z, x + offset, y + offset, z + offset, r, g, b, 0f, 0f, 1f);
    line(vc, pose, x + offset, y + offset, z + offset, x, y + offset, z + offset, r, g, b, -1f, 0f, 0f);
    line(vc, pose, x, y + offset, z + offset, x, y + offset, z, r, g, b, 0f, 0f, -1f);
    line(vc, pose, x, y, z, x, y + offset, z, r, g, b, 0f, 1f, 0f);
    line(vc, pose, x + offset, y, z, x + offset, y + offset, z, r, g, b, 0f, 1f, 0f);
    line(vc, pose, x + offset, y, z + offset, x + offset, y + offset, z + offset, r, g, b, 0f, 1f, 0f);
    line(vc, pose, x, y, z + offset, x, y + offset, z + offset, r, g, b, 0f, 1f, 0f);
  }

  /**
   * for ITEMS held by the PLAYER rendering cubes in world
   */
  public static void renderColourCubes(SubmitNodeCollector collector, PoseStack matrix, Vec3 view, Map<BlockPos, Color> coords, float scale, float alpha) {
    LocalPlayer player = Minecraft.getInstance().player;
    if (player == null || coords.isEmpty()) {
      return;
    }
    final Map<BlockPos, Color> copy = new java.util.HashMap<>(coords);
    matrix.pushPose();
    // Camera rotation is NOT applied here: vanilla's model-view stack (LevelRenderer.render:
    // modelViewStack.mul(modelViewMatrix)) already carries it to the shader, so multiplying it in again
    // rotated everything twice (boxes swinging with the camera). Only the camera position is subtracted.
    matrix.translate(-view.x(), -view.y(), -view.z());
    // 26.2: no immediate buffers any more, the cubes are one deferred geometry node
    collector.submitCustomGeometry(matrix, FakeBlockRenderTypes.TRANSPARENT_COLOUR, (pose, builder) -> {
      for (Map.Entry<BlockPos, Color> e : copy.entrySet()) {
        BlockPos posCurr = e.getKey();
        Matrix4f m = new Matrix4f(pose.pose())
            .translate(posCurr.getX() - 0.005f, posCurr.getY() - 0.005f, posCurr.getZ() - 0.005f)
            .scale(scale)
            .rotateY((float) Math.toRadians(-90.0));
        RenderBlockUtils.renderCube(m, builder, posCurr, e.getValue(), alpha);
      }
    });
    matrix.popPose();
  }

  /**
   * Many boxes in one deferred lines node, for the level render event (e.g. OutlineRenderer). The event's PoseStack
   * is identity; the camera rotation comes from vanilla's model-view stack (applied by the shader), so only the
   * camera position is subtracted.
   */
  public static void createBoxes(SubmitNodeCollector collector, PoseStack poseStack, List<BlockPos> coords) {
    if (coords == null || coords.isEmpty()) {
      return;
    }
    Minecraft mc = Minecraft.getInstance();
    Vec3 camera = mc.gameRenderer.mainCamera().position();
    final List<float[]> boxes = new ArrayList<>(coords.size());
    for (BlockPos pos : coords) {
      float x = pos.getX(), y = pos.getY(), z = pos.getZ();
      Vec3 vec = new Vec3(x, y, z).subtract(camera);
      if (vec.distanceTo(Vec3.ZERO) > 200d) {
        vec = vec.normalize().scale(200d);
        x += vec.x;
        y += vec.y;
        z += vec.z;
      }
      boxes.add(new float[] { x, y, z });
    }
    final float[] colour = getRandomColour();
    poseStack.pushPose();
    // Camera rotation is NOT applied here, see renderColourCubes. Only the camera position is subtracted.
    poseStack.translate(-camera.x, -camera.y, -camera.z);
    collector.submitCustomGeometry(poseStack, FakeBlockRenderTypes.TOMB_LINES, (pose, vc) -> {
      for (float[] b : boxes) {
        boxLines(vc, pose, b[0], b[1], b[2], 1.0F, colour);
      }
    });
    poseStack.popPose();
  }

  private static final float LINE_WIDTH = 2.5F;

  private static void line(VertexConsumer vc, PoseStack.Pose pose,
      float x1, float y1, float z1, float x2, float y2, float z2,
      float r, float g, float b, float nx, float ny, float nz) {
    //Use the PoseStack.Pose overloads of addVertex and setNormal so the position goes through
    //the pose matrix AND the normal goes through the normal matrix — matches vanilla's
    //LevelRenderer.renderLineBox pattern. Bare setNormal(float, float, float) writes the raw
    //model-space normal which the lines shader misinterprets, collapsing widening to ~0.
    //setLineWidth is also required now that line width is a per-vertex attribute rather than a
    //static LineStateShard — omitting it throws "Missing elements in vertex: LineWidth" (see the
    //already-fixed sibling RenderUtil.addEdge for the same pattern).
    vc.addVertex(pose, x1, y1, z1).setColor(r, g, b, 1.0F).setNormal(pose, nx, ny, nz).setLineWidth(LINE_WIDTH);
    vc.addVertex(pose, x2, y2, z2).setColor(r, g, b, 1.0F).setNormal(pose, nx, ny, nz).setLineWidth(LINE_WIDTH);
  }

  public static float[] getRandomColour() {
    long c = (System.currentTimeMillis() / 15L) % 360L;
    float[] color = getHSBtoRGBF(c / 360f, 1f, 1f);
    return color;
  }

  /**
   * From https://github.com/Lothrazar/SimpleTomb/blob/704bad5a33731125285d700c489bfe2c3a9e387d/src/main/java/com/lothrazar/simpletomb/helper/WorldHelper.java#L163
   *
   * @param hue
   * @param saturation
   * @param brightness
   * @return
   */
  public static float[] getHSBtoRGBF(float hue, float saturation, float brightness) {
    int r = 0;
    int g = 0;
    int b = 0;
    if (saturation == 0.0F) {
      r = g = b = (int) (brightness * 255.0F + 0.5F);
    }
    else {
      float h = (hue - (float) Math.floor(hue)) * 6.0F;
      float f = h - (float) Math.floor(h);
      float p = brightness * (1.0F - saturation);
      float q = brightness * (1.0F - saturation * f);
      float t = brightness * (1.0F - saturation * (1.0F - f));
      switch ((int) h) {
        case 0:
          r = (int) (brightness * 255.0F + 0.5F);
          g = (int) (t * 255.0F + 0.5F);
          b = (int) (p * 255.0F + 0.5F);
        break;
        case 1:
          r = (int) (q * 255.0F + 0.5F);
          g = (int) (brightness * 255.0F + 0.5F);
          b = (int) (p * 255.0F + 0.5F);
        break;
        case 2:
          r = (int) (p * 255.0F + 0.5F);
          g = (int) (brightness * 255.0F + 0.5F);
          b = (int) (t * 255.0F + 0.5F);
        break;
        case 3:
          r = (int) (p * 255.0F + 0.5F);
          g = (int) (q * 255.0F + 0.5F);
          b = (int) (brightness * 255.0F + 0.5F);
        break;
        case 4:
          r = (int) (t * 255.0F + 0.5F);
          g = (int) (p * 255.0F + 0.5F);
          b = (int) (brightness * 255.0F + 0.5F);
        break;
        case 5:
          r = (int) (brightness * 255.0F + 0.5F);
          g = (int) (p * 255.0F + 0.5F);
          b = (int) (q * 255.0F + 0.5F);
      }
    }
    return new float[] {
        r / 255.0F,
        g / 255.0F,
        b / 255.0F,
    };
  }
}
