package com.lothrazar.cyclic.event;

import com.lothrazar.cyclic.registry.AttachmentRegistry;
import net.minecraft.world.entity.player.Player;

/**
 * 1.20.1 PlayerAbilityEvents: chorus_spectral noclip countdown. Called from LivingTickMixin on both logical sides; the server owns the counter and syncs it to the owning client.
 */
public class PlayerAbilityEvents {

  private static final int DISABLE_OFFSET = 6;

  public static void addSpectatorTicks(Player player, int ticks) {
    player.setAttached(AttachmentRegistry.SPECTATOR_TICKS, getSpectatorTicks(player) + ticks);
  }

  public static int getSpectatorTicks(Player player) {
    Integer ticks = player.getAttached(AttachmentRegistry.SPECTATOR_TICKS);
    return ticks == null ? 0 : ticks;
  }

  public static void onLivingTick(Player player) {
    int ticks = getSpectatorTicks(player);
    if (ticks <= 0) {
      return;
    }
    player.noPhysics = ticks > DISABLE_OFFSET;
    if (!player.level().isClientSide()) {
      ticks--;
      player.setAttached(AttachmentRegistry.SPECTATOR_TICKS, ticks <= 0 ? null : ticks);
    }
  }
}
