package com.lothrazar.library.render.type;

import com.lothrazar.library.FutureLibMod;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import com.lothrazar.cyclic.lib.client.event.RegisterRenderPipelinesEvent;

/**
 * Renders the cube outline of the block, just all the edges not the faces
 *
 * 26.1 port: see LaserRenderType for the general RenderPipeline/RenderSetup migration notes.
 * Line width (was a static LineStateShard) is now supplied per-vertex via VertexConsumer#setLineWidth.
 */
public class LineRenderType {

  // Like RenderPipelines.LINES_SNIPPET, but with depth testing disabled so the outline is always visible.
  private static final RenderPipeline TOMB_LINES_PIPELINE = RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
      .withLocation(Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "pipeline/line_tomb_lines"))
      .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
      // 26.3: snippets no longer carry a color target; TEXT_SNIPPET and LINES_SNIPPET gave TRANSLUCENT in 26.2
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .build();

  // 26.3: OutputTarget is gone (no separate item entity target); everything draws to the main target
  public static RenderType tombLinesType() {
    return RenderType.create("flib:tomb_lines",
        RenderSetup.builder(TOMB_LINES_PIPELINE)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup());
  }

  public static void registerPipelines(RegisterRenderPipelinesEvent event) {
    event.registerPipeline(TOMB_LINES_PIPELINE);
  }
}
