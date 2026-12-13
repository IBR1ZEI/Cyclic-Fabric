package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.event.entity.player.BonemealEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

@Mixin(BoneMealItem.class)
public abstract class BoneMealItemMixin {

  @Unique
  private static final ThreadLocal<Player> CYCLIC_PLAYER = new ThreadLocal<>();

  @WrapOperation(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BoneMealItem;growCrop(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z"))
  private boolean cyclic$withPlayer(ItemStack stack, Level level, BlockPos pos, Operation<Boolean> original, @Local(argsOnly = true) UseOnContext context) {
    CYCLIC_PLAYER.set(context.getPlayer());
    try {
      return original.call(stack, level, pos);
    }
    finally {
      CYCLIC_PLAYER.remove();
    }
  }

  @Inject(method = "growCrop", at = @At("HEAD"), cancellable = true)
  private static void cyclic$bonemeal(ItemStack stack, Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
    BonemealEvent event = NeoForge.EVENT_BUS.post(new BonemealEvent(CYCLIC_PLAYER.get(), level, pos, level.getBlockState(pos), stack));
    if (event.isCanceled()) {
      cir.setReturnValue(event.isSuccessful());
    }
  }
}
