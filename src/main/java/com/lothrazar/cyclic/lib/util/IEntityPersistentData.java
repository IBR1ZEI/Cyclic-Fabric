package com.lothrazar.cyclic.lib.util;

import net.minecraft.nbt.CompoundTag;

/**
 * Injected into {@link net.minecraft.world.entity.Entity}: free-form NBT that is saved with the entity.
 */
public interface IEntityPersistentData {

  default CompoundTag getPersistentData() {
    throw new AssertionError("mixin not applied");
  }
}
