package com.lothrazar.cyclic.test;

import java.lang.ref.WeakReference;
import com.lothrazar.cyclic.block.user.TileUser;
import com.lothrazar.cyclic.registry.BlockRegistry;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Blocks that act through a fake player (User, Miner, Forester, Diamond Spikes) keep it in a WeakReference, and
 * Fabric caches fake players with weak values. The block itself must keep the player alive, or a garbage
 * collection between ticks clears the reference and the next tick crashes.
 */
public class FakePlayerGameTest {

  private static final BlockPos POS = new BlockPos(1, 1, 1);
  private static final int GC_ROUNDS = 5;

  @GameTest
  public void survivesGarbageCollection(GameTestHelper helper) {
    helper.setBlock(POS, BlockRegistry.USER.get());
    TileUser tile = helper.getBlockEntity(POS, TileUser.class);
    // a name no other block uses, so no other cache entry or block holds this player
    WeakReference<FakePlayer> ref = tile.setupBeforeTrigger(helper.getLevel(), "gametest_gc");
    helper.assertTrue(ref != null && ref.get() != null, "fake player did not initialise");
    for (int i = 0; i < GC_ROUNDS && ref.get() != null; i++) {
      System.gc();
    }
    helper.assertTrue(ref.get() != null, "fake player was garbage collected while its block still exists");
    helper.succeed();
  }
}
