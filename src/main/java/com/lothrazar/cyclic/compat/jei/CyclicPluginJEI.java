package com.lothrazar.cyclic.compat.jei;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.block.crusher.ContainerCrusher;
import com.lothrazar.cyclic.block.crusher.ScreenCrusher;
import com.lothrazar.cyclic.block.generatorfluid.ScreenGeneratorFluid;
import com.lothrazar.cyclic.block.generatoritem.ContainerGeneratorDrops;
import com.lothrazar.cyclic.block.generatoritem.ScreenGeneratorDrops;
import com.lothrazar.cyclic.block.melter.ContainerMelter;
import com.lothrazar.cyclic.block.melter.ScreenMelter;
import com.lothrazar.cyclic.block.packager.ContainerPackager;
import com.lothrazar.cyclic.block.packager.ScreenPackager;
import com.lothrazar.cyclic.block.solidifier.ContainerSolidifier;
import com.lothrazar.cyclic.block.solidifier.ScreenSolidifier;
import com.lothrazar.cyclic.block.workbench.ContainerWorkbench;
import com.lothrazar.cyclic.item.crafting.CraftingBagContainer;
import com.lothrazar.cyclic.item.crafting.simple.CraftingStickContainer;
import com.lothrazar.cyclic.registry.BlockRegistry;
import com.lothrazar.cyclic.registry.CyclicRecipeType;
import com.lothrazar.cyclic.registry.ItemRegistry;
import com.lothrazar.cyclic.registry.MenuTypeRegistry;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Registered through the "jei_mod_plugin" entrypoint in fabric.mod.json.
 */
public class CyclicPluginJEI implements IModPlugin {

  private static final int PLAYER_INV_SIZE = 4 * 9;
  private static final Identifier ID = Identifier.fromNamespaceAndPath(ModCyclic.MODID, "jei");

  @Override
  public Identifier getPluginUid() {
    return ID;
  }

  @Override
  public void registerCategories(IRecipeCategoryRegistration registry) {
    JeiFluids.init(registry.getJeiHelpers());
    IGuiHelper guiHelper = registry.getJeiHelpers().getGuiHelper();
    registry.addRecipeCategories(new MelterRecipeCategory(guiHelper));
    registry.addRecipeCategories(new SolidifierRecipeCategory(guiHelper));
    registry.addRecipeCategories(new GenitemRecipeCategory(guiHelper));
    registry.addRecipeCategories(new GenfluidRecipeCategory(guiHelper));
    registry.addRecipeCategories(new PackagerRecipeCategory(guiHelper));
    registry.addRecipeCategories(new CrusherRecipeCategory(guiHelper));
  }

  @Override
  public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
    registration.addRecipeCatalyst(BlockRegistry.PACKAGER.get(), PackagerRecipeCategory.TYPE);
    registration.addRecipeCatalyst(BlockRegistry.CRAFTER.get(), RecipeTypes.CRAFTING);
    registration.addRecipeCatalyst(ItemRegistry.CRAFTING_BAG.get(), RecipeTypes.CRAFTING);
    registration.addRecipeCatalyst(ItemRegistry.CRAFTING_STICK.get(), RecipeTypes.CRAFTING);
    registration.addRecipeCatalyst(BlockRegistry.WORKBENCH.get(), RecipeTypes.CRAFTING);
    registration.addRecipeCatalyst(BlockRegistry.MELTER.get(), MelterRecipeCategory.TYPE);
    registration.addRecipeCatalyst(BlockRegistry.SOLIDIFIER.get(), SolidifierRecipeCategory.TYPE);
    registration.addRecipeCatalyst(BlockRegistry.GENERATOR_ITEM.get(), GenitemRecipeCategory.TYPE);
    registration.addRecipeCatalyst(BlockRegistry.GENERATOR_FLUID.get(), GenfluidRecipeCategory.TYPE);
    registration.addRecipeCatalyst(BlockRegistry.CRUSHER.get(), CrusherRecipeCategory.TYPE);
  }

  @Override
  public void registerRecipes(IRecipeRegistration registry) {
    // vanilla crafting is already registered by JEI itself
    registry.addRecipes(MelterRecipeCategory.TYPE, ClientRecipeCache.getAll(CyclicRecipeType.MELTER.get()).stream().map(RecipeHolder::value).toList());
    registry.addRecipes(SolidifierRecipeCategory.TYPE, ClientRecipeCache.getAll(CyclicRecipeType.SOLID.get()).stream().map(RecipeHolder::value).toList());
    registry.addRecipes(GenitemRecipeCategory.TYPE, ClientRecipeCache.getAll(CyclicRecipeType.GENERATOR_ITEM.get()).stream().map(RecipeHolder::value).toList());
    registry.addRecipes(GenfluidRecipeCategory.TYPE, ClientRecipeCache.getAll(CyclicRecipeType.GENERATOR_FLUID.get()).stream().map(RecipeHolder::value).toList());
    registry.addRecipes(CrusherRecipeCategory.TYPE, ClientRecipeCache.getAll(CyclicRecipeType.CRUSHER.get()).stream().map(RecipeHolder::value).toList());
    registry.addRecipes(PackagerRecipeCategory.TYPE, ClientRecipeCache.getAll(RecipeType.CRAFTING));
    for (var entry : ItemRegistry.ITEMS.getEntries()) {
      Item item = entry.get();
      ItemStack st = new ItemStack(item);
      if (!st.isEmpty() && !(item instanceof BucketItem)) {
        registry.addItemStackInfo(st, Component.translatable(item.getDescriptionId() + ".guide"));
      }
    }
  }

  @Override
  public void registerGuiHandlers(IGuiHandlerRegistration registry) {
    registry.addRecipeClickArea(ScreenMelter.class, 68, 37, 24, 17, MelterRecipeCategory.TYPE);
    registry.addRecipeClickArea(ScreenSolidifier.class, 68, 37, 24, 17, SolidifierRecipeCategory.TYPE);
    registry.addRecipeClickArea(ScreenGeneratorDrops.class, 38, 6, 100, 10, GenitemRecipeCategory.TYPE);
    registry.addRecipeClickArea(ScreenGeneratorFluid.class, 28, 6, 120, 10, GenfluidRecipeCategory.TYPE);
    registry.addRecipeClickArea(ScreenPackager.class, 60, 4, 52, 12, PackagerRecipeCategory.TYPE);
    registry.addRecipeClickArea(ScreenCrusher.class, 76, 38, 20, 20, CrusherRecipeCategory.TYPE);
  }

  @Override
  public void registerRecipeTransferHandlers(IRecipeTransferRegistration registry) {
    // recipeSlotStart, recipeSlotCount, inventorySlotStart, inventorySlotCount
    registry.addRecipeTransferHandler(ContainerMelter.class, MenuTypeRegistry.MELTER.get(), MelterRecipeCategory.TYPE, 0, 2, 2, PLAYER_INV_SIZE);
    registry.addRecipeTransferHandler(ContainerSolidifier.class, MenuTypeRegistry.SOLIDIFIER.get(), SolidifierRecipeCategory.TYPE, 0, 3, 4, PLAYER_INV_SIZE);
    registry.addRecipeTransferHandler(CraftingBagContainer.class, MenuTypeRegistry.CRAFTING_BAG.get(), RecipeTypes.CRAFTING, 1, 9, 10, PLAYER_INV_SIZE);
    registry.addRecipeTransferHandler(CraftingStickContainer.class, MenuTypeRegistry.CRAFTING_STICK.get(), RecipeTypes.CRAFTING, 1, 9, 10, PLAYER_INV_SIZE);
    registry.addRecipeTransferHandler(ContainerWorkbench.class, MenuTypeRegistry.WORKBENCH.get(), RecipeTypes.CRAFTING, 1, 9, 10, PLAYER_INV_SIZE);
    registry.addRecipeTransferHandler(ContainerGeneratorDrops.class, MenuTypeRegistry.GENERATOR_DROPS.get(), GenitemRecipeCategory.TYPE, 0, 1, 1, PLAYER_INV_SIZE);
    registry.addRecipeTransferHandler(ContainerCrusher.class, MenuTypeRegistry.CRUSHER.get(), CrusherRecipeCategory.TYPE, 0, 1, 1, PLAYER_INV_SIZE);
    registry.addRecipeTransferHandler(ContainerPackager.class, MenuTypeRegistry.PACKAGER.get(), PackagerRecipeCategory.TYPE, 0, 1, 1, PLAYER_INV_SIZE);
  }
}
