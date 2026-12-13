package com.lothrazar.cyclic.lib.client.event;

import com.lothrazar.cyclic.lib.event.CancellableEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

public abstract class ScreenEvent extends CancellableEvent {

  private final Screen screen;

  protected ScreenEvent(Screen screen) {
    this.screen = screen;
  }

  public Screen getScreen() {
    return screen;
  }

  public abstract static class MouseInput extends ScreenEvent {

    private final MouseButtonEvent info;

    protected MouseInput(Screen screen, MouseButtonEvent info) {
      super(screen);
      this.info = info;
    }

    public double getMouseX() {
      return info.x();
    }

    public double getMouseY() {
      return info.y();
    }

    public int getButton() {
      return info.button();
    }

    public MouseButtonEvent getMouseButtonEvent() {
      return info;
    }
  }

  public abstract static class MouseButtonPressed extends MouseInput {

    protected MouseButtonPressed(Screen screen, MouseButtonEvent info) {
      super(screen, info);
    }

    public static class Pre extends MouseButtonPressed {

      public Pre(Screen screen, MouseButtonEvent info) {
        super(screen, info);
      }
    }
  }

  public abstract static class MouseButtonReleased extends MouseInput {

    protected MouseButtonReleased(Screen screen, MouseButtonEvent info) {
      super(screen, info);
    }

    public static class Pre extends MouseButtonReleased {

      public Pre(Screen screen, MouseButtonEvent info) {
        super(screen, info);
      }
    }
  }
}
