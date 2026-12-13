package com.lothrazar.cyclic.lib.event.entity.player;

import java.io.File;
import com.lothrazar.cyclic.lib.event.entity.living.LivingEvent;
import net.minecraft.world.entity.player.Player;

public abstract class PlayerEvent extends LivingEvent {

  private final Player player;

  public PlayerEvent(Player player) {
    super(player);
    this.player = player;
  }

  @Override
  public Player getEntity() {
    return player;
  }

  public static class Clone extends PlayerEvent {

    private final Player original;
    private final boolean wasDeath;

    public Clone(Player newPlayer, Player oldPlayer, boolean wasDeath) {
      super(newPlayer);
      this.original = oldPlayer;
      this.wasDeath = wasDeath;
    }

    public Player getOriginal() {
      return original;
    }

    public boolean isWasDeath() {
      return wasDeath;
    }
  }

  public static class PlayerLoggedInEvent extends PlayerEvent {

    public PlayerLoggedInEvent(Player player) {
      super(player);
    }
  }

  public static class PlayerRespawnEvent extends PlayerEvent {

    private final boolean endConquered;

    public PlayerRespawnEvent(Player player, boolean endConquered) {
      super(player);
      this.endConquered = endConquered;
    }

    public boolean isEndConquered() {
      return endConquered;
    }
  }

  public static class PlayerChangedDimensionEvent extends PlayerEvent {

    public PlayerChangedDimensionEvent(Player player) {
      super(player);
    }
  }

  public static class SaveToFile extends PlayerEvent {

    private final File dir;

    public SaveToFile(Player player, File dir) {
      super(player);
      this.dir = dir;
    }

    public File getPlayerDirectory() {
      return dir;
    }
  }

  public static class StartTracking extends PlayerEvent {

    private final net.minecraft.world.entity.Entity target;

    public StartTracking(Player player, net.minecraft.world.entity.Entity target) {
      super(player);
      this.target = target;
    }

    public net.minecraft.world.entity.Entity getTarget() {
      return target;
    }
  }
}
