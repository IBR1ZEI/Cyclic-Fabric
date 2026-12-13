package com.lothrazar.cyclic.lib.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;
import net.minecraft.world.entity.LivingEntity;

/**
 * Stand-in for the Forge swim speed attribute (base 1.0): additive providers act like MULTIPLY_BASE
 * modifiers (0.5 = +50% of base), multiplier providers like MULTIPLY_TOTAL modifiers (return 1 + amount).
 * The result multiplies water movement speed (applied in LivingEntitySwimMixin).
 */
public class SwimSpeed {

  private static final List<ToDoubleFunction<LivingEntity>> BONUSES = new ArrayList<>();
  private static final List<ToDoubleFunction<LivingEntity>> MULTIPLIERS = new ArrayList<>();

  public static void register(ToDoubleFunction<LivingEntity> bonus) {
    BONUSES.add(bonus);
  }

  public static void registerMultiplier(ToDoubleFunction<LivingEntity> multiplier) {
    MULTIPLIERS.add(multiplier);
  }

  public static float getMultiplier(LivingEntity entity) {
    double m = 1.0;
    for (ToDoubleFunction<LivingEntity> b : BONUSES) {
      m += b.applyAsDouble(entity);
    }
    for (ToDoubleFunction<LivingEntity> b : MULTIPLIERS) {
      m *= b.applyAsDouble(entity);
    }
    return (float) Math.max(0, m);
  }
}
