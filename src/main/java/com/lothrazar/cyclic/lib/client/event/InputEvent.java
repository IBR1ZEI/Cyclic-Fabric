package com.lothrazar.cyclic.lib.client.event;

import com.lothrazar.cyclic.lib.event.CancellableEvent;
import com.lothrazar.cyclic.lib.event.Event;

public abstract class InputEvent extends Event {

  public static class Key extends InputEvent {

    private final int key, scanCode, action, modifiers;

    public Key(int key, int scanCode, int action, int modifiers) {
      this.key = key;
      this.scanCode = scanCode;
      this.action = action;
      this.modifiers = modifiers;
    }

    public int getKey() {
      return key;
    }

    public int getScanCode() {
      return scanCode;
    }

    public int getAction() {
      return action;
    }

    public int getModifiers() {
      return modifiers;
    }
  }

  public static class MouseScrollingEvent extends CancellableEvent {

    private final double scrollDeltaX, scrollDeltaY, mouseX, mouseY;

    public MouseScrollingEvent(double scrollDeltaX, double scrollDeltaY, double mouseX, double mouseY) {
      this.scrollDeltaX = scrollDeltaX;
      this.scrollDeltaY = scrollDeltaY;
      this.mouseX = mouseX;
      this.mouseY = mouseY;
    }

    public double getScrollDeltaX() {
      return scrollDeltaX;
    }

    public double getScrollDeltaY() {
      return scrollDeltaY;
    }

    public double getMouseX() {
      return mouseX;
    }

    public double getMouseY() {
      return mouseY;
    }
  }
}
