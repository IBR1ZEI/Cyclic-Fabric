package com.lothrazar.cyclic.render;

import com.lothrazar.cyclic.event.PlayerAbilityEvents;
import com.lothrazar.cyclic.item.builder.BuilderActionType;
import com.lothrazar.cyclic.item.builder.BuilderItem;
import com.lothrazar.library.util.PlayerUtil;
import com.lothrazar.library.util.RenderUtil;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 1.20.1 EventRender#onCustomizeDebugText (Forge fired it every frame, not only with F3): builder scepter selected block next to the cross hair, and the remaining chorus_spectral noclip seconds.
 */
public class CyclicHudOverlay {

  public static final HudElement LAYER = (gg, deltaTracker) -> {
    Minecraft mc = Minecraft.getInstance();
    LocalPlayer player = mc.player;
    if (player == null || mc.gui.hud.isHidden()) {
      return;
    }
    ItemStack itemStackHeld = BuilderItem.getIfHeld(player);
    if (itemStackHeld.getItem() instanceof BuilderItem) {
      BlockState targetState = BuilderActionType.getBlockState(player.level(), itemStackHeld);
      if (targetState != null) {
        RenderUtil.drawStack(gg, new ItemStack(targetState.getBlock()));
        int slot = PlayerUtil.getFirstSlotWithBlock(player, targetState);
        if (slot < 0) {
          //nothing found
          int width = mc.getWindow().getGuiScaledWidth();
          int height = mc.getWindow().getGuiScaledHeight();
          RenderUtil.drawString(gg, "" + 0, width / 2 + 16, height / 2 + 12);
        }
      }
    }
    int ticks = PlayerAbilityEvents.getSpectatorTicks(player);
    if (ticks > 0) {
      int height = mc.getWindow().getGuiScaledHeight();
      RenderUtil.drawString(gg, "noClip " + (ticks / 20), 10, height - 10);
    }
  };
}
