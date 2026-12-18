package com.lothrazar.cyclic.block.wireless.item;

import com.lothrazar.cyclic.gui.ButtonMachineField;
import com.lothrazar.cyclic.gui.ScreenBase;
import com.lothrazar.cyclic.registry.TextureRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ScreenWirelessItem extends ScreenBase<ContainerWirelessItem> {

  private ButtonMachineField btnRedstone;

  public ScreenWirelessItem(ContainerWirelessItem screenContainer, Inventory inv, Component titleIn) {
    super(screenContainer, inv, titleIn);
  }

  @Override
  public void init() {
    super.init();
    int x, y;
    x = leftPos + 6;
    y = topPos + 6;
    btnRedstone = addRenderableWidget(new ButtonMachineField(x, y, TileWirelessItem.Fields.REDSTONE.ordinal(), menu.tile.getBlockPos()));
  }

  @Override
  public void extractRenderState(GuiGraphicsExtractor ms) {
    super.extractRenderState(ms);
    btnRedstone.onValueUpdate(menu.tile);
  }

  @Override
  protected void extractLabels(GuiGraphicsExtractor ms) {
    int mouseX = ms.mouseX();
    int mouseY = ms.mouseY();
    this.drawButtonTooltips(ms, mouseX, mouseY);
    this.drawName(ms, title.getString());
  }

  @Override
  public void extractBackground(GuiGraphicsExtractor ms) {
    this.drawBackground(ms, TextureRegistry.INVENTORY);
    this.drawSlot(ms, 79, 35, TextureRegistry.SLOT_GPS);
    this.drawSlot(ms, 142, 35);
  }
}
