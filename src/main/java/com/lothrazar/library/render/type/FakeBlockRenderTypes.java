package com.lothrazar.library.render.type;

import com.lothrazar.library.FutureLibMod;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import com.lothrazar.cyclic.lib.client.event.RegisterRenderPipelinesEvent;

/**
 * Render Types with help from direwolf20 MIT open source project https://github.com/Direwolf20-MC/BuildingGadgets/blob/1.15/LICENSE.md
 *
 * 26.1 port: see LaserRenderType for the general RenderPipeline/RenderSetup migration notes.
 * The old ADDITIVE_TRANSPARENCY shard is now just BlendFunction.ADDITIVE. The old distinction
 * between COLOR_WRITE (no depth write) and COLOR_DEPTH_WRITE (write depth without testing it) is
 * expressed via DepthStencilState: Optional.empty() for no depth attachment at all versus
 * new DepthStencilState(CompareOp.ALWAYS_PASS, true) for "always pass the test but still write".
 */
public class FakeBlockRenderTypes {

  public static final Identifier BEAM = Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "textures/effect/beam.png");

  private static final TransparentPipeline BEAM_PIPELINE = TransparentPipeline.noDepth("fakeblock_beam", () -> TransparentPipeline.worldText().withCull(false), BlendFunction.TRANSLUCENT);

  public static final RenderType LASER_MAIN_BEAM = RenderType.create("flib:mininglasermainbeam",
      BEAM_PIPELINE.setup()
          .withTexture("Sampler0", BEAM)
          .useLightmap() // 26.2: core/text samples the lightmap, so its bind group must be filled
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .createRenderSetup());

  private static final TransparentPipeline FAKE_BLOCK_PIPELINE = TransparentPipeline.alwaysPass("fakeblock", TransparentPipeline::worldText, BlendFunction.ADDITIVE);

  /**
   * used by TESR that render blocks with textures Shape builder, ghostsoundmuffler, render light camo.
   */
  public static final RenderType FAKE_BLOCK = RenderType.create("flib:fakeblock",
      FAKE_BLOCK_PIPELINE.setup()
          .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
          .useLightmap() // 26.2: core/text samples the lightmap, so its bind group must be filled
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .createRenderSetup());

  private static final TransparentPipeline SOLID_COLOUR_PIPELINE = TransparentPipeline.alwaysPass("solid_colour", FakeBlockRenderTypes::solidColour, BlendFunction.ADDITIVE);

  // No culling: renderCube()'s 6 hand-authored quad faces are only correctly wound for some of them, so backface
  // culling would show disconnected slabs instead of one solid box.
  private static RenderPipeline.Builder solidColour() {
    return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withVertexShader("core/position_color")
        .withFragmentShader("core/position_color")
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withCull(false);
  }

  /**
   * used by EventRender -> RenderWorldLastEvent by most held items that pick locations, such as cyclic:location_data
   * 26.1 port note: do NOT use setOutputTarget(ITEM_ENTITY_TARGET)
   */
  public static final RenderType TRANSPARENT_COLOUR = RenderType.create("flib:transparentcolour",
      SOLID_COLOUR_PIPELINE.setup()
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .createRenderSetup());

  /**
   * used by most blocks that select blocks such as cyclic:forester, cyclic:harvester, cyclic:miner in TESRs
   */
  public static final RenderType SOLID_COLOUR = RenderType.create("flib:solidcolour",
      SOLID_COLOUR_PIPELINE.setup()
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .createRenderSetup());

  // Like the vanilla lines pipeline, but with depth testing disabled so the outline is always visible.
  private static final TransparentPipeline NO_DEPTH_LINES_PIPELINE = TransparentPipeline.alwaysPass("tomb_lines", TransparentPipeline::lines, BlendFunction.TRANSLUCENT);

  /**
   * Used by cyclic:prospector
   */
  public static final RenderType TOMB_LINES = RenderType.create("flib:tomb_lines",
      NO_DEPTH_LINES_PIPELINE.setup()
          .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
          .createRenderSetup());

  public static void registerPipelines(RegisterRenderPipelinesEvent event) {
    BEAM_PIPELINE.register(event);
    FAKE_BLOCK_PIPELINE.register(event);
    SOLID_COLOUR_PIPELINE.register(event);
    NO_DEPTH_LINES_PIPELINE.register(event);
  }
}
