package com.lothrazar.library.render.type;

import java.util.Optional;
import com.lothrazar.library.FutureLibMod;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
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
  // 26.2: vanilla's world text pipeline is WORLD_TEXT_SNIPPET + core/text (core/rendertype_text was renamed);
  // samplers are declared by the snippet's bind group layouts (SAMPLER0, SAMPLER2), not withSampler.
  public static final RenderPipeline LASER_PIPELINE = RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET)
      .withLocation(Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "pipeline/laser_beam"))
      .withVertexShader("core/text")
      .withFragmentShader("core/text")
      .withCull(false)
      .withDepthStencilState(Optional.empty())
      // 26.3: snippets no longer carry a color target; TEXT_SNIPPET and LINES_SNIPPET gave TRANSLUCENT in 26.2
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .build();

  public static final RenderType LASER_MAIN_BEAM = RenderType.create("flib:main_beam",
      RenderSetup.builder(LASER_PIPELINE)
          .withTexture("Sampler0", RL_BEAM)
          .useLightmap()
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .createRenderSetup());

  public static final RenderType LASER_MAIN_ADDITIVE = RenderType.create("flib:mining_laser_additive_beam",
      RenderSetup.builder(LASER_PIPELINE)
          .withTexture("Sampler0", RL_GLOW)
          .useLightmap()
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .createRenderSetup());

  public static final RenderType LASER_MAIN_CORE = RenderType.create("flib:mining_laser_core_beam",
      RenderSetup.builder(LASER_PIPELINE)
          .withTexture("Sampler0", RL_LASER)
          .useLightmap()
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .createRenderSetup());

  public static void registerPipelines(RegisterRenderPipelinesEvent event) {
    event.registerPipeline(LASER_PIPELINE);
  }
}
