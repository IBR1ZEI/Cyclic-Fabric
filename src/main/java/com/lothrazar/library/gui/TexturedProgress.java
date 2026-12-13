package com.lothrazar.library.gui;

import java.util.ArrayList;
import java.util.List;
import com.lothrazar.library.core.Const;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class TexturedProgress {

  protected final Font font;
  protected final int x;
  protected final int y;
  protected final int width;
  protected final int height;
  protected final Identifier texture;
  public int guiLeft;
  public int guiTop;
  public int max = 1;
  protected boolean topDown = true;

  public TexturedProgress(Font parent, int x, int y, Identifier texture) {
    this(parent, x, y, 14, 14, texture);
  }

  public TexturedProgress(Font parent, int x, int y, int width, int height, Identifier texture) {
    this.font = parent;
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
    this.texture = texture;
  }

  public boolean isMouseover(int mouseX, int mouseY) {
    return guiLeft + x <= mouseX && mouseX <= guiLeft + x + width
        && guiTop + y <= mouseY && mouseY <= guiTop + y + height;
  }

  public void draw(GuiGraphicsExtractor gg, float current) {
    int relX;
    int relY;
    relX = guiLeft + x;
    relY = guiTop + y;
    if (this.topDown) {
      gg.blit(RenderPipelines.GUI_TEXTURED, texture, relX, relY, 0, 0, width, height, width, height * 2);
      int rHeight = height - (int) (height * Math.min(current / max, 1.0F));
      gg.blit(RenderPipelines.GUI_TEXTURED, texture, relX, relY, 0, height, width, rHeight, width, height * 2);
    }
    else { //Left-Right mode
      gg.blit(RenderPipelines.GUI_TEXTURED, texture, relX, relY, 0, height, width, height, width, height * 2);
      int rWidth = (int) (width * Math.min(current / max, 1.0F));
      if (current != 0) {
        gg.blit(RenderPipelines.GUI_TEXTURED, texture, relX, relY, 0, 0, width - rWidth, height, width, height * 2);
      }
    }
  }

  public void renderHoveredToolTip(GuiGraphicsExtractor gg, int mouseX, int mouseY, int curr) {
    List<Component> list = getTooltipLines(mouseX, mouseY, curr);
    if (!list.isEmpty()) {
      gg.setComponentTooltipForNextFrame(font, list, mouseX, mouseY);
    }
  }

  /** Tooltip lines when hovered, for recipe viewers that draw tooltips themselves. */
  public List<Component> getTooltipLines(int mouseX, int mouseY, int curr) {
    List<Component> list = new ArrayList<>();
    if (this.isMouseover(mouseX, mouseY) && curr > 0) {
      String display = "";
      int seconds = curr / Const.TICKS_PER_SEC;
      if (curr > Const.TICKS_PER_SEC * 60) {
        //if more than 120 secs which is two minutes
        int minutes = seconds / 60;
        int remainder = seconds % 60;
        display = minutes + "m " + remainder + "s";
      }
      else if (curr > Const.TICKS_PER_SEC * 5) {
        //if more than 20 seconds, show seconds not ticks 
        display = seconds + "s";
      }
      else {
        display = curr + "t";
      }
      list.add(Component.translatable(display));
    }
    return list;
  }

  public void setTopDown(boolean topDown) {
    this.topDown = topDown;
  }
}
