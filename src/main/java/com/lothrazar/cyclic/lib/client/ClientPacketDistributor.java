package com.lothrazar.cyclic.lib.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class ClientPacketDistributor {

  public static void sendToServer(CustomPacketPayload payload) {
    if (ClientPlayNetworking.canSend(payload.type())) {
      ClientPlayNetworking.send(payload);
    }
  }
}
