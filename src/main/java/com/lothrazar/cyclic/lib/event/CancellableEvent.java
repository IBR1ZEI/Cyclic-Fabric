package com.lothrazar.cyclic.lib.event;

public abstract class CancellableEvent extends Event implements ICancellableEvent {

  private boolean canceled = false;

  @Override
  public void setCanceled(boolean canceled) {
    this.canceled = canceled;
  }

  @Override
  public boolean isCanceled() {
    return canceled;
  }
}
