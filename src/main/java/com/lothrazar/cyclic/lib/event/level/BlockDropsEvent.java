package com.lothrazar.cyclic.lib.event.level;

import java.util.List;
import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockDropsEvent extends BlockEvent implements ICancellableEvent {

  private final BlockEntity blockEntity;
  private final List<ItemEntity> drops;
  private final Entity breaker;
  private final ItemStack tool;
  private int experience;
  private boolean canceled;

  public BlockDropsEvent(ServerLevel level, BlockPos pos, BlockState state, BlockEntity blockEntity, List<ItemEntity> drops, Entity breaker, ItemStack tool, int experience) {
    super(level, pos, state);
    this.blockEntity = blockEntity;
    this.drops = drops;
    this.breaker = breaker;
    this.tool = tool;
    this.experience = experience;
  }

  public List<ItemEntity> getDrops() {
    return drops;
  }

  public BlockEntity getBlockEntity() {
    return blockEntity;
  }

  public Entity getBreaker() {
    return breaker;
  }

  public ItemStack getTool() {
    return tool;
  }

  @Override
  public ServerLevel getLevel() {
    return (ServerLevel) super.getLevel();
  }

  public int getDroppedExperience() {
    return experience;
  }

  public void setDroppedExperience(int experience) {
    this.experience = experience;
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
