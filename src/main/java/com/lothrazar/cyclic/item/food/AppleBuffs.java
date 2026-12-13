package com.lothrazar.cyclic.item.food;

import java.util.function.Consumer;
import com.lothrazar.cyclic.item.ItemBaseCyclic;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

/** 1.20.1 buff apples: tooltip lists each effect name and potency only (no duration) */
public class AppleBuffs extends ItemBaseCyclic {

  public AppleBuffs(Properties properties) {
    super(properties);
  }

  @Override
  public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltip, TooltipFlag flag) {
    Consumable consumable = stack.get(DataComponents.CONSUMABLE);
    if (consumable == null) {
      return;
    }
    consumable.onConsumeEffects().stream()
        .filter(ApplyStatusEffectsConsumeEffect.class::isInstance)
        .map(ApplyStatusEffectsConsumeEffect.class::cast)
        .flatMap(e -> e.effects().stream())
        .forEach((MobEffectInstance effCurrent) -> {
          MutableComponent t = Component.translatable(effCurrent.getEffect().value().getDescriptionId());
          t.append(" ").append(Component.translatable("potion.potency." + effCurrent.getAmplifier()));
          t.withStyle(ChatFormatting.DARK_GRAY);
          tooltip.accept(t);
        });
  }
}
