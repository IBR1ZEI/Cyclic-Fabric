package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.lothrazar.cyclic.lib.util.EnchantPowerBonus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.level.Level;

/** NeoForge getEnchantPowerBonus: blocks giving more than one bookshelf worth of power */
@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {

  @WrapOperation(method = "lambda$slotsChanged$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/EnchantingTableBlock;isValidBookShelf(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)Z"))
  private boolean cyclic$countBonus(Level level, BlockPos pos, BlockPos offset, Operation<Boolean> original, @Share("cyclicExtra") LocalIntRef extra) {
    boolean valid = original.call(level, pos, offset);
    if (valid) {
      float bonus = EnchantPowerBonus.get(level, pos.offset(offset));
      if (bonus > 1) {
        extra.set(extra.get() + Math.round(bonus) - 1);
      }
    }
    return valid;
  }

  @ModifyArg(method = "lambda$slotsChanged$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getEnchantmentCost(Lnet/minecraft/util/RandomSource;IILnet/minecraft/world/item/ItemStack;)I"), index = 2)
  private int cyclic$addBonus(int bookcases, @Share("cyclicExtra") LocalIntRef extra) {
    return Math.min(15, bookcases + extra.get());
  }
}
