package com.lothrazar.cyclic.item.equipment;

import com.lothrazar.library.util.SoundUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class AmethystHoeItem extends Item {

  public AmethystHoeItem(ToolMaterial t, float db, float attackspeed, Properties prop) {
    super(prop.hoe(t, db, attackspeed));
  }

  @Override
  public InteractionResult useOn(UseOnContext cont) {
    if (cont.getPlayer() instanceof ServerPlayer) {
      SoundUtil.playSound(cont.getPlayer(), SoundEvents.AMETHYST_CLUSTER.breakSound().orElseThrow().value());
    }
    return super.useOn(cont);
  }

  @Override
  public boolean mineBlock(ItemStack s, Level w, BlockState state, BlockPos pos, LivingEntity entity) {
    if (w instanceof ServerLevel) {
      SoundUtil.playSoundFromServer((ServerLevel) w, pos, SoundEvents.AMETHYST_CLUSTER.breakSound().orElseThrow().value());
    }
    return super.mineBlock(s, w, state, pos, entity);
  }
}
