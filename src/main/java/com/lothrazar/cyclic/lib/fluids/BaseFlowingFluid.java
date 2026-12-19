package com.lothrazar.cyclic.lib.fluids;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/**
 * Configurable flowing fluid.
 *
 * 26.4: one fluid holds both the source and the flowing states (FlowingFluid.SOURCE). Before 26.4 a Cyclic fluid was
 * a Source and a Flowing instance, and magma and slime gave them different slope and drop-off values; the values of
 * the state being ticked are used, as the ticked instance's were before.
 */
public class BaseFlowingFluid extends FlowingFluid {

  /** whether the fluid state being ticked on this thread is a source */
  private static final ThreadLocal<Boolean> TICKING_SOURCE = ThreadLocal.withInitial(() -> false);
  private final Supplier<? extends FluidType> fluidType;
  private final Supplier<? extends LiquidBlock> block;
  private final int sourceSlopeFindDistance;
  private final int flowingSlopeFindDistance;
  private final int sourceDropOff;
  private final int flowingDropOff;
  private final int tickRate;

  public BaseFlowingFluid(Properties properties) {
    super(properties.fluid);
    this.fluidType = properties.fluidType;
    this.block = properties.block;
    this.sourceSlopeFindDistance = properties.sourceSlopeFindDistance;
    this.flowingSlopeFindDistance = properties.flowingSlopeFindDistance;
    this.sourceDropOff = properties.sourceDropOff;
    this.flowingDropOff = properties.flowingDropOff;
    this.tickRate = properties.tickRate;
  }

  public FluidType getFluidType() {
    return fluidType.get();
  }

  @Override
  public void tick(ServerLevel level, BlockPos pos, BlockState blockState, FluidState fluidState) {
    boolean previous = TICKING_SOURCE.get();
    TICKING_SOURCE.set(fluidState.isSource());
    try {
      super.tick(level, pos, blockState, fluidState);
    }
    finally {
      TICKING_SOURCE.set(previous);
    }
  }

  @Override
  protected boolean canConvertToSource(ServerLevel level) {
    return getFluidType().canConvertToSource();
  }

  @Override
  protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
    BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
    Block.dropResources(state, level, pos, blockEntity);
  }

  @Override
  protected int getSlopeFindDistance(LevelReader level) {
    return TICKING_SOURCE.get() ? sourceSlopeFindDistance : flowingSlopeFindDistance;
  }

  @Override
  protected int getDropOff(LevelReader level) {
    return TICKING_SOURCE.get() ? sourceDropOff : flowingDropOff;
  }

  @Override
  protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction) {
    return direction == Direction.DOWN && !other.is(this);
  }

  @Override
  public int getTickDelay(LevelReader level) {
    return tickRate;
  }

  @Override
  protected BlockState createLegacyBlock(FluidState state) {
    if (block != null) {
      return block.get().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }
    return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
  }

  public static class Properties {

    private final Supplier<? extends FluidType> fluidType;
    private final Fluid.Properties fluid;
    private Supplier<? extends LiquidBlock> block;
    private int sourceSlopeFindDistance = 4;
    private int flowingSlopeFindDistance = 4;
    private int sourceDropOff = 1;
    private int flowingDropOff = 1;
    private int tickRate = 5;

    /**
     * @param fluid
     *          vanilla properties: bucket, pickup sound, drag, fog and so on
     */
    public Properties(Supplier<? extends FluidType> fluidType, Fluid.Properties fluid) {
      this.fluidType = fluidType;
      this.fluid = fluid;
    }

    public Properties block(Supplier<? extends LiquidBlock> block) {
      this.block = block;
      return this;
    }

    /** slope find distance and level drop-off per block, for spreading from a source and from a flowing state */
    public Properties spread(int sourceSlopeFindDistance, int sourceDropOff, int flowingSlopeFindDistance, int flowingDropOff) {
      this.sourceSlopeFindDistance = sourceSlopeFindDistance;
      this.sourceDropOff = sourceDropOff;
      this.flowingSlopeFindDistance = flowingSlopeFindDistance;
      this.flowingDropOff = flowingDropOff;
      return this;
    }

    public Properties tickRate(int tickRate) {
      this.tickRate = tickRate;
      return this;
    }
  }
}
