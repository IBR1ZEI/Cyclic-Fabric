package com.lothrazar.cyclic.lib.network;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/**
 * Registers custom payloads with Fabric networking. Client bound handlers are stored and installed by the client entrypoint.
 */
public class PayloadRegistrar {

  public record ClientHandler<T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type, IPayloadHandler<T> handler) {}

  public static final List<ClientHandler<?>> CLIENT_HANDLERS = new ArrayList<>();

  public <T extends CustomPacketPayload> PayloadRegistrar playToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
    PayloadTypeRegistry.serverboundPlay().register(type, codec);
    ServerPlayNetworking.registerGlobalReceiver(type, (payload, ctx) -> handler.handle(payload, new IPayloadContext() {

      @Override
      public Player player() {
        return ctx.player();
      }

      @Override
      public void enqueueWork(Runnable task) {
        ctx.server().execute(task);
      }
    }));
    return this;
  }

  public <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
    PayloadTypeRegistry.clientboundPlay().register(type, codec);
    CLIENT_HANDLERS.add(new ClientHandler<>(type, handler));
    return this;
  }
}
