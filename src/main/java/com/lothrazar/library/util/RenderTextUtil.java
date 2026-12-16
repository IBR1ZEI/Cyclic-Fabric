package com.lothrazar.library.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringDecomposer;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;

/**
 * as of minecraft 1.16 much of this file contains code from this mod which is MIT License, the same as this project
 * <p>
 * https://github.com/jaquadro/StorageDrawers/blob/1.16/LICENSE
 */
public class RenderTextUtil {

  static final float[] SIDE_ROTATION = { 0, 0, 2, 0, 3, 1 };

  public static void alignRendering(PoseStack matrix, Direction side) {
    // Rotate to face the correct direction for the drawer's orientation.
    matrix.translate(.5f, .5f, .5f);
    matrix.mulPose(Axis.YP.rotationDegrees(getRotationYForSide2D(side)));
    //    matrix.mulPose(new Quaternion(Axis.YP, getRotationYForSide2D(side), true));
    matrix.translate(-.5f, -.5f, -.5f);
  }

  public static float getRotationYForSide2D(Direction side) {
    return SIDE_ROTATION[side.ordinal()] * 90;
  }

  /**
   * 26.2: Font draw methods are gone, text is submitted to the collector. Same text handling as the removed
   * Font.drawInBatch(String, ...): bidi shaping when needed, then formatting codes parsed with an empty style.
   */
  public static void submitString(SubmitNodeCollector collector, PoseStack matrix, Font font, String text, float x, float y,
      int color, boolean dropShadow, Font.DisplayMode displayMode, int backgroundColor, int light) {
    final String shaped = font.isBidirectional() ? font.bidirectionalShaping(text) : text;
    FormattedCharSequence seq = sink -> StringDecomposer.iterateFormatted(shaped, Style.EMPTY, sink);
    collector.submitText(matrix, x, y, seq, dropShadow, displayMode, light, color, backgroundColor, 0);
  }
}
