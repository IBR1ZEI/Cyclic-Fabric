package com.lothrazar.cyclic.lib.network;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class PacketDistributor {

  public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
    if (ServerPlayNetworking.canSend(player, payload.type())) {
      ServerPlayNetworking.send(player, payload);
    }
  }

  public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload) {
    for (ServerPlayer p : PlayerLookup.tracking(entity)) {
      sendToPlayer(p, payload);
    }
  }

  public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload) {
    sendToPlayersTrackingEntity(entity, payload);
    if (entity instanceof ServerPlayer sp) {
      sendToPlayer(sp, payload);
    }
  }

  public static void sendToPlayersInDimension(ServerLevel level, CustomPacketPayload payload) {
    for (ServerPlayer p : level.players()) {
      sendToPlayer(p, payload);
    }
  }

  public static void sendToAllPlayers(MinecraftServer server, CustomPacketPayload payload) {
    for (ServerPlayer p : server.getPlayerList().getPlayers()) {
      sendToPlayer(p, payload);
    }
  }
}
