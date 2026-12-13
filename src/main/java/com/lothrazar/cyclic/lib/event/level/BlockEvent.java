package com.lothrazar.cyclic.lib.event.level;

import com.lothrazar.cyclic.lib.event.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public abstract class BlockEvent extends Event {

  private final LevelAccessor level;
  private final BlockPos pos;
  private final BlockState state;

  public BlockEvent(LevelAccessor level, BlockPos pos, BlockState state) {
    this.level = level;
    this.pos = pos;
    this.state = state;
  }

  public LevelAccessor getLevel() {
    return level;
  }

  public BlockPos getPos() {
    return pos;
  }

  public BlockState getState() {
    return state;
  }
}
