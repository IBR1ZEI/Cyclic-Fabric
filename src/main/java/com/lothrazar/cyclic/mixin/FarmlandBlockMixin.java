package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.lothrazar.cyclic.lib.util.FarmlandWaterManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FarmlandBlock;

@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockMixin {

  @Inject(method = "isNearWater", at = @At("HEAD"), cancellable = true)
  private static void cyclic$waterTicket(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
    if (FarmlandWaterManager.hasBlockWaterTicket(level, pos)) {
      cir.setReturnValue(true);
    }
  }
}
