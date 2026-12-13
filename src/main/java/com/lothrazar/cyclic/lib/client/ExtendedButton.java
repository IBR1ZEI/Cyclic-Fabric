package com.lothrazar.cyclic.lib.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Plain vanilla-style button that can be subclassed */
public class ExtendedButton extends Button {

  public ExtendedButton(int xPos, int yPos, int width, int height, Component displayString, OnPress handler) {
    this(xPos, yPos, width, height, displayString, handler, DEFAULT_NARRATION);
  }

  public ExtendedButton(int xPos, int yPos, int width, int height, Component displayString, OnPress handler, CreateNarration createNarration) {
    super(xPos, yPos, width, height, displayString, handler, createNarration);
  }

  @Override
  public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    this.extractDefaultSprite(graphics);
    this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
  }
}
