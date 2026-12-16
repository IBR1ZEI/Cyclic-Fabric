package com.lothrazar.library.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class FacadeUtil {

  public static void renderBlockState(Level level, BlockPos pos, SubmitNodeCollector collector, PoseStack matrixStack, BlockState facadeState, int packedLight, int packedOverlay) {
    if (facadeState == null) {
      return;
    }
    Minecraft mc = Minecraft.getInstance();
    BlockStateModelSet modelSet = mc.getModelManager().getBlockStateModelSet();
    BlockStateModel model = modelSet.get(facadeState);
    BlockAndTintGetter tintGetter = level instanceof BlockAndTintGetter batg ? batg : BlockAndTintGetter.EMPTY;
    BlockColors blockColors = mc.getBlockColors();
    RandomSource random = level.getRandom();
    List<BlockStateModelPart> parts = new ArrayList<>();
    model.collectParts(random, parts);
    // 26.2: no immediate buffers. Quads are grouped by render type (as the buffer source did) and each group is
    // one deferred geometry node; tint colours are resolved now, as before.
    Map<RenderType, List<BakedQuad>> quadsByType = new LinkedHashMap<>();
    Map<RenderType, List<Integer>> coloursByType = new LinkedHashMap<>();
    for (BlockStateModelPart part : parts) {
      for (Direction direction : Direction.values()) {
        collectQuads(tintGetter, pos, facadeState, blockColors, quadsByType, coloursByType, part.getQuads(direction));
      }
      collectQuads(tintGetter, pos, facadeState, blockColors, quadsByType, coloursByType, part.getQuads(null));
    }
    for (Map.Entry<RenderType, List<BakedQuad>> e : quadsByType.entrySet()) {
      final List<BakedQuad> quads = e.getValue();
      final List<Integer> colours = coloursByType.get(e.getKey());
      collector.submitCustomGeometry(matrixStack, e.getKey(), (pose, vertexConsumer) -> {
        QuadInstance instance = new QuadInstance();
        instance.setLightCoords(packedLight);
        instance.setOverlayCoords(packedOverlay);
        for (int i = 0; i < quads.size(); i++) {
          instance.setColor(colours.get(i));
          vertexConsumer.putBakedQuad(pose, quads.get(i), instance);
        }
      });
    }
  }

  private static void collectQuads(BlockAndTintGetter level, BlockPos pos, BlockState state, BlockColors blockColors,
      Map<RenderType, List<BakedQuad>> quadsByType, Map<RenderType, List<Integer>> coloursByType, List<BakedQuad> quads) {
    for (BakedQuad quad : quads) {
      int tintIndex = quad.materialInfo().tintIndex();
      int color = -1;
      if (tintIndex != -1) {
        BlockTintSource tintSource = blockColors.getTintSource(state, tintIndex);
        if (tintSource != null) {
          color = tintSource.colorInWorld(state, level, pos);
        }
      }
      RenderType type = renderTypeForLayer(quad.materialInfo().layer());
      quadsByType.computeIfAbsent(type, k -> new ArrayList<>()).add(quad);
      coloursByType.computeIfAbsent(type, k -> new ArrayList<>()).add(color);
    }
  }

  private static RenderType renderTypeForLayer(ChunkSectionLayer layer) {
    return switch (layer) {
      case SOLID -> RenderTypes.solidMovingBlock();
      case CUTOUT -> RenderTypes.cutoutMovingBlock();
      case TRANSLUCENT -> RenderTypes.translucentMovingBlock();
    };
  }
}
