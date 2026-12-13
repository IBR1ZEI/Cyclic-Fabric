package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.lothrazar.cyclic.block.TileBlockEntityCyclic;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cyclic tiles implement Container only for recipe matching. On Forge 1.20.1 vanilla hoppers went through the sided item capability instead; hiding the Container here makes Fabric's transfer hook use ItemStorage.SIDED the same way.
 */
@Mixin(HopperBlockEntity.class)
public class HopperContainerMixin {

  @Inject(method = "getBlockContainer", at = @At("HEAD"), cancellable = true)
  private static void cyclic$skipCyclicContainer(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<Container> cir) {
    if (state.hasBlockEntity() && level.getBlockEntity(pos) instanceof TileBlockEntityCyclic) {
      cir.setReturnValue(null);
    }
  }
}
