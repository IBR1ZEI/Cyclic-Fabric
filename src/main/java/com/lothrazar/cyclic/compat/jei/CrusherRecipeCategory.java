package com.lothrazar.cyclic.compat.jei;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.block.crusher.RecipeCrusher;
import com.lothrazar.cyclic.block.solidifier.TileSolidifier;
import com.lothrazar.cyclic.registry.BlockRegistry;
import com.lothrazar.library.gui.EnergyBar;
import com.lothrazar.library.recipe.ingredient.RandomizedOutputIngredient;
import com.lothrazar.library.util.ChatUtil;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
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

public class CrusherRecipeCategory implements IRecipeCategory<RecipeCrusher> {

  private static final int FONT = 0xFFFFFFFF;
  static final IRecipeType<RecipeCrusher> TYPE = IRecipeType.create(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "crusher"), RecipeCrusher.class);
  private final IDrawable gui;
  private final IDrawable icon;
  private final Font font;
  private final EnergyBar bar;

  public CrusherRecipeCategory(IGuiHelper helper) {
    font = Minecraft.getInstance().font;
    gui = helper.drawableBuilder(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "textures/jei/crusher.png"), 0, 0, 155, 49).setTextureSize(155, 49).build();
    icon = helper.createDrawableItemLike(BlockRegistry.CRUSHER.get());
    bar = new EnergyBar(font, TileSolidifier.MAX);
    bar.setHeight(48);
    bar.guiLeft = -16;
    bar.guiTop = -8;
  }

  @Override
  public Component getTitle() {
    return ChatUtil.ilang(BlockRegistry.CRUSHER.get().getDescriptionId());
  }

  @Override
  public IDrawable getIcon() {
    return icon;
  }

  @Override
  public int getWidth() {
    return 155;
  }

  @Override
  public int getHeight() {
    return 49;
  }

  @Override
  public IRecipeType<RecipeCrusher> getRecipeType() {
    return TYPE;
  }

  private static boolean hasBonus(RecipeCrusher recipe) {
    RandomizedOutputIngredient rand = recipe.getRandOutput();
    return rand != null && !rand.bonus.isEmpty() && rand.percent > 0;
  }

  @Override
  public void draw(RecipeCrusher recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor gg, double mouseX, double mouseY) {
    gui.draw(gg);
    int x = 78;
    if (recipe.energy.getTicks() < 40) {
      gg.text(font, recipe.energy.getTicks() + " t", x, 6, FONT);
    }
    else {
      int sec = recipe.energy.getTicks() / 20;
      gg.text(font, sec + " s", x, 6, FONT);
    }
    gg.text(font, recipe.energy.getRfPertick() + " RF/t", x, 16, FONT);
    if (hasBonus(recipe)) {
      gg.text(font, recipe.getRandOutput().percent + "%", 56, 36, FONT);
    }
    bar.draw(gg, recipe.energy.getEnergyTotal());
  }

  @Override
  public void getTooltip(ITooltipBuilder tooltip, RecipeCrusher recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
    tooltip.addAll(bar.getTooltipLines((int) mouseX, (int) mouseY, recipe.energy.getEnergyTotal()));
  }

  @Override
  public void setRecipe(IRecipeLayoutBuilder builder, RecipeCrusher recipe, IFocusGroup focuses) {
    builder.addSlot(RecipeIngredientRole.INPUT, 3, 14).add(recipe.at(0));
    builder.addSlot(RecipeIngredientRole.OUTPUT, 35, 6).add(recipe.getResult());
    if (hasBonus(recipe)) {
      builder.addSlot(RecipeIngredientRole.OUTPUT, 34, 31).add(recipe.getRandOutput().bonus);
    }
  }
}
