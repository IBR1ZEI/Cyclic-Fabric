package com.lothrazar.cyclic.item.lunchbox;

import com.lothrazar.cyclic.gui.ScreenBase;
import com.lothrazar.cyclic.registry.TextureRegistry;
import com.lothrazar.library.core.Const;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public class ScreenLunchbox extends ScreenBase<ContainerLunchbox> {

  public ScreenLunchbox(ContainerLunchbox screenContainer, Inventory inv, Component titleIn) {
    super(screenContainer, inv, titleIn);
  }

  @Override
  protected void init() {
    super.init();
  }

  @Override
  public void extractRenderState(GuiGraphicsExtractor ms, int mouseX, int mouseY, float partialTicks) {
    super.extractRenderState(ms, mouseX, mouseY, partialTicks);
  }

  @Override
  public void extractBackground(GuiGraphicsExtractor ms, int x, int y, float partialTicks) {
    this.drawBackground(ms, TextureRegistry.INVENTORY);
    for (int colPos = 0; colPos < ItemLunchbox.SLOTS; colPos++) {
      this.drawSlot(ms, 25 + colPos * Const.SQ, 35);
    }
  }

  /**
   * 1.20.1: overlay layer is tinted blue while the cursor in any (non creative) container screen carries something edible, white otherwise. 1.20.1 tints were RGB only, 26.1 tints are ARGB so alpha is forced opaque.
   */
  public static int getColour(ItemStack stack) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.player != null && mc.gui.screen() instanceof AbstractContainerScreen<?> && !(mc.gui.screen() instanceof CreativeModeInventoryScreen)) {
      ItemStack carried = mc.player.containerMenu.getCarried();
      if (carried.has(DataComponents.FOOD)) {
        return 0xFF0000FF;
      }
    }
    return 0xFFFFFFFF;
  }
}
