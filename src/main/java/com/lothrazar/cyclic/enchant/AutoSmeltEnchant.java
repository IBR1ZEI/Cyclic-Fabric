package com.lothrazar.cyclic.enchant;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.lib.config.ModConfigSpec.BooleanValue;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * Smelts block drops when the breaking tool has the auto smelt enchantment
 * (was a global loot modifier).
 */
public class AutoSmeltEnchant {

  public static final String ID = "auto_smelt";
  public static final ResourceKey<Enchantment> KEY = ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(ModCyclic.MODID, ID));
  public static BooleanValue CFG;

  public static boolean isEnabled() {
    return CFG == null || CFG.get();
  }

  public static void register() {
    LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> apply(context, drops));
  }

  private static void apply(LootContext context, List<ItemStack> drops) {
    if (!isEnabled() || drops.isEmpty()) {
      return;
    }
    net.minecraft.world.item.ItemInstance tool = context.getOptionalParameter(LootContextParams.TOOL);
    if (tool == null || !context.hasParameter(LootContextParams.BLOCK_STATE)) {
      return;
    }
    ServerLevel level = context.getLevel();
    Optional<Holder.Reference<Enchantment>> ench = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(KEY);
    if (ench.isEmpty() || tool.getOrDefault(net.minecraft.core.component.DataComponents.ENCHANTMENTS, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY).getLevel(ench.get()) < 1) {
      return;
    }
    List<ItemStack> newLoot = new ArrayList<>();
    for (ItemStack stack : drops) {
      SingleRecipeInput recipeInput = new SingleRecipeInput(stack);
      Optional<RecipeHolder<SmeltingRecipe>> optional = level.getServer().getRecipeManager().getRecipeFor(RecipeType.SMELTING, recipeInput, level);
      if (optional.isPresent()) {
        ItemStack smelted = optional.get().value().assemble(recipeInput);
        newLoot.add(smelted.isEmpty() ? stack : smelted.copyWithCount(stack.getCount() * smelted.getCount()));
      }
      else {
        newLoot.add(stack);
      }
    }
    drops.clear();
    drops.addAll(newLoot);
  }
}
