package com.lothrazar.cyclic.mixin;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.event.entity.living.LivingChangeTargetEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

@Mixin(Mob.class)
public abstract class MobTargetMixin {

  @WrapMethod(method = "setTarget")
  private void cyclic$changeTarget(@Nullable LivingEntity target, Operation<Void> original) {
    LivingChangeTargetEvent event = NeoForge.EVENT_BUS.post(new LivingChangeTargetEvent((Mob) (Object) this, target));
    if (!event.isCanceled()) {
      original.call(event.getNewAboutToBeSetTarget());
    }
  }
}
