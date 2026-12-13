package com.lothrazar.cyclic.mixin;

import java.util.ArrayList;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.event.level.BlockDropsEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** BlockDropsEvent (experience part only): remembers the breaker while drops are spawned */
@Mixin(Block.class)
public abstract class BlockExperienceMixin {

  @Unique
  private static final ThreadLocal<Object[]> CYCLIC_CONTEXT = new ThreadLocal<>();

  @WrapMethod(method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V")
  private static void cyclic$breaker(BlockState state, Level level, BlockPos pos, @Nullable BlockEntity be, @Nullable Entity breaker, ItemStack tool, Operation<Void> original) {
    Object[] prev = CYCLIC_CONTEXT.get();
    CYCLIC_CONTEXT.set(new Object[] { state, be, breaker, tool });
    try {
      original.call(state, level, pos, be, breaker, tool);
    }
    finally {
      CYCLIC_CONTEXT.set(prev);
    }
  }

  @ModifyArg(method = "tryDropExperience", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;popExperience(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;I)V"), index = 2)
  private int cyclic$experience(ServerLevel level, BlockPos pos, int amount) {
    Object[] ctx = CYCLIC_CONTEXT.get();
    if (ctx == null || ctx[2] == null) {
      return amount;
    }
    BlockDropsEvent event = NeoForge.EVENT_BUS.post(new BlockDropsEvent(level, pos, (BlockState) ctx[0], (BlockEntity) ctx[1], new ArrayList<>(), (Entity) ctx[2], (ItemStack) ctx[3], amount));
    return event.isCanceled() ? 0 : event.getDroppedExperience();
  }
}
