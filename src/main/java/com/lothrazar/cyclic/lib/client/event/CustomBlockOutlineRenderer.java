package com.lothrazar.cyclic.lib.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;

@FunctionalInterface
public interface CustomBlockOutlineRenderer {

  /** @return true to suppress vanilla outline rendering */
  boolean render(BlockOutlineRenderState renderState, SubmitNodeCollector collector, PoseStack poseStack, boolean translucentPass, LevelRenderState levelRenderState);
}
