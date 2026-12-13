package com.lothrazar.cyclic.block.detectorentity;

import com.lothrazar.cyclic.config.ClientConfigCyclic;
import com.lothrazar.cyclic.data.PreviewOutlineType;
import com.lothrazar.library.util.RenderBlockUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class RenderDetector implements BlockEntityRenderer<TileDetector, RenderDetector.State> {

  public static class State extends BlockEntityRenderState {
    TileDetector blockEntity;
  }

  public RenderDetector(BlockEntityRendererProvider.Context d) {
  }

  @Override
  public boolean shouldRender(TileDetector blockEntity, Vec3 cameraPosition) {
    return true;
  }

  @Override
  public State createRenderState() {
    return new State();
  }

  @Override
  public void extractRenderState(TileDetector blockEntity, State state, float partialTicks, Vec3 cameraPosition,
                                 ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
    BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
    state.blockEntity = blockEntity;
  }

  @Override
  public void submit(State state, PoseStack matrix, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
    TileDetector te = state.blockEntity;
    int previewType = te.getField(TileDetector.Fields.RENDER.ordinal());
    if (previewType == PreviewOutlineType.SHADOW.ordinal()) {
      RenderBlockUtils.submitOutline(submitNodeCollector, matrix, te.getBlockPos(), te.getShape(), 0.9F, ClientConfigCyclic.getColor(te));
    }
    else if (PreviewOutlineType.WIREFRAME.ordinal() == previewType) {
      RenderBlockUtils.submitBoxes(submitNodeCollector, matrix, te.getBlockPos(), te.getShape());
    }
  }

  @Override
  public boolean shouldRenderOffScreen() {
    return true; // 1.20.1: tile getRenderBoundingBox = INFINITE_EXTENT_AABB
  }
}
