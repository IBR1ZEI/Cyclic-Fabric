package com.lothrazar.cyclic.lib.client.event;

import com.lothrazar.cyclic.lib.event.Event;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;

public abstract class RenderLevelStageEvent extends Event {

  private final LevelRenderer levelRenderer;
  private final LevelRenderState levelRenderState;
  private final PoseStack poseStack;
  private final SubmitNodeCollector submitNodeCollector;

  protected RenderLevelStageEvent(LevelRenderer levelRenderer, LevelRenderState levelRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
    this.levelRenderer = levelRenderer;
    this.levelRenderState = levelRenderState;
    this.poseStack = poseStack;
    this.submitNodeCollector = submitNodeCollector;
  }

  public LevelRenderer getLevelRenderer() {
    return levelRenderer;
  }

  public LevelRenderState getLevelRenderState() {
    return levelRenderState;
  }

  public PoseStack getPoseStack() {
    return poseStack;
  }

  /**
   * 26.2: immediate-mode buffers (MultiBufferSource) are gone; world overlays are submitted here as deferred geometry.
   * The pose stack starts as identity and the camera rotation is on vanilla's model-view stack, so callers only
   * subtract the camera position.
   */
  public SubmitNodeCollector getSubmitNodeCollector() {
    return submitNodeCollector;
  }

  public static class AfterLevel extends RenderLevelStageEvent {

    public AfterLevel(LevelRenderer levelRenderer, LevelRenderState levelRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
      super(levelRenderer, levelRenderState, poseStack, submitNodeCollector);
    }
  }
}
