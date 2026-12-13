package com.lothrazar.cyclic.compat.jei;

import java.util.ArrayList;
import java.util.List;
import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.block.packager.UtilPackager;
import com.lothrazar.cyclic.registry.BlockRegistry;
import com.lothrazar.library.util.ChatUtil;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

public class PackagerRecipeCategory implements IRecipeCategory<RecipeHolder<CraftingRecipe>> {

  @SuppressWarnings({ "unchecked", "rawtypes" })
  static final IRecipeType<RecipeHolder<CraftingRecipe>> TYPE = IRecipeType.create(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "packager"), (Class) RecipeHolder.class);
  private final IDrawable gui;
  private final IDrawable icon;

  public PackagerRecipeCategory(IGuiHelper helper) {
    gui = helper.drawableBuilder(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "textures/jei/packager.png"), 0, 0, 118, 32).setTextureSize(118, 32).build();
    icon = helper.createDrawableItemLike(BlockRegistry.PACKAGER.get());
  }

  @Override
  public Component getTitle() {
    return ChatUtil.ilang(BlockRegistry.PACKAGER.get().getDescriptionId());
  }

  @Override
  public IDrawable getIcon() {
    return icon;
  }

  @Override
  public int getWidth() {
    return 118;
  }

  @Override
  public int getHeight() {
    return 32;
  }

  @Override
  public IRecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() {
    return TYPE;
  }

  @Override
  public Identifier getRegistryName(RecipeHolder<CraftingRecipe> recipe) {
    return recipe.id().identifier();
  }

  @Override
  public boolean isHandled(RecipeHolder<CraftingRecipe> recipe) {
    var level = Minecraft.getInstance().level;
    return level != null && UtilPackager.isRecipeValid(recipe.value(), level.registryAccess());
  }

  @Override
  public void draw(RecipeHolder<CraftingRecipe> recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor gg, double mouseX, double mouseY) {
    gui.draw(gg);
  }

  @Override
  public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<CraftingRecipe> holder, IFocusGroup focuses) {
    CraftingRecipe recipe = holder.value();
    List<Ingredient> ingredients = recipe.placementInfo().ingredients();
    if (ingredients.isEmpty()) {
      return;
    }
    int sz = 0;
    for (Ingredient ing : ingredients) {
      if (!ing.isEmpty() && ing.items().findAny().isPresent()) {
        sz++;
      }
    }
    final int count = sz;
    List<ItemStack> stacks = new ArrayList<>();
    ingredients.get(0).items().forEach(item -> stacks.add(new ItemStack(item, count)));
    builder.addSlot(RecipeIngredientRole.INPUT, 6, 7).addItemStacks(stacks);
    ItemStack out;
    try {
      out = recipe.assemble(CraftingInput.EMPTY);
    }
    catch (Exception e) {
      out = ItemStack.EMPTY;
    }
    builder.addSlot(RecipeIngredientRole.OUTPUT, 69, 8).add(out);
  }
}
