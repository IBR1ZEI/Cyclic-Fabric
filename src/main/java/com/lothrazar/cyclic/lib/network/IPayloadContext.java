package com.lothrazar.cyclic.lib.network;

import net.minecraft.world.entity.player.Player;

public interface IPayloadContext {

  /** server side: the sending player; client side: the local player */
  Player player();

  void enqueueWork(Runnable task);
}
