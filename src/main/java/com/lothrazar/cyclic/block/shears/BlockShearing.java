package com.lothrazar.cyclic.block.shears;

import com.lothrazar.cyclic.block.BlockCyclic;
import com.lothrazar.cyclic.block.scaffolding.BlockScaffolding;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public class BlockShearing extends BlockCyclic {

  public BlockShearing(Properties properties) {
    super(properties.strength(1.1F).randomTicks().noOcclusion().sound(BlockSoundSets.CHAIN));
  }

  public boolean shouldDisplayFluidOverlay(BlockState state, BlockAndLightGetter world, BlockPos pos, FluidState fluidState) {
    return true;
  }

  @Override
  public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
    return BlockScaffolding.AABB;
  }

  @Override
  public void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entityIn, net.minecraft.world.entity.InsideBlockEffectApplier effectApplier, boolean isPrecise) {
    if (entityIn instanceof net.minecraft.world.entity.Shearable sheep && worldIn instanceof net.minecraft.server.level.ServerLevel serverLevel) {
      if (sheep.readyForShearing()) {
        sheep.shear(serverLevel, net.minecraft.sounds.SoundSource.BLOCKS, ItemStack.EMPTY);
      }
    }
  }
}
