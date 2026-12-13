package com.lothrazar.cyclic.compat.jei;

import java.util.List;
import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.block.melter.RecipeMelter;
import com.lothrazar.cyclic.block.solidifier.TileSolidifier;
import com.lothrazar.cyclic.registry.BlockRegistry;
import com.lothrazar.cyclic.registry.TextureRegistry;
import com.lothrazar.library.gui.EnergyBar;
import com.lothrazar.library.gui.TexturedProgress;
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
import net.minecraft.world.item.crafting.Ingredient;

public class MelterRecipeCategory implements IRecipeCategory<RecipeMelter> {

  private static final int FONT = 0xFFFFFFFF;
  static final IRecipeType<RecipeMelter> TYPE = IRecipeType.create(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "melter"), RecipeMelter.class);
  private final IDrawable gui;
  private final IDrawable icon;
  private final Font font;
  private final EnergyBar bar;
  private final TexturedProgress progress;

  public MelterRecipeCategory(IGuiHelper helper) {
    font = Minecraft.getInstance().font;
    gui = helper.drawableBuilder(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "textures/jei/melter_recipe.png"), 0, 0, 169, 69).setTextureSize(169, 69).build();
    icon = helper.createDrawableItemLike(BlockRegistry.MELTER.get());
    bar = new EnergyBar(font, TileSolidifier.MAX);
    progress = new TexturedProgress(font, 58, 26, 24, 17, TextureRegistry.ARROW);
    bar.guiTop = -4;
    bar.guiLeft = -2;
  }

  @Override
  public Component getTitle() {
    return ChatUtil.ilang(BlockRegistry.MELTER.get().getDescriptionId());
  }

  @Override
  public IDrawable getIcon() {
    return icon;
  }

  @Override
  public int getWidth() {
    return 169;
  }

  @Override
  public int getHeight() {
    return 69;
  }

  @Override
  public IRecipeType<RecipeMelter> getRecipeType() {
    return TYPE;
  }

  @Override
  public void draw(RecipeMelter recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor gg, double mouseX, double mouseY) {
    gui.draw(gg);
    gg.text(font, recipe.getEnergy().getRfPertick() + " RF/t", 58, 9, FONT);
    bar.draw(gg, recipe.getEnergy().getEnergyTotal());
    progress.draw(gg, 0);
  }

  @Override
  public void getTooltip(ITooltipBuilder tooltip, RecipeMelter recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
    tooltip.addAll(bar.getTooltipLines((int) mouseX, (int) mouseY, recipe.getEnergy().getEnergyTotal()));
    tooltip.addAll(progress.getTooltipLines((int) mouseX, (int) mouseY, recipe.getEnergy().getTicks()));
  }

  @Override
  public void setRecipe(IRecipeLayoutBuilder builder, RecipeMelter recipe, IFocusGroup focuses) {
    Ingredient first = recipe.at(0);
    Ingredient second = recipe.at(1);
    if (first != null) {
      builder.addSlot(RecipeIngredientRole.INPUT, 4, 19).add(first);
    }
    if (second != null) {
      builder.addSlot(RecipeIngredientRole.INPUT, 22, 19).add(second);
    }
    JeiFluids.addFluids(builder.addSlot(RecipeIngredientRole.OUTPUT, 132, 19), List.of(recipe.getRecipeFluid()));
  }
}
