package com.lothrazar.cyclic.lib.event.level.block;

import com.lothrazar.cyclic.lib.event.level.BlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public abstract class CropGrowEvent extends BlockEvent {

  public CropGrowEvent(Level level, BlockPos pos, BlockState state) {
    super(level, pos, state);
  }

  public static class Pre extends CropGrowEvent {

    public enum Result {
      GROW, DEFAULT, DO_NOT_GROW
    }

    private Result result = Result.DEFAULT;

    public Pre(Level level, BlockPos pos, BlockState state) {
      super(level, pos, state);
    }

    public void setResult(Result result) {
      this.result = result;
    }

    public Result getResult() {
      return result;
    }
  }

  public static class Post extends CropGrowEvent {

    private final BlockState originalState;

    public Post(Level level, BlockPos pos, BlockState original, BlockState state) {
      super(level, pos, state);
      this.originalState = original;
    }

    public BlockState getOriginalState() {
      return originalState;
    }
  }
}
