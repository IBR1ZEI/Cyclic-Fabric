package com.lothrazar.cyclic.item.elemental;

import com.lothrazar.cyclic.registry.EntityRegistry;
import com.lothrazar.cyclic.registry.ItemRegistry;
import com.lothrazar.library.core.Const;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class DarkFireEntity extends ThrowableItemProjectile {

  public DarkFireEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level world) {
    super(entityType, world);
  }

  public DarkFireEntity(LivingEntity livingEntityIn, Level worldIn) {
    super(EntityRegistry.DARKFIRE_BOLT.get(), livingEntityIn, worldIn, new ItemStack(ItemRegistry.FIREBALL_DARK.get()));
  }

  @Override
  protected Item getDefaultItem() {
    return ItemRegistry.FIREBALL_DARK.get();
  }

  @Override
  protected void onHit(HitResult result) {
    HitResult.Type type = result.getType();
    var level = level();
    if (type == HitResult.Type.ENTITY) {
      EntityHitResult entityRayTrace = (EntityHitResult) result;
      Entity target = entityRayTrace.getEntity();
      if (target.isAlive()) {
        target.hurt(level.damageSources().thrown(this, this.getOwner()), Mth.nextInt(level.getRandom(), 4, 8));
        if (!level.isClientSide() && target.isOnFire() == false
            && target instanceof LivingEntity living) {
          living.hurt(level.damageSources().magic(), Mth.nextInt(level.getRandom(), 3, 5));
          living.addEffect(new MobEffectInstance(MobEffects.WITHER, Const.TICKS_PER_SEC * 5, 1));
        }
      }
    }
    else if (type == HitResult.Type.BLOCK) {
      BlockHitResult ray = (BlockHitResult) result;
      final BlockPos pos = ray.getBlockPos();
      final Block blockHere = level.getBlockState(pos).getBlock();
      if (blockHere == Blocks.SNOW
          || blockHere == Blocks.SNOW_BLOCK
          || blockHere == Blocks.ICE) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
      }
    }
    this.remove(RemovalReason.DISCARDED);
  }

  @Override
  public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
    return new ClientboundAddEntityPacket(this, serverEntity);
  }
}
