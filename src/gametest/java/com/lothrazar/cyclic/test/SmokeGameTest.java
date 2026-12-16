package com.lothrazar.cyclic.test;

import com.lothrazar.cyclic.registry.BlockRegistry;
import com.lothrazar.cyclic.registry.TileRegistry;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.entity.BlockEntity;

// Smoke test for the test setup itself: a Cyclic block can be placed and gets its block entity.
public class SmokeGameTest {

  @GameTest
  public void placeCrate(GameTestHelper helper) {
    BlockPos pos = new BlockPos(1, 1, 1);
    helper.setBlock(1, 1, 1, BlockRegistry.CRATE.get());
    helper.assertBlockPresent(BlockRegistry.CRATE.get(), pos);
    BlockEntity be = helper.getBlockEntity(pos, BlockEntity.class);
    helper.assertTrue(be.getType() == TileRegistry.CRATE.get(), "crate has the wrong block entity type: " + be.getType());
    helper.succeed();
  }
}
