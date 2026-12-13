package com.lothrazar.cyclic.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public class LaserItem extends ItemHasEnergy {

  public static final int DELAYDAMAGETICKS = 5;
  //  public static final double RANGE_FACTOR = 8;

  public LaserItem(Properties properties) {
    super(properties.stacksTo(1));
  }

  @Override
  public ItemUseAnimation getUseAnimation(ItemStack stack) {
    return ItemUseAnimation.NONE;
  }

  @Override
  public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
    ItemStack itemstack = playerIn.getItemInHand(handIn);
    playerIn.startUsingItem(handIn);
    return InteractionResult.SUCCESS.heldItemTransformedTo(itemstack);
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity entity) {
    return 72000 * 2;
  }

  public static ItemStack getIfHeld(Player player) {
    ItemStack heldItem = player.getMainHandItem();
    if (heldItem.getItem() instanceof LaserItem) {
      return heldItem;
    }
    //MAIN HAND ONLY for this case 
    return ItemStack.EMPTY;
  }

  @Override
  public boolean releaseUsing(ItemStack stack, Level world, LivingEntity entity, int chargeTimer) {
    return false;
  }

  public static void resetStackDamageCool(ItemStack lasercannon, long gametime) {
    CustomData.update(DataComponents.CUSTOM_DATA, lasercannon, tag -> tag.putLong("damagecooldown", gametime));
  }

  public static int getDamageCooldown(ItemStack lasercannon) {
    // 1.20.1 read the long tag with getInt: numeric tags narrow, so keep that
    int thisOne = (int) lasercannon.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getLongOr("damagecooldown", 0L);
    return thisOne;
  }
}
