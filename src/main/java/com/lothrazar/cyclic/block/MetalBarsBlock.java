package com.lothrazar.cyclic.block;

import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

public class MetalBarsBlock extends IronBarsBlock {

  public MetalBarsBlock(Properties prop) {
    super(prop.sound(BlockSoundSets.METAL).noOcclusion());
  }

}
