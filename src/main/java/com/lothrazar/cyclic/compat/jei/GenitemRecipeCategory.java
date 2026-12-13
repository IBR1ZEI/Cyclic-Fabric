package com.lothrazar.cyclic.compat.jei;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.block.generatoritem.RecipeGeneratorItem;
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
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class GenitemRecipeCategory implements IRecipeCategory<RecipeGeneratorItem> {

  private static final int FONT = 0xFFFFFFFF;
  static final IRecipeType<RecipeGeneratorItem> TYPE = IRecipeType.create(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "generator_item"), RecipeGeneratorItem.class);
  private final IDrawable gui;
  private final IDrawable icon;
  private final Font font;

  public GenitemRecipeCategory(IGuiHelper helper) {
    font = Minecraft.getInstance().font;
    gui = helper.drawableBuilder(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "textures/jei/generator_item.png"), 0, 0, 118, 32).setTextureSize(118, 32).build();
    icon = helper.createDrawableItemLike(BlockRegistry.GENERATOR_ITEM.get());
  }

  @Override
  public Component getTitle() {
    return ChatUtil.ilang(BlockRegistry.GENERATOR_ITEM.get().getDescriptionId());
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
  public IRecipeType<RecipeGeneratorItem> getRecipeType() {
    return TYPE;
  }

  @Override
  public void draw(RecipeGeneratorItem recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor gg, double mouseX, double mouseY) {
    gui.draw(gg);
    gg.text(font, recipe.getTicks() + " t", 60, 0, FONT);
    gg.text(font, recipe.getRfPertick() + " RF/t", 60, 10, FONT);
    gg.text(font, recipe.getEnergyTotal() + " RF", 60, 20, FONT);
  }

  @Override
  public void setRecipe(IRecipeLayoutBuilder builder, RecipeGeneratorItem recipe, IFocusGroup focuses) {
    builder.addSlot(RecipeIngredientRole.INPUT, 6, 7).add(recipe.at(0));
  }
}
