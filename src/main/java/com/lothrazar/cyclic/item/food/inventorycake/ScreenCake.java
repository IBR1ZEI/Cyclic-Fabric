package com.lothrazar.cyclic.item.food.inventorycake;

import com.lothrazar.cyclic.gui.ScreenBase;
import com.lothrazar.cyclic.registry.TextureRegistry;
import com.lothrazar.library.core.Const;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ScreenCake extends ScreenBase<ContainerCake> {

  public ScreenCake(ContainerCake screenContainer, Inventory inv, Component titleIn) {
    super(screenContainer, inv, titleIn);
  }

  @Override
  public void extractBackground(GuiGraphicsExtractor ms, int mouseX, int mouseY, float partialTicks) {
    this.drawBackground(ms, TextureRegistry.INVENTORY);
    for (int row = 0; row < 3; row++) {
      for (int i = 0; i < 9; i++) {
        int y = 16 + row * Const.SQ;
        this.drawSlot(ms, 7 + i * Const.SQ, y);
      }
    }
  }
}
