package com.lothrazar.cyclic.lib.event;

public interface ICancellableEvent {

  void setCanceled(boolean canceled);

  boolean isCanceled();
}
