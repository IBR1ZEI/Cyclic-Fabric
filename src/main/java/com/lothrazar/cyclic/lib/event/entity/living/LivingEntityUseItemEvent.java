package com.lothrazar.cyclic.lib.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class LivingEntityUseItemEvent extends LivingEvent {

  private final ItemStack item;
  private int duration;

  protected LivingEntityUseItemEvent(LivingEntity entity, ItemStack item, int duration) {
    super(entity);
    this.item = item;
    this.duration = duration;
  }

  public ItemStack getItem() {
    return item;
  }

  public int getDuration() {
    return duration;
  }

  public void setDuration(int duration) {
    this.duration = duration;
  }

  public static class Finish extends LivingEntityUseItemEvent {

    private ItemStack result;

    public Finish(LivingEntity entity, ItemStack item, int duration, ItemStack result) {
      super(entity, item, duration);
      this.result = result;
    }

    public ItemStack getResultStack() {
      return result;
    }

    public void setResultStack(ItemStack result) {
      this.result = result;
    }
  }

  public static class Start extends LivingEntityUseItemEvent implements com.lothrazar.cyclic.lib.event.ICancellableEvent {

    private boolean canceled;

    public Start(LivingEntity entity, ItemStack item, int duration) {
      super(entity, item, duration);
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

  public static class Tick extends LivingEntityUseItemEvent implements com.lothrazar.cyclic.lib.event.ICancellableEvent {

    private boolean canceled;

    public Tick(LivingEntity entity, ItemStack item, int duration) {
      super(entity, item, duration);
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

  public static class Stop extends LivingEntityUseItemEvent implements com.lothrazar.cyclic.lib.event.ICancellableEvent {

    private boolean canceled;

    public Stop(LivingEntity entity, ItemStack item, int duration) {
      super(entity, item, duration);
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
}
