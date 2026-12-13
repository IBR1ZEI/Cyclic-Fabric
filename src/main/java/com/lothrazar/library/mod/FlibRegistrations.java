package com.lothrazar.library.mod;

import com.lothrazar.library.recipe.conditions.EntityExistsCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;

public class FlibRegistrations {

  public static void register() {
    ResourceConditions.register(EntityExistsCondition.TYPE);
  }
}
