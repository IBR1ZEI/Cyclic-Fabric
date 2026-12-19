package com.lothrazar.cyclic.block;

import com.lothrazar.library.block.BlockFlib;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 1.20.1 cyclic flower: waterloggable, no random offset, plains-plant soil (dirt tag or farmland) */
public class FlowerSimpleBlock extends BlockFlib implements SimpleWaterloggedBlock {

  public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
  protected static final VoxelShape SHAPE = Block.box(5.0D, 0.0D, 5.0D, 11.0D, 10.0D, 11.0D);

  public FlowerSimpleBlock(Properties properties) {
    super(properties.noOcclusion().noCollision().sound(BlockSoundSets.GRASS).strength(0), new BlockFlib.Settings().tooltip());
    registerDefaultState(defaultBlockState().setValue(WATERLOGGED, false));
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(WATERLOGGED);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return super.getStateForPlacement(context)
        .setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).isSourceOfType(Fluids.WATER));
  }

  @Override
  protected FluidState getFluidState(BlockState state) {
    return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
  }

  @Override
  protected VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  protected boolean isValidGround(BlockState state) {
    Block block = state.getBlock();
    return block == Blocks.GRASS_BLOCK || block == Blocks.DIRT || block == Blocks.COARSE_DIRT || block == Blocks.PODZOL || block == Blocks.FARMLAND;
  }

  @Override
  protected BlockState updateShape(BlockState stateIn, LevelReader level, ScheduledTickAccess ticks, BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState, RandomSource random) {
    if (!stateIn.canSurvive(level, currentPos)) {
      return Blocks.AIR.defaultBlockState();
    }
    return super.updateShape(stateIn, level, ticks, currentPos, facing, facingPos, facingState, random);
  }

  @Override
  public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
    BlockState soil = worldIn.getBlockState(pos.below());
    if (state.getBlock() == this) {
      // Forge IForgeBlock#canSustainPlant for the default PLAINS plant type
      return soil.is(BlockTags.DIRT) || soil.is(Blocks.FARMLAND);
    }
    return this.isValidGround(soil);
  }

  @Override
  protected boolean propagatesSkylightDown(BlockState state) {
    return true;
  }

  @Override
  protected boolean isPathfindable(BlockState state, PathComputationType type) {
    return type == PathComputationType.AIR ? true : super.isPathfindable(state, type);
  }
}
