package com.lothrazar.library.render.type;

import com.lothrazar.library.FutureLibMod;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import com.lothrazar.cyclic.lib.client.event.RegisterRenderPipelinesEvent;

/**
 * Source from MIT open source https://github.com/mekanism/Mekanism/tree/1.15x
 * <p>
 * https://github.com/mekanism/Mekanism/blob/1.15x/LICENSE
 *
 * 26.1 port: see LaserRenderType for the general RenderPipeline/RenderSetup migration notes.
 * The original RENDERTYPE_CUTOUT_SHADER + POSITION_COLOR_TEX_LIGHTMAP combination doesn't map
 * cleanly onto the new pipeline system (vanilla's cutout shader now requires the full BLOCK
 * vertex format). Reusing the text-shader pipeline (translucent, not true alpha-cutout) instead,
 * matching the same simplification already used for FakeBlockRenderTypes.FAKE_BLOCK.
 */
public class FluidTankRenderType {

  // 26.2: vanilla's world text pipeline is WORLD_TEXT_SNIPPET + core/text (core/rendertype_text was renamed);
  // samplers are declared by the snippet's bind group layouts (SAMPLER0, SAMPLER2), not withSampler.
  private static final RenderPipeline RESIZABLE_PIPELINE = RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET)
      .withLocation(Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "pipeline/fluidtank_resizable"))
      .withVertexShader("core/text")
      .withFragmentShader("core/text")
      // 26.3: snippets no longer carry a color target; TEXT_SNIPPET and LINES_SNIPPET gave TRANSLUCENT in 26.2
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .build();

  public static final RenderType RESIZABLE = RenderType.create(FutureLibMod.MODID + ":resizable_cuboid",
      RenderSetup.builder(RESIZABLE_PIPELINE)
          .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
          .useLightmap()
          .createRenderSetup());

  public static void registerPipelines(RegisterRenderPipelinesEvent event) {
    event.registerPipeline(RESIZABLE_PIPELINE);
  }
}
