package com.lothrazar.library.util;

import net.minecraft.world.item.DyeColor;

public class DyeColorUtil {

  /** DyeColor#getTextColor values up to 26.3; 26.4 moved them to the client sign renderer (BRIGHT_TEXT_COLORS) */
  private static final int[] TEXT_COLORS = {
      16777215, 16738335, 16711935, 10141901, 16776960, 12582656, 16738740, 8421504,
      13882323, 65535, 10494192, 255, 9127187, 65280, 16711680, 0
  };

  /** RGB text color of the dye, without alpha */
  public static int textColor(DyeColor color) {
    return TEXT_COLORS[color.getId()];
  }
}
