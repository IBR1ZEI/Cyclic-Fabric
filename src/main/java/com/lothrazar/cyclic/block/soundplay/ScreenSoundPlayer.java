package com.lothrazar.cyclic.block.soundplay;

import com.lothrazar.cyclic.gui.ScreenBase;
import com.lothrazar.cyclic.registry.TextureRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ScreenSoundPlayer extends ScreenBase<ContainerSoundPlayer> {

  public ScreenSoundPlayer(ContainerSoundPlayer screenContainer, Inventory inv, Component titleIn) {
    super(screenContainer, inv, titleIn);
  }

  @Override
  public void extractRenderState(GuiGraphicsExtractor ms) {
    super.extractRenderState(ms);
  }

  @Override
  protected void extractLabels(GuiGraphicsExtractor ms) {
    int mouseX = ms.mouseX();
    int mouseY = ms.mouseY();
    this.drawButtonTooltips(ms, mouseX, mouseY);
    this.drawName(ms, this.title.getString());
  }

  @Override
  public void extractBackground(GuiGraphicsExtractor ms) {
    this.drawBackground(ms, TextureRegistry.INVENTORY);
    this.drawSlot(ms, 80, 34, TextureRegistry.SLOT_SOUND);
  }
}
