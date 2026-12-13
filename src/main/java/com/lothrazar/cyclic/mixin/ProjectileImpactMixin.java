package com.lothrazar.cyclic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.event.entity.ProjectileImpactEvent;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.HitResult;

@Mixin(Projectile.class)
public abstract class ProjectileImpactMixin {

  @Inject(method = "hitTargetOrDeflectSelf", at = @At("HEAD"), cancellable = true)
  private void cyclic$impact(HitResult hit, CallbackInfoReturnable<ProjectileDeflection> cir) {
    if (hit.getType() != HitResult.Type.MISS
        && NeoForge.EVENT_BUS.post(new ProjectileImpactEvent((Projectile) (Object) this, hit)).isCanceled()) {
      cir.setReturnValue(ProjectileDeflection.NONE);
    }
  }
}
