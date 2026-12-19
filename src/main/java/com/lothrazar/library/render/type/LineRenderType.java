package com.lothrazar.library.render.type;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderType;
import com.lothrazar.cyclic.lib.client.event.RegisterRenderPipelinesEvent;

/**
 * Renders the cube outline of the block, just all the edges not the faces
 *
 * 26.1 port: see LaserRenderType for the general RenderPipeline/RenderSetup migration notes.
 * Line width (was a static LineStateShard) is now supplied per-vertex via VertexConsumer#setLineWidth.
 */
public class LineRenderType {

  // Like the vanilla lines pipeline, but with depth testing disabled so the outline is always visible.
  private static final TransparentPipeline TOMB_LINES_PIPELINE = TransparentPipeline.alwaysPass("line_tomb_lines", TransparentPipeline::lines, BlendFunction.TRANSLUCENT);

  // 26.3: OutputTarget is gone (no separate item entity target); everything draws to the main target
  public static RenderType tombLinesType() {
    return RenderType.create("flib:tomb_lines",
        TOMB_LINES_PIPELINE.setup()
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup());
  }

  public static void registerPipelines(RegisterRenderPipelinesEvent event) {
    TOMB_LINES_PIPELINE.register(event);
  }
}
