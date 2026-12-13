package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.event.entity.player.ItemEntityPickupEvent;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

@Mixin(ItemEntity.class)
public abstract class ItemEntityPickupMixin {

  @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
  private void cyclic$pickupPre(Player player, CallbackInfo ci) {
    ItemEntity self = (ItemEntity) (Object) this;
    if (self.level().isClientSide()) {
      return;
    }
    ItemEntityPickupEvent.Pre event = NeoForge.EVENT_BUS.post(new ItemEntityPickupEvent.Pre(player, self));
    if (event.canPickup() == TriState.FALSE || self.getItem().isEmpty()) {
      if (self.getItem().isEmpty()) {
        self.discard();
      }
      ci.cancel();
    }
  }
}
