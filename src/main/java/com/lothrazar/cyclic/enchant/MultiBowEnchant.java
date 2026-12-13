package com.lothrazar.cyclic.enchant;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import com.lothrazar.cyclic.lib.config.ModConfigSpec.BooleanValue;

public class MultiBowEnchant {

  public static final String ID = "multishot";
  public static BooleanValue CFG;

  public static boolean isEnabled() {
    return CFG == null || CFG.get();
  }

  public static void spawnArrow(Level worldIn, Player player, ItemStack stackBow, int charge, Vec3 offsetVector) {
    ArrowItem arrowitem = (ArrowItem) Items.ARROW;
    ItemStack ammoStack = new ItemStack(Items.ARROW);
    AbstractArrow abstractarrowentity = arrowitem.createArrow(worldIn, ammoStack, player, stackBow);
    abstractarrowentity.pickup = AbstractArrow.Pickup.DISALLOWED;
    abstractarrowentity.setPos(abstractarrowentity.getX() + offsetVector.x(), abstractarrowentity.getY(), abstractarrowentity.getZ() + offsetVector.z());
    float f = BowItem.getPowerForTime(charge);
    abstractarrowentity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, f * 3.0F, 1.0F);
    if (f == 1.0F) {
      abstractarrowentity.setCritArrow(true);
    }
    // 26.1: power and punch are applied on hit from the weapon stack (createArrow stores stackBow),
    // flame is a projectile_spawned effect applied below; same values as the 1.20.1 manual setup
    worldIn.addFreshEntity(abstractarrowentity);
    if (worldIn instanceof net.minecraft.server.level.ServerLevel serverLevel) {
      abstractarrowentity.applyOnProjectileSpawned(serverLevel, ammoStack);
    }
  }
}
