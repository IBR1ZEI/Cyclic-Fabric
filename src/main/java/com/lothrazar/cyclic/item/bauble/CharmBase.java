package com.lothrazar.cyclic.item.bauble;

import com.lothrazar.cyclic.config.ConfigRegistry;
import com.lothrazar.cyclic.registry.ItemRegistry;
import com.lothrazar.cyclic.util.CharmUtil;
import com.lothrazar.library.core.Const;
import com.lothrazar.library.util.EntityUtil;
import com.lothrazar.library.util.ItemStackUtil;
import com.lothrazar.library.util.ParticleUtil;
import com.lothrazar.library.util.SoundUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.lothrazar.cyclic.lib.config.ModConfigSpec.DoubleValue;
import com.lothrazar.cyclic.lib.config.ModConfigSpec.IntValue;

import java.util.UUID;

public abstract class CharmBase extends ItemBaseToggle {

  private static final int FIREPROTSECONDS_DEFAULT = 10;
  private static final int FALLDISTANCESECONDS_DEFAULT = 5;
  private static final int FALLDISTANCELIMIT_DEFAULT = 5; // was 6 in 1.12.2
  private static final double SWIM_MULTIPLIER_DEFAULT = 3;
  public static IntValue FIREPROT_SECONDS;
  public static IntValue WING_FALL_SLOWFALL_SECONDS;
  public static IntValue WING_FALL_DISTANCE_LIMIT;
  public static DoubleValue FLIPPERS_SWIM_MULTIPLIER;
  public static final UUID ID_SPEED = UUID.fromString("12230aa2-eff2-4a81-b92b-a1cb95f115c6");
  public static final UUID ID_SWIMMING = UUID.fromString("92230aa2-eff2-4a81-b92b-a1cb95f115c6");
  public static final UUID ID_LUCK = UUID.fromString("acc30aa2-eff2-4a81-b92b-a1cb95f115c6");
  public static final UUID ID_ATTACKSPEED = UUID.fromString("b4678aa2-eff2-4a81-b92b-a1cb95f115c6");
  boolean fireProt;
  boolean poisonProt;
  boolean witherProt;
  boolean voidProt;
  boolean wingCharm;
  boolean sailboatCharm;

  public CharmBase(Properties properties) {
    super(properties);
  }

  @Override
  public void inventoryTick(ItemStack stack, ServerLevel worldIn, Entity entityIn, EquipmentSlot slot) {
    if (!this.canUse(stack)) {
      return;
    }
    if (!this.isOn(stack)) {
      return;
    }
    tryVoidTick(stack, worldIn, entityIn);
    if (entityIn instanceof LivingEntity == false) {
      return;
    }
    if (!this.isOn(stack)) {
      return;
    }
    LivingEntity living = (LivingEntity) entityIn;
    tryPoisonTick(stack, entityIn, living);
    tryWitherTick(stack, entityIn, living);
    tryWingTick(stack, entityIn, living);
    tryFireTick(stack, living);
  }

  private void tryWingTick(ItemStack stack, Entity entityIn, LivingEntity living) {
    int fallLimit = WING_FALL_DISTANCE_LIMIT == null ? FALLDISTANCELIMIT_DEFAULT : WING_FALL_DISTANCE_LIMIT.get();
    int slowfallSeconds = WING_FALL_SLOWFALL_SECONDS == null ? FALLDISTANCESECONDS_DEFAULT : WING_FALL_SLOWFALL_SECONDS.get();
    if (this.wingCharm && living.fallDistance > fallLimit && !living.hasEffect(MobEffects.SLOW_FALLING)) {
      MobEffectInstance eff = new MobEffectInstance(MobEffects.SLOW_FALLING, slowfallSeconds * Const.TICKS_PER_SEC, Const.Potions.I);
      living.addEffect(eff);
      ItemStackUtil.damageItem(living, stack);
      SoundUtil.playSound(living, SoundEvents.LADDER.fallSound().orElseThrow().value());
    }
  }

  private void tryFireTick(ItemStack stack, LivingEntity living) {
    if (this.fireProt && living.isOnFire() && !living.hasEffect(MobEffects.FIRE_RESISTANCE)) { // do nothing if you already have
      int firePotSec = FIREPROT_SECONDS == null ? FIREPROTSECONDS_DEFAULT : FIREPROT_SECONDS.get();
      MobEffectInstance eff = new MobEffectInstance(MobEffects.FIRE_RESISTANCE, firePotSec * Const.TICKS_PER_SEC, Const.Potions.I, false, false, true); // 1.20.1: eff.visible = false
      living.addEffect(eff);
      ItemStackUtil.damageItem(living, stack);
      SoundUtil.playSound(living, SoundEvents.FIRE_EXTINGUISH);
      ParticleUtil.spawnParticle(living.level(), ParticleTypes.DRIPPING_WATER, living.blockPosition(), 9);
    }
  }

  private void tryWitherTick(ItemStack stack, Entity entityIn, LivingEntity living) {
    if (this.witherProt && living.hasEffect(MobEffects.WITHER)) {
      living.removeEffectNoUpdate(MobEffects.WITHER);
      ItemStackUtil.damageItem(living, stack);
      SoundUtil.playSound(entityIn, SoundEvents.GENERIC_DRINK.value());
    }
  }

  private void tryPoisonTick(ItemStack stack, Entity entityIn, LivingEntity living) {
    if (this.poisonProt && living.hasEffect(MobEffects.POISON)) {
      living.removeEffectNoUpdate(MobEffects.POISON);
      ItemStackUtil.damageItem(living, stack);
      SoundUtil.playSound(entityIn, SoundEvents.GENERIC_DRINK.value());
    }
  }

  private void tryVoidTick(ItemStack stack, Level worldIn, Entity entityIn) {
    int minY = worldIn.dimensionType().minY();
    int maxY = worldIn.dimensionType().logicalHeight();
    if (this.voidProt && entityIn.blockPosition().getY() < (minY - 40) && entityIn instanceof LivingEntity) {
      LivingEntity entity = (LivingEntity) entityIn;
      EntityUtil.enderTeleportEvent(entity, worldIn, new BlockPos(entityIn.blockPosition().getX(), maxY, entityIn.blockPosition().getZ()));
      ItemStackUtil.damageItem(entity, stack);
      SoundUtil.playSound(entityIn, SoundEvents.ENDERMAN_TELEPORT);
    }
  }

  private static void toggleAttribute(Player player, Item charm, Holder<Attribute> attr, UUID id, float factor, int flatIncrease, Operation op) {
    ItemStack charmStack = CharmUtil.getIfEnabled(player, charm);
    AttributeInstance attrPlayer = player.getAttribute(attr);
    AttributeModifier oldValue = attrPlayer.getModifier(Identifier.fromNamespaceAndPath("cyclic", id.toString().replace("-", "_").substring(0, 20)));
    if (charmStack.isEmpty()) {
      ///i am NOT holding it. OR im holding but its OFF
      //remove my modifier
      if (oldValue != null) {
        attrPlayer.removeModifier(Identifier.fromNamespaceAndPath("cyclic", id.toString().replace("-", "_").substring(0, 20)));
      }
    }
    else { // im   holding it AND its enabled
      if (oldValue == null) {
        /// add new
        double baseVal = attrPlayer.getBaseValue();
        AttributeModifier newValue = new AttributeModifier(Identifier.fromNamespaceAndPath("cyclic", id.toString().replace("-", "_").substring(0, 20)), baseVal * factor + flatIncrease, op);
        attrPlayer.addPermanentModifier(newValue);
        ItemStackUtil.damageItem(player, charmStack);
      }
      //not newly triggered so countdown tick damage  
      ItemStackUtil.damageItemRandomly(player, charmStack);
    }
  }

  static final AttributeModifier.Operation ADD = Operation.ADD_VALUE;
  static final AttributeModifier.Operation MUL = Operation.ADD_MULTIPLIED_BASE;

  static void charmSpeed(Player player) {
    toggleAttribute(player, ItemRegistry.CHARM_SPEED.get(), Attributes.MOVEMENT_SPEED, ID_SPEED, ConfigRegistry.CHARM_SPEED.get().floatValue(), 0, ADD);
  }

  static void charmLuck(Player player) {
    toggleAttribute(player, ItemRegistry.CHARM_LUCK.get(), Attributes.LUCK, ID_LUCK, 0, ConfigRegistry.CHARM_LUCK.get(), ADD);
  }

  static void charmAttackSpeed(Player player) {
    toggleAttribute(player, ItemRegistry.CHARM_ATTACK_SPEED.get(), Attributes.ATTACK_SPEED, ID_ATTACKSPEED, ConfigRegistry.CHARM_ATTACK_SPEED.get().floatValue(), 0, ADD);
  }

  static final String FLIPPERS_ACTIVE = "cyclic_flippers_active";

  /** swim speed bonuses for the flippers charm and the swimspeed potion effect */
  public static void registerSwimSpeed() {
    com.lothrazar.cyclic.lib.util.SwimSpeed.register(e -> e.getPersistentData().getBooleanOr(FLIPPERS_ACTIVE, false)
        ? e.getPersistentData().getFloatOr(FLIPPERS_ACTIVE + "_mult", 0F) : 0);
    // 1.20.1: swimspeed effect = SWIM_SPEED modifier 2 MULTIPLY_TOTAL, scaled by (amplifier + 1)
    com.lothrazar.cyclic.lib.util.SwimSpeed.registerMultiplier(e -> {
      var effect = e.getEffect(com.lothrazar.cyclic.registry.PotionEffectRegistry.SWIMSPEED);
      return effect == null ? 1 : 1 + 2 * (effect.getAmplifier() + 1);
    });
  }

  static void charmSwimming(Player player) {
    float mult = FLIPPERS_SWIM_MULTIPLIER == null ? (float) SWIM_MULTIPLIER_DEFAULT : FLIPPERS_SWIM_MULTIPLIER.get().floatValue();
    // swim speed attribute does not exist on fabric: SwimSpeed reads FLIPPERS_ACTIVE (see registerSwimSpeed)
    ItemStack charmStack = CharmUtil.getIfEnabled(player, ItemRegistry.FLIPPERS.get());
    boolean wasActive = player.getPersistentData().getBooleanOr(FLIPPERS_ACTIVE, false);
    if (charmStack.isEmpty()) {
      if (wasActive) {
        player.getPersistentData().remove(FLIPPERS_ACTIVE);
      }
    }
    else {
      if (!wasActive) {
        player.getPersistentData().putBoolean(FLIPPERS_ACTIVE, true);
        player.getPersistentData().putFloat(FLIPPERS_ACTIVE + "_mult", mult);
        ItemStackUtil.damageItem(player, charmStack);
      }
      ItemStackUtil.damageItemRandomly(player, charmStack);
    }
  }

  static void charmExpSpeed(Player player) {
    ItemStack charmStack = CharmUtil.getIfEnabled(player, ItemRegistry.CHARM_XP_SPEED.get());
    if (!charmStack.isEmpty()) {
      player.takeXpDelay = 0;
    }
  }

  public static void onEntityUpdate(Player player) {
    CharmBase.charmSwimming(player);
    CharmBase.charmSpeed(player);
    CharmBase.charmLuck(player);
    CharmBase.charmAttackSpeed(player);
    CharmBase.charmExpSpeed(player);
  }
}
