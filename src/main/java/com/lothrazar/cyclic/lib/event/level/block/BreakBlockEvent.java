package com.lothrazar.cyclic.lib.event.level.block;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import com.lothrazar.cyclic.lib.event.level.BlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class BreakBlockEvent extends BlockEvent implements ICancellableEvent {

  private final Player player;
  private boolean canceled;

  public BreakBlockEvent(Level level, BlockPos pos, BlockState state, Player player) {
    super(level, pos, state);
    this.player = player;
  }

  public Player getPlayer() {
    return player;
  }

  @Override
  public Level getLevel() {
    return (Level) super.getLevel();
  }

  @Override
  public void setCanceled(boolean c) {
    canceled = c;
  }

  @Override
  public boolean isCanceled() {
    return canceled;
  }
}
