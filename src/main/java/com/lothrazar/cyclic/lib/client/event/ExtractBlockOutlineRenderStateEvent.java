package com.lothrazar.cyclic.lib.client.event;

import java.util.ArrayList;
import java.util.List;
import com.lothrazar.cyclic.lib.event.CancellableEvent;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ExtractBlockOutlineRenderStateEvent extends CancellableEvent {

  private final LevelRenderer levelRenderer;
  private final ClientLevel level;
  private final BlockPos pos;
  private final BlockState state;
  private final BlockHitResult hitResult;
  private final boolean translucentPass;
  private final Camera camera;
  private final LevelRenderState levelRenderState;
  private final List<CustomBlockOutlineRenderer> renderers = new ArrayList<>();

  public ExtractBlockOutlineRenderStateEvent(LevelRenderer levelRenderer, ClientLevel level, BlockPos pos, BlockState state, BlockHitResult hitResult,
      boolean translucentPass, Camera camera, LevelRenderState levelRenderState) {
    this.levelRenderer = levelRenderer;
    this.level = level;
    this.pos = pos;
    this.state = state;
    this.hitResult = hitResult;
    this.translucentPass = translucentPass;
    this.camera = camera;
    this.levelRenderState = levelRenderState;
  }

  public void addCustomRenderer(CustomBlockOutlineRenderer renderer) {
    renderers.add(renderer);
  }

  public List<CustomBlockOutlineRenderer> getCustomRenderers() {
    return renderers;
  }

  public LevelRenderer getLevelRenderer() {
    return levelRenderer;
  }

  public ClientLevel getLevel() {
    return level;
  }

  public BlockPos getBlockPos() {
    return pos;
  }

  public BlockState getBlockState() {
    return state;
  }

  public BlockHitResult getHitResult() {
    return hitResult;
  }

  public boolean isInTranslucentPass() {
    return translucentPass;
  }

  public Camera getCamera() {
    return camera;
  }

  public LevelRenderState getLevelRenderState() {
    return levelRenderState;
  }
}
