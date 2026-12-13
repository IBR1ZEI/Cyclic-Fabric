package com.lothrazar.cyclic.item.food;

import com.lothrazar.cyclic.registry.PotionEffectRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import com.lothrazar.cyclic.lib.config.ModConfigSpec;

public class EdibleSpecItem extends FoodItemWithEffects {

  public static ModConfigSpec.IntValue TICKS;

  public EdibleSpecItem(Properties properties) {
    super(properties.rarity(Rarity.EPIC).food(new FoodProperties.Builder()
        .nutrition(1).saturationModifier(0).alwaysEdible()
        .build()), new Settings().tooltip());
  }

  private static final int COOLDOWN = 2;

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
    if (entity instanceof net.minecraft.world.entity.player.Player player && !player.getCooldowns().isOnCooldown(stack)) {
      player.getCooldowns().addCooldown(stack, COOLDOWN);
      if (!level.isClientSide()) {
        com.lothrazar.cyclic.event.PlayerAbilityEvents.addSpectatorTicks(player, TICKS.get());
      }
    }
    return super.finishUsingItem(stack, level, entity);
  }
}
