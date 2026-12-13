package com.lothrazar.cyclic.registry;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.capabilities.livingentity.LivingEntityCapabilityStorage;
import com.lothrazar.cyclic.capabilities.player.PlayerCyclicAttachment;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;

public class AttachmentRegistry {

  public static final AttachmentType<LivingEntityCapabilityStorage> BEACON_SPONGE_TARGET = net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry.create(
      Identifier.fromNamespaceAndPath(ModCyclic.MODID, "beacon_sponge_target"),
      b -> b.initializer(LivingEntityCapabilityStorage::new));
  public static final AttachmentType<PlayerCyclicAttachment> CYCLIC_PLAYER = net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry.create(
      Identifier.fromNamespaceAndPath(ModCyclic.MODID, "cyclic_player"),
      b -> b.initializer(PlayerCyclicAttachment::new).persistent(PlayerCyclicAttachment.CODEC.codec()).copyOnDeath());

  /** chorus_spectral noclip ticks remaining; server authoritative, synced to the owning client so both sides set noPhysics */
  public static final AttachmentType<Integer> SPECTATOR_TICKS = net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry.create(
      Identifier.fromNamespaceAndPath(ModCyclic.MODID, "spectator_ticks"),
      b -> b.persistent(com.mojang.serialization.Codec.INT)
          .syncWith(net.minecraft.network.codec.ByteBufCodecs.VAR_INT, net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate.targetOnly()));

  public static void init() {}
}
