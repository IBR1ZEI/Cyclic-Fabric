package com.lothrazar.library.util;

import java.util.ArrayList;
import com.lothrazar.library.block.BlockFlib;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;

public class BlockstatesUtil {

  public static boolean isGlass(BlockState blockIn) {
    return blockIn.is(ConventionalBlockTags.GLASS_BLOCKS) || blockIn.is(ConventionalBlockTags.GLASS_PANES);
  }

  public static Direction getFacingFromEntity(BlockPos clickedBlock, LivingEntity entity) {
    return Direction.getNearest(
        Math.round((float) (entity.xOld - clickedBlock.getX())),
        Math.round((float) (entity.yOld - clickedBlock.getY())),
        Math.round((float) (entity.zOld - clickedBlock.getZ())),
        Direction.NORTH);
  }

  public static Direction getFacingFromEntityHorizontal(BlockPos clickedBlock, LivingEntity entity) {
    Direction d = getFacingFromEntity(clickedBlock, entity);
    //if only horizontal is allowed
    if (d == Direction.UP || d == Direction.DOWN) {
      return entity.getDirection().getOpposite();
    }
    return d;
  }

  public static ArrayList<BlockPos> findBlocks(Level world, BlockPos start, Block blockHunt, final int radiusIn, boolean poweredState) {
    ArrayList<BlockPos> found = new ArrayList<BlockPos>();
    int xMin = start.getX() - radiusIn;
    int xMax = start.getX() + radiusIn;
    int yMin = start.getY() - radiusIn;
    int yMax = start.getY() + radiusIn;
    int zMin = start.getZ() - radiusIn;
    int zMax = start.getZ() + radiusIn;
    BlockPos posCurrent = null;
    for (int xLoop = xMin; xLoop <= xMax; xLoop++) {
      for (int yLoop = yMin; yLoop <= yMax; yLoop++) {
        for (int zLoop = zMin; zLoop <= zMax; zLoop++) {
          posCurrent = new BlockPos(xLoop, yLoop, zLoop);
          if (world.getBlockState(posCurrent).getBlock().equals(blockHunt)) {
            boolean isRedstonePowered = world.hasNeighborSignal(posCurrent);
            //actual powered state matches requested powered state
            if (isRedstonePowered == poweredState) {
              found.add(posCurrent);
            }
          }
        }
      }
    }
    return found;
  }

  public static int colFromState(BlockState state) {
    DyeColor colour = state.getValue(BlockFlib.COLOUR);
    int col = net.minecraft.world.level.material.MapColor.DYE_TO_DEFAULT_COLOR.pick(colour).col | 0xFF000000;
    return col;
  }
}
