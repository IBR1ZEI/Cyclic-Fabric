package com.lothrazar.cyclic.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.lothrazar.cyclic.lib.client.event.InputEvent;
import com.lothrazar.cyclic.lib.event.NeoForge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

  @Shadow
  @Final
  private Minecraft minecraft;

  @Shadow
  public abstract double xpos();

  @Shadow
  public abstract double ypos();

  @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
  private void cyclic$onScroll(long handle, double xoffset, double yoffset, CallbackInfo ci) {
    if (handle != minecraft.getWindow().handle() || minecraft.gui.overlay() != null || minecraft.gui.screen() != null || minecraft.player == null) {
      return;
    }
    boolean discreteScroll = minecraft.options.discreteMouseScroll().get();
    double sensitivity = minecraft.options.mouseWheelSensitivity().get();
    double dx = (discreteScroll ? Math.signum(xoffset) : xoffset) * sensitivity;
    double dy = (discreteScroll ? Math.signum(yoffset) : yoffset) * sensitivity;
    if (NeoForge.EVENT_BUS.post(new InputEvent.MouseScrollingEvent(dx, dy, xpos(), ypos())).isCanceled()) {
      ci.cancel();
    }
  }
}
