package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.lothrazar.cyclic.lib.util.IEntityPersistentData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

@Mixin(Entity.class)
public abstract class EntityPersistentDataMixin implements IEntityPersistentData {

  @Unique
  private static final String CYCLIC_KEY = "CyclicPersistentData";
  @Unique
  private CompoundTag cyclic$persistentData;

  @Override
  public CompoundTag getPersistentData() {
    if (cyclic$persistentData == null) {
      cyclic$persistentData = new CompoundTag();
    }
    return cyclic$persistentData;
  }

  @Inject(method = "saveWithoutId", at = @At("TAIL"))
  private void cyclic$save(ValueOutput output, CallbackInfo ci) {
    if (cyclic$persistentData != null && !cyclic$persistentData.isEmpty()) {
      output.store(CYCLIC_KEY, CompoundTag.CODEC, cyclic$persistentData);
    }
  }

  @Inject(method = "load", at = @At("TAIL"))
  private void cyclic$load(ValueInput input, CallbackInfo ci) {
    input.read(CYCLIC_KEY, CompoundTag.CODEC).ifPresent(t -> cyclic$persistentData = t);
  }
}
