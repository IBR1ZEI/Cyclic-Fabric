package com.lothrazar.library.render.type;

import java.util.Optional;
import com.lothrazar.library.FutureLibMod;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import com.lothrazar.cyclic.lib.client.event.RegisterRenderPipelinesEvent;

/**
 * Copyright (c) 2015 Vorquel (modified by Lothrazar 2016-2023)
 *
 * This software is provided 'as-is', without any express or implied warranty. In no event will the authors be held liable for any damages arising from the use of this software.
 *
 * Permission is granted to anyone to use this software for any purpose, including commercial applications, and to alter it and redistribute it freely, subject to the following restrictions:
 *
 * 1. The origin of this software must not be misrepresented; you must not claim that you wrote the original software. If you use this software in a product, an acknowledgment in the product
 * documentation would be appreciated but is not required.
 *
 * 2. Altered source versions must be plainly marked as such, and must not be misrepresented as being the original software.
 *
 * 3. This notice may not be removed or altered from any source distribution.
 *
 * ********
 *
 * Renders a texture overlayed onto one face of a block
 *
 * 26.1 port: only the RenderPipeline (shader/blend/format) needs to be registered ahead of time via
 * RegisterRenderPipelinesEvent - the actual texture binding lives on the per-call RenderSetup, so
 * this can stay a runtime factory taking an arbitrary Identifier like before.
 */
public class OverlayRenderType {

  // 26.2: vanilla's world text pipeline is WORLD_TEXT_SNIPPET + core/text (core/rendertype_text was renamed);
  // samplers are declared by the snippet's bind group layouts (SAMPLER0, SAMPLER2), not withSampler.
  private static final RenderPipeline OVERLAY_PIPELINE = RenderPipeline.builder(RenderPipelines.WORLD_TEXT_SNIPPET)
      .withLocation(Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "pipeline/overlay"))
      .withVertexShader("core/text")
      .withFragmentShader("core/text")
      .withCull(false)
      .withDepthStencilState(Optional.empty())
      // 26.3: snippets no longer carry a color target; TEXT_SNIPPET and LINES_SNIPPET gave TRANSLUCENT in 26.2
      .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
      .build();

  public static RenderType overlayRenderer(String id, Identifier resourceLocation) {
    // 26.3: OutputTarget is gone; this drew to MAIN_TARGET, where everything draws now.
    return RenderType.create(id,
        RenderSetup.builder(OVERLAY_PIPELINE)
            .withTexture("Sampler0", resourceLocation)
            .useLightmap() // 26.2: core/text samples the lightmap, so its bind group must be filled
            .createRenderSetup());
  }

  public static void registerPipelines(RegisterRenderPipelinesEvent event) {
    event.registerPipeline(OVERLAY_PIPELINE);
  }
}
