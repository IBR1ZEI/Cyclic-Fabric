package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.event.entity.player.ArrowLooseEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Mixin(BowItem.class)
public abstract class BowItemMixin {

  @Inject(method = "releaseUsing", at = @At("HEAD"), cancellable = true)
  private void cyclic$arrowLoose(ItemStack stack, Level level, LivingEntity entity, int remainingTime, CallbackInfoReturnable<Boolean> cir) {
    if (entity instanceof Player player) {
      boolean hasAmmo = !player.getProjectile(stack).isEmpty();
      int charge = ((BowItem) (Object) this).getUseDuration(stack, entity) - remainingTime;
      if (NeoForge.EVENT_BUS.post(new ArrowLooseEvent(player, stack, level, charge, hasAmmo)).isCanceled()) {
        cir.setReturnValue(false);
      }
    }
  }
}
