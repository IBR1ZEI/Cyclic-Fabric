package com.lothrazar.library.render.type;

import com.lothrazar.library.FutureLibMod;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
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

  private static final TransparentPipeline RESIZABLE_PIPELINE = TransparentPipeline.depthTested("fluidtank_resizable", TransparentPipeline::worldText, BlendFunction.TRANSLUCENT);

  public static final RenderType RESIZABLE = RenderType.create(FutureLibMod.MODID + ":resizable_cuboid",
      RESIZABLE_PIPELINE.setup()
          .withTexture("Sampler0", TextureAtlas.LOCATION_BLOCKS)
          .useLightmap()
          .createRenderSetup());

  public static void registerPipelines(RegisterRenderPipelinesEvent event) {
    RESIZABLE_PIPELINE.register(event);
  }
}
