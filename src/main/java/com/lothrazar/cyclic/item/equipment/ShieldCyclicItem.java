package com.lothrazar.cyclic.item.equipment;

import java.util.List;
import java.util.Optional;
import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.item.ItemBaseCyclic;
import com.lothrazar.cyclic.lib.event.entity.living.LivingKnockBackEvent;
import com.lothrazar.cyclic.lib.event.entity.living.LivingShieldBlockEvent;
import com.lothrazar.library.util.ItemStackUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.core.dispenser.EquipmentDispenseItemBehavior;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import com.lothrazar.cyclic.lib.config.ModConfigSpec;


public class ShieldCyclicItem extends ItemBaseCyclic {

  public static final Identifier BLOCKING = Identifier.parse("minecraft:blocking");

  public static enum ShieldType {
    LEATHER, WOOD, FLINT, OBSIDIAN, BONE;
    // STONE? COPPER? 
  }

  public static ModConfigSpec.IntValue LEATHER_PCT;
  public static ModConfigSpec.IntValue WOOD_PCT;
  public static ModConfigSpec.IntValue FLINT_PCT;
  public static ModConfigSpec.IntValue FLINT_THORNS_PCT;
  private ShieldType type;

  /**
   * See ItemEvents:onShieldBlock and ClientRegistryCyclic:initShields
   *
   * @param properties
   */
  public ShieldCyclicItem(Properties properties, ShieldType type) {
    super(applyRepairMaterial(properties, type).equippableUnswappable(EquipmentSlot.OFFHAND)
        // 26.1: blocking is driven by this component; values copied from vanilla Items.SHIELD
        .delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new BlocksAttacks(0.25F, 1.0F,
            List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
            new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
            Optional.of(context.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
            Optional.of(SoundEvents.SHIELD_BLOCK), Optional.of(SoundEvents.SHIELD_BREAK)))
        .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK));
    this.type = type;
    DispenserBlock.registerBehavior(this, EquipmentDispenseItemBehavior.INSTANCE);
  }

  //isValidRepairItem is gone - repair matching is now configured on Item.Properties via .repairable(...)
  private static Properties applyRepairMaterial(Properties properties, ShieldType type) {
    return switch (type) {
      case WOOD -> properties.repairable(Items.STICK);
      case LEATHER -> properties.repairable(Items.LEATHER);
      case BONE -> properties.repairable(Items.BONE);
      case OBSIDIAN -> properties.repairable(Blocks.OBSIDIAN.asItem());
      case FLINT -> properties.repairable(ItemTags.STONE_TOOL_MATERIALS);
    };
  }

  @Override
  public ItemUseAnimation getUseAnimation(ItemStack stack) {
    return ItemUseAnimation.BLOCK;
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity entity) {
    return 72000;
  }

  @Override
  public InteractionResult use(Level world, Player playerIn, InteractionHand hand) {

    ItemStack itemstack = playerIn.getItemInHand(hand);
    playerIn.startUsingItem(hand); //important for Blocking property
    return InteractionResult.CONSUME.heldItemTransformedTo(itemstack);
  }


  public void onShieldBlock(LivingShieldBlockEvent event, Player playerIn) {
    LivingEntity shieldHolder = event.getEntity();
    ItemStack shield = shieldHolder.getUseItem();
    DamageSource dmgSource = event.getDamageSource();
    int thornsDmg = 0;
    int cooldown = 1;
    float reduceBlockedDamagePct = 1F;
    boolean immuneToDamage = false;
    boolean isDestroyed = false;
    //decide based on type and stuff
    switch (this.type) {
      case LEATHER:
        cooldown = 6;
        reduceBlockedDamagePct = LEATHER_PCT.get() / 100F;
        if (dmgSource.is(DamageTypes.EXPLOSION)) {
          immuneToDamage = true;
        }
      break;
      case WOOD:
        cooldown = 10;
        reduceBlockedDamagePct = WOOD_PCT.get() / 100F;
        if (dmgSource.is(DamageTypes.EXPLOSION)) {
          isDestroyed = true;
        }
      break;
      case FLINT:
        cooldown = 4;
        reduceBlockedDamagePct = FLINT_PCT.get() / 100F;
        if (dmgSource.is(DamageTypes.MOB_PROJECTILE)) {
          //50% chance to not take durability from arrows
          immuneToDamage = shieldHolder.level().getRandom().nextDouble() < 0.5;
        }
        if (!dmgSource.is(DamageTypes.EXPLOSION)
            && dmgSource.is(DamageTypes.MOB_PROJECTILE)
            && shieldHolder.level().getRandom().nextDouble() < (FLINT_THORNS_PCT.get() / 100F)) {
          //ranged thorns
          thornsDmg = 1;
        }
      break;
      case BONE:
        cooldown = 2;
        //bone has no damage reduction, immune to projectile damage
        if (dmgSource.is(DamageTypes.MOB_PROJECTILE)) {
          immuneToDamage = true;
        }
      break;
      case OBSIDIAN:
        reduceBlockedDamagePct = 0; // important!
        cooldown = 0;
        if (dmgSource.is(DamageTypes.MOB_PROJECTILE)) {
          immuneToDamage = true;
        }
        if (dmgSource.is(DamageTypes.EXPLOSION)) {
          immuneToDamage = true;
        }
      break;
    }
    //results
    if (immuneToDamage) {
      event.setShieldTakesDamage(false);
    }
    if (isDestroyed && playerIn != null) {
      ItemStackUtil.damageItem(playerIn, shield);
    }
    event.setBlockedDamage(event.getBlockedDamage() * reduceBlockedDamagePct);
    ModCyclic.LOGGER.info(this + " original damage " + event.getOriginalBlockedDamage() + " :set Blocked Damage " + event.getBlockedDamage());
    if (playerIn != null && cooldown > 0) {
      playerIn.getCooldowns().addCooldown(shield, cooldown);
    }
    if (thornsDmg > 0
        && event.getDamageSource().getDirectEntity() != null) {
      Entity enemy = event.getDamageSource().getDirectEntity();
      if (enemy instanceof LivingEntity) {
        enemy.hurt(shieldHolder.level().damageSources().thorns(shieldHolder), thornsDmg);
      }
    }
  }

  public void onKnockback(LivingKnockBackEvent event) {
    switch (this.type) {
      case OBSIDIAN:
        event.setCanceled(true);
      break;
      case WOOD:
        event.setStrength(event.getStrength() * 1.5F);
      break;
      default:
      break;
    }
  }
}
