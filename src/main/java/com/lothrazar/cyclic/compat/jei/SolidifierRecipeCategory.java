package com.lothrazar.cyclic.compat.jei;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.block.solidifier.RecipeSolidifier;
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

public class SolidifierRecipeCategory implements IRecipeCategory<RecipeSolidifier> {

  private static final int FONT = 0xFFFFFFFF;
  static final IRecipeType<RecipeSolidifier> TYPE = IRecipeType.create(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "solidifier"), RecipeSolidifier.class);
  private final IDrawable gui;
  private final IDrawable icon;
  private final Font font;
  private final EnergyBar bar;
  private final TexturedProgress progress;

  public SolidifierRecipeCategory(IGuiHelper helper) {
    font = Minecraft.getInstance().font;
    gui = helper.drawableBuilder(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "textures/jei/solidifier_recipe.png"), 0, 0, 169, 69).setTextureSize(169, 69).build();
    icon = helper.createDrawableItemLike(BlockRegistry.SOLIDIFIER.get());
    bar = new EnergyBar(font, TileSolidifier.MAX);
    progress = new TexturedProgress(font, 63, 25, 24, 17, TextureRegistry.ARROW);
    bar.guiTop = -4;
    bar.guiLeft = -2;
  }

  @Override
  public Component getTitle() {
    return ChatUtil.ilang(BlockRegistry.SOLIDIFIER.get().getDescriptionId());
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
  public IRecipeType<RecipeSolidifier> getRecipeType() {
    return TYPE;
  }

  @Override
  public void draw(RecipeSolidifier recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor gg, double mouseX, double mouseY) {
    gui.draw(gg);
    gg.text(font, recipe.getEnergy().getRfPertick() + " RF/t", 55, 10, FONT);
    bar.draw(gg, recipe.getEnergy().getEnergyTotal());
    progress.draw(gg, 0);
  }

  @Override
  public void getTooltip(ITooltipBuilder tooltip, RecipeSolidifier recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
    tooltip.addAll(bar.getTooltipLines((int) mouseX, (int) mouseY, recipe.getEnergy().getEnergyTotal()));
    tooltip.addAll(progress.getTooltipLines((int) mouseX, (int) mouseY, recipe.getEnergy().getTicks()));
  }

  @Override
  public void setRecipe(IRecipeLayoutBuilder builder, RecipeSolidifier recipe, IFocusGroup focuses) {
    recipe.at(0).ifPresent(ing -> builder.addSlot(RecipeIngredientRole.INPUT, 34, 7).add(ing));
    recipe.at(1).ifPresent(ing -> builder.addSlot(RecipeIngredientRole.INPUT, 34, 25).add(ing));
    recipe.at(2).ifPresent(ing -> builder.addSlot(RecipeIngredientRole.INPUT, 34, 43).add(ing));
    builder.addSlot(RecipeIngredientRole.OUTPUT, 104, 25).add(recipe.getResult());
    JeiFluids.addFluids(builder.addSlot(RecipeIngredientRole.INPUT, 4, 25), recipe.getMatchingFluids());
  }
}
