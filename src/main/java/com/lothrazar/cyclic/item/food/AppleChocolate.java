package com.lothrazar.cyclic.item.food;

import com.lothrazar.cyclic.item.ItemBaseCyclic;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;


public class AppleChocolate extends ItemBaseCyclic {

  public AppleChocolate(Properties properties) {
    super(properties);
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level worldIn, LivingEntity entityLiving) {
    //    if (!worldIn.isRemote) entityLiving.curePotionEffects(stack); // FORGE - move up so stack.shrink does not turn stack into air
    curePotionEffects(entityLiving, stack);
    return super.finishUsingItem(stack, worldIn, entityLiving);
  }

  private boolean curePotionEffects(LivingEntity entityLiving, ItemStack curativeItem) {
    boolean ret = false;
    java.util.List<Holder<MobEffect>> toRemove = new java.util.ArrayList<>();
    for (MobEffectInstance effect : entityLiving.getActiveEffects()) {
      if (effect.getEffect().value().isBeneficial() == false) {
        //dont remove beneficial potions though such as speed, fire prot, night vision
        toRemove.add(effect.getEffect());
      }
    }
    for (Holder<MobEffect> e : toRemove) {
      if (entityLiving.removeEffect(e)) { // Remove event can veto, like 1.20.1
        ret = true;
        if (entityLiving instanceof Player player) {
          player.getCooldowns().addCooldown(curativeItem, 30);
        }
      }
    }
    return ret;
  }
}
