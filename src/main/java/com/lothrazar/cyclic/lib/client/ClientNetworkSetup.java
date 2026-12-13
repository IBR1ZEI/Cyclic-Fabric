package com.lothrazar.cyclic.lib.client;

import com.lothrazar.cyclic.lib.network.IPayloadContext;
import com.lothrazar.cyclic.lib.network.IPayloadHandler;
import com.lothrazar.cyclic.lib.network.PayloadRegistrar;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

public class ClientNetworkSetup {

  public static void registerClientReceivers() {
    for (PayloadRegistrar.ClientHandler<?> h : PayloadRegistrar.CLIENT_HANDLERS) {
      register(h);
    }
  }

  private static <T extends CustomPacketPayload> void register(PayloadRegistrar.ClientHandler<T> h) {
    IPayloadHandler<T> handler = h.handler();
    ClientPlayNetworking.registerGlobalReceiver(h.type(), (payload, ctx) -> handler.handle(payload, new IPayloadContext() {

      @Override
      public Player player() {
        return ctx.player();
      }

      @Override
      public void enqueueWork(Runnable task) {
        Minecraft.getInstance().execute(task);
      }
    }));
  }
}
