package com.lothrazar.cyclic.lib.client.event;

import com.lothrazar.cyclic.lib.event.Event;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.level.LevelRenderState;

public abstract class RenderLevelStageEvent extends Event {

  private final LevelRenderer levelRenderer;
  private final LevelRenderState levelRenderState;
  private final PoseStack poseStack;
  private final MultiBufferSource.BufferSource bufferSource;

  protected RenderLevelStageEvent(LevelRenderer levelRenderer, LevelRenderState levelRenderState, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource) {
    this.levelRenderer = levelRenderer;
    this.levelRenderState = levelRenderState;
    this.poseStack = poseStack;
    this.bufferSource = bufferSource;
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

  public MultiBufferSource.BufferSource getBufferSource() {
    return bufferSource;
  }

  public static class AfterLevel extends RenderLevelStageEvent {

    public AfterLevel(LevelRenderer levelRenderer, LevelRenderState levelRenderState, PoseStack poseStack, MultiBufferSource.BufferSource bufferSource) {
      super(levelRenderer, levelRenderState, poseStack, bufferSource);
    }
  }
}
