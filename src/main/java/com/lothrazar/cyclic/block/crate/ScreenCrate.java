package com.lothrazar.cyclic.block.crate;

import com.lothrazar.cyclic.gui.ScreenBase;
import com.lothrazar.cyclic.registry.TextureRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ScreenCrate extends ScreenBase<ContainerCrate> {

  public ScreenCrate(ContainerCrate screenContainer, Inventory inv, Component titleIn) {
    super(screenContainer, inv, titleIn, 176, 256);
  }

  @Override
  public void init() {
    super.init();
  }

  @Override
  public void extractRenderState(GuiGraphicsExtractor ms) {
    super.extractRenderState(ms);
  }

  @Override
  protected void extractLabels(GuiGraphicsExtractor ms) {
  }

  @Override
  public void extractBackground(GuiGraphicsExtractor ms) {
    this.drawBackground(ms, TextureRegistry.INVENTORY_LARGE);
  }
}
