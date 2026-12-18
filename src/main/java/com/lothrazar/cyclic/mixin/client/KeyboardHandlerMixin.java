package com.lothrazar.cyclic.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.lothrazar.cyclic.lib.client.event.InputEvent;
import com.lothrazar.cyclic.lib.event.NeoForge;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {

  // 26.3: KeyEvent#scancode -> keycode (now the SDL keycode; key is the physical scancode)
  @Inject(method = "keyPress", at = @At("TAIL"))
  private void cyclic$keyPress(long handle, int action, KeyEvent event, CallbackInfo ci) {
    NeoForge.EVENT_BUS.post(new InputEvent.Key(event.key(), event.keycode(), action, event.modifiers()));
  }
}
