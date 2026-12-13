package com.lothrazar.cyclic.lib.event.entity.player;

import com.lothrazar.cyclic.lib.event.Event;
import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** fired when bonemeal is used on a block; cancel to prevent vanilla growth, setSuccessful to consume the item */
public class BonemealEvent extends Event implements ICancellableEvent {

  private final Player player;
  private final Level level;
  private final BlockPos pos;
  private final BlockState state;
  private final ItemStack stack;
  private boolean success;
  private boolean canceled;

  public BonemealEvent(Player player, Level level, BlockPos pos, BlockState state, ItemStack stack) {
    this.player = player;
    this.level = level;
    this.pos = pos;
    this.state = state;
    this.stack = stack;
  }

  public Player getPlayer() {
    return player;
  }

  public Level getLevel() {
    return level;
  }

  public BlockPos getPos() {
    return pos;
  }

  public BlockState getState() {
    return state;
  }

  public ItemStack getStack() {
    return stack;
  }

  public void setSuccessful(boolean success) {
    this.success = success;
    this.canceled = true;
  }

  public boolean isSuccessful() {
    return success;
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
