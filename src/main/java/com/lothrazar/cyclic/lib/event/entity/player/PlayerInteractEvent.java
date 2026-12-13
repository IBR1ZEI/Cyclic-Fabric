package com.lothrazar.cyclic.lib.event.entity.player;

import com.lothrazar.cyclic.lib.event.ICancellableEvent;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public abstract class PlayerInteractEvent extends PlayerEvent {

  private final InteractionHand hand;
  private final BlockPos pos;
  private final Direction face;

  protected PlayerInteractEvent(Player player, InteractionHand hand, BlockPos pos, Direction face) {
    super(player);
    this.hand = hand;
    this.pos = pos;
    this.face = face;
  }

  public InteractionHand getHand() {
    return hand;
  }

  public ItemStack getItemStack() {
    return hand == null ? ItemStack.EMPTY : getEntity().getItemInHand(hand);
  }

  public BlockPos getPos() {
    return pos;
  }

  public Direction getFace() {
    return face;
  }

  public Level getLevel() {
    return getEntity().level();
  }

  /** base for cancellable interactions that can provide a result */
  public abstract static class Cancellable extends PlayerInteractEvent implements ICancellableEvent {

    private boolean canceled;
    private InteractionResult cancellationResult = InteractionResult.PASS;

    protected Cancellable(Player player, InteractionHand hand, BlockPos pos, Direction face) {
      super(player, hand, pos, face);
    }

    @Override
    public void setCanceled(boolean c) {
      canceled = c;
    }

    @Override
    public boolean isCanceled() {
      return canceled;
    }

    public InteractionResult getCancellationResult() {
      return cancellationResult;
    }

    public void setCancellationResult(InteractionResult result) {
      this.cancellationResult = result;
    }
  }

  public static class EntityInteract extends Cancellable {

    private final Entity target;

    public EntityInteract(Player player, InteractionHand hand, Entity target) {
      super(player, hand, target.blockPosition(), null);
      this.target = target;
    }

    public Entity getTarget() {
      return target;
    }
  }

  public static class EntityInteractSpecific extends EntityInteract {

    public EntityInteractSpecific(Player player, InteractionHand hand, Entity target) {
      super(player, hand, target);
    }
  }

  public static class RightClickBlock extends Cancellable {

    private final BlockHitResult hitVec;
    private TriState useBlock = TriState.DEFAULT;
    private TriState useItem = TriState.DEFAULT;

    public RightClickBlock(Player player, InteractionHand hand, BlockPos pos, BlockHitResult hitVec) {
      super(player, hand, pos, hitVec.getDirection());
      this.hitVec = hitVec;
    }

    public BlockHitResult getHitVec() {
      return hitVec;
    }

    public TriState getUseBlock() {
      return useBlock;
    }

    public TriState getUseItem() {
      return useItem;
    }

    public void setUseBlock(TriState v) {
      useBlock = v;
    }

    public void setUseItem(TriState v) {
      useItem = v;
    }
  }

  public static class RightClickItem extends Cancellable {

    public RightClickItem(Player player, InteractionHand hand) {
      super(player, hand, player.blockPosition(), null);
    }
  }

  public static class LeftClickBlock extends Cancellable {

    public LeftClickBlock(Player player, BlockPos pos, Direction face) {
      super(player, InteractionHand.MAIN_HAND, pos, face);
    }
  }
}
