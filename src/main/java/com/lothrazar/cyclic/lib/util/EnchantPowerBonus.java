package com.lothrazar.cyclic.lib.util;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** NeoForge IBlockExtension#getEnchantPowerBonus replacement */
public class EnchantPowerBonus {

  public interface Provider {

    float getEnchantPowerBonus(BlockState state, BlockGetter level, BlockPos pos);
  }

  public static float get(BlockGetter level, BlockPos pos) {
    BlockState state = level.getBlockState(pos);
    if (state.getBlock() instanceof Provider p) {
      return p.getEnchantPowerBonus(state, level, pos);
    }
    return state.is(BlockTags.ENCHANTMENT_POWER_PROVIDER) ? 1 : 0;
  }
}
