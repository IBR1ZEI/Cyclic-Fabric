package com.lothrazar.library.render.type;

import com.lothrazar.library.FutureLibMod;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import com.lothrazar.cyclic.lib.client.event.RegisterRenderPipelinesEvent;

/**
 * 26.1 port: RenderType is no longer subclassable (its constructor is private) and the old
 * RenderStateShard/CompositeState builder is gone, replaced by RenderPipeline (shader/blend/cull/
 * depth, built once and registered via RegisterRenderPipelinesEvent) + RenderSetup (per-RenderType
 * texture bindings and layering, built from a RenderPipeline). Call {@link #registerPipelines(RegisterRenderPipelinesEvent)}
 * from your mod's client-side RegisterRenderPipelinesEvent listener to make these usable.
 */
public class LaserRenderType {

  private static final Identifier RL_LASER = Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "textures/effect/laser.png");
  private static final Identifier RL_BEAM = Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "textures/effect/beam.png");
  private static final Identifier RL_GLOW = Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "textures/effect/glow.png");

  // Matches the old POSITION_COLOR_TEX_LIGHTMAP + RENDERTYPE_TEXT_SHADER + TRANSLUCENT_TRANSPARENCY +
  // NO_DEPTH_TEST + NO_CULL + LIGHTMAP combination: reuse vanilla's text pipeline shape (same vertex
  // format and shader) but disable depth testing and culling for an unlit, always-visible beam.
  public static final TransparentPipeline LASER_PIPELINE = TransparentPipeline.noDepth("laser_beam", () -> TransparentPipeline.worldText().withCull(false), BlendFunction.TRANSLUCENT);

  public static final RenderType LASER_MAIN_BEAM = RenderType.create("flib:main_beam",
      LASER_PIPELINE.setup()
          .withTexture("Sampler0", RL_BEAM)
          .useLightmap()
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .createRenderSetup());

  public static final RenderType LASER_MAIN_ADDITIVE = RenderType.create("flib:mining_laser_additive_beam",
      LASER_PIPELINE.setup()
          .withTexture("Sampler0", RL_GLOW)
          .useLightmap()
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .createRenderSetup());

  public static final RenderType LASER_MAIN_CORE = RenderType.create("flib:mining_laser_core_beam",
      LASER_PIPELINE.setup()
          .withTexture("Sampler0", RL_LASER)
          .useLightmap()
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .createRenderSetup());

  public static void registerPipelines(RegisterRenderPipelinesEvent event) {
    LASER_PIPELINE.register(event);
  }
}
