package com.lothrazar.cyclic.fluid.block;

import com.lothrazar.library.fluid.GenericFluidBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SlimeFluidBlock extends GenericFluidBlock {

  private final VoxelShape[] shapes = new VoxelShape[16];

  public SlimeFluidBlock(java.util.function.Supplier<? extends FlowingFluid> supplier, Properties props) {
    super(supplier, props);
    float offset = 0.875F;
    for (int i = 0; i <= 15; i++) {
      shapes[i] = Shapes.create(new AABB(0, 0, 0, 1, offset - i / 8F, 1));
    }
  }

  @Override
  @Deprecated
  public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
    return shapes[state.getValue(LEVEL).intValue()];
  }

  @Override
  public void fallOn(Level worldIn, BlockState state, BlockPos pos, Entity entityIn, double fallDistance) {
    if (entityIn.isSuppressingBounce()) {
      super.fallOn(worldIn, state, pos, entityIn, fallDistance);
    }
  }

  // 26.2: Block#updateEntityMovementAfterFallOn is gone; bouncing is the block property bounceRestitution, applied by
  // Entity (it skips entities that suppress bounce). This block gets 1.0F like vanilla slime (FluidSlimeHolder),
  // which replaces the old SlimeBlock.bounceUp copy here.
}
