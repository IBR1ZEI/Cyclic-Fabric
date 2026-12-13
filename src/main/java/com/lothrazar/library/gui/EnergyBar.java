package com.lothrazar.library.gui;

import java.util.ArrayList;
import java.util.List;

import com.lothrazar.library.FutureLibMod;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class EnergyBar {

  public static final Identifier ENERGY_BAR = Identifier.fromNamespaceAndPath(FutureLibMod.MODID, "textures/gui/energy_bar.png");
  private int x = 154;
  private int y = 8;
  public int capacity;
  private int width = 16;
  private int height = 62;
  public int guiLeft;
  public int guiTop;
  public boolean visible = true;
  private final Font font;

  public EnergyBar(Font font, int cap) {
    this.capacity = cap;
    this.font = font;
  }

  public boolean isMouseover(int mouseX, int mouseY) {
    return guiLeft + x < mouseX && mouseX < guiLeft + x + width
        && guiTop + y < mouseY && mouseY < guiTop + y + getHeight();
  }

  public void draw(GuiGraphicsExtractor gg, float energ) {
    if (!visible) {
      return;
    }
    int relX = guiLeft + x;
    int relY = guiTop + y;
    gg.blit(RenderPipelines.GUI_TEXTURED, ENERGY_BAR, relX, relY, 16, 0, width, getHeight(), 32, getHeight());
    final float pct = Math.min(energ / capacity, 1.0F);
    gg.blit(RenderPipelines.GUI_TEXTURED, ENERGY_BAR, relX, relY, 0, 0, width, getHeight() - (int) (getHeight() * pct), 32, getHeight());
  }

  public void renderHoveredToolTip(GuiGraphicsExtractor ms, int mouseX, int mouseY, int energ) {
    List<Component> list = getTooltipLines(mouseX, mouseY, energ);
    if (!list.isEmpty()) {
      ms.setComponentTooltipForNextFrame(font, list, mouseX, mouseY);
    }
  }

  /** Tooltip lines when hovered, for recipe viewers that draw tooltips themselves (mouse relative to the same origin as guiLeft/guiTop). */
  public List<Component> getTooltipLines(int mouseX, int mouseY, int energ) {
    List<Component> list = new ArrayList<>();
    if (visible && this.isMouseover(mouseX, mouseY)) {
      list.add(Component.translatable(energ + "/" + this.capacity));
    }
    return list;
  }

  public int getHeight() {
    return height;
  }

  public void setHeight(int height) {
    this.height = height;
  }
}
