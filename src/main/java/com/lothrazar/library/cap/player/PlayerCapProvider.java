package com.lothrazar.library.cap.player;

import com.lothrazar.library.FutureLibMod;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;

public class PlayerCapProvider {

  /**
   * Per-player mana storage, persists across death and dimension changes.
   */
  public static final AttachmentType<PlayerCapabilityStorage> PLAYER_MANA = AttachmentRegistry.create(
      Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "player_mana"),
      b -> b.initializer(PlayerCapabilityStorage::new).persistent(PlayerCapabilityStorage.CODEC.codec()).copyOnDeath());

  public static void init() {}
}
