package com.lothrazar.cyclic.lib.client.event;

import java.util.ArrayList;
import java.util.List;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;

/**
 * Vanilla compiles render pipelines lazily on first use, so on Fabric this only records them.
 */
public class RegisterRenderPipelinesEvent {

  private final List<RenderPipeline> pipelines = new ArrayList<>();

  public void registerPipeline(RenderPipeline pipeline) {
    pipelines.add(pipeline);
  }

  public List<RenderPipeline> getPipelines() {
    return pipelines;
  }
}
