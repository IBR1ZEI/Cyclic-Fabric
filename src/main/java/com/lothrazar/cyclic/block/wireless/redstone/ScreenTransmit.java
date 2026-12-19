package com.lothrazar.cyclic.block.wireless.redstone;

import com.lothrazar.cyclic.gui.ButtonMachineField;
import com.lothrazar.cyclic.gui.ScreenBase;
import com.lothrazar.cyclic.gui.TextureEnum;
import com.lothrazar.cyclic.registry.TextureRegistry;
import com.lothrazar.library.core.Const;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ScreenTransmit extends ScreenBase<ContainerTransmit> {

  private ButtonMachineField btnRender;

  public ScreenTransmit(ContainerTransmit screenContainer, Inventory inv, Component titleIn) {
    super(screenContainer, inv, titleIn);
  }

  @Override
  public void init() {
    super.init();
    super.init();
    int x, y;
    x = leftPos + 8;
    y = topPos + 16;
    btnRender = addRenderableWidget(new ButtonMachineField(x, y, TileWirelessTransmit.Fields.RENDER.ordinal(),
        menu.tile.getBlockPos(), TextureEnum.RENDER_HIDE, TextureEnum.RENDER_SHOW, "gui.cyclic.render"));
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
    this.drawName(ms, title.getString());
    btnRender.onValueUpdate(menu.tile);
  }

  @Override
  public void extractBackground(GuiGraphicsExtractor ms) {
    this.drawBackground(ms, TextureRegistry.INVENTORY);
    for (int s = 0; s < 9; s++) {
      this.drawSlot(ms, 8 + 18 * s, 48, TextureRegistry.SLOT_GPS, Const.SQ);
    }
  }
}
