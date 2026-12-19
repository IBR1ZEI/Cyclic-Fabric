package com.lothrazar.library.render.type;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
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

  private static final TransparentPipeline OVERLAY_PIPELINE = TransparentPipeline.noDepth("overlay", () -> TransparentPipeline.worldText().withCull(false), BlendFunction.TRANSLUCENT);

  public static RenderType overlayRenderer(String id, Identifier resourceLocation) {
    // 26.3: OutputTarget is gone; this drew to MAIN_TARGET, where everything draws now.
    return RenderType.create(id,
        OVERLAY_PIPELINE.setup()
            .withTexture("Sampler0", resourceLocation)
            .useLightmap() // 26.2: core/text samples the lightmap, so its bind group must be filled
            .createRenderSetup());
  }

  public static void registerPipelines(RegisterRenderPipelinesEvent event) {
    OVERLAY_PIPELINE.register(event);
  }
}
