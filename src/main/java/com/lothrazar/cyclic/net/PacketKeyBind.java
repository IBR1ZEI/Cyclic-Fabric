package com.lothrazar.cyclic.net;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.item.food.inventorycake.ItemCakeInventory;
import com.lothrazar.cyclic.lib.network.IPayloadContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/** client key bind pressed (inventory cake key) */
public class PacketKeyBind implements CustomPacketPayload {

  public static final CustomPacketPayload.Type<PacketKeyBind> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "packet_key_bind"));
  public static final StreamCodec<RegistryFriendlyByteBuf, PacketKeyBind> STREAM_CODEC = StreamCodec.of(
      (buf, msg) -> buf.writeUtf(msg.action), buf -> new PacketKeyBind(buf.readUtf()));
  private final String action;

  public PacketKeyBind(String s) {
    action = s;
  }

  @Override
  public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static void handle(PacketKeyBind message, IPayloadContext context) {
    context.enqueueWork(() -> {
      if (context.player() instanceof ServerPlayer sender) {
        ItemCakeInventory.onKeyPressed(sender);
      }
    });
  }
}
