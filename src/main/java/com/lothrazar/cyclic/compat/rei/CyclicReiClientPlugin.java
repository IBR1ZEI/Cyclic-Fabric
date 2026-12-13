package com.lothrazar.cyclic.compat.rei;

import static com.lothrazar.cyclic.compat.rei.CyclicReiCategory.input;
import static com.lothrazar.cyclic.compat.rei.CyclicReiCategory.output;

import java.util.ArrayList;
import java.util.List;
import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.block.crusher.ContainerCrusher;
import com.lothrazar.cyclic.block.crusher.RecipeCrusher;
import com.lothrazar.cyclic.block.crusher.ScreenCrusher;
import com.lothrazar.cyclic.block.generatorfluid.RecipeGeneratorFluid;
import com.lothrazar.cyclic.block.generatorfluid.ScreenGeneratorFluid;
import com.lothrazar.cyclic.block.generatoritem.ContainerGeneratorDrops;
import com.lothrazar.cyclic.block.generatoritem.RecipeGeneratorItem;
import com.lothrazar.cyclic.block.generatoritem.ScreenGeneratorDrops;
import com.lothrazar.cyclic.block.melter.ContainerMelter;
import com.lothrazar.cyclic.block.melter.RecipeMelter;
import com.lothrazar.cyclic.block.melter.ScreenMelter;
import com.lothrazar.cyclic.block.packager.ContainerPackager;
import com.lothrazar.cyclic.block.packager.ScreenPackager;
import com.lothrazar.cyclic.block.packager.UtilPackager;
import com.lothrazar.cyclic.block.solidifier.ContainerSolidifier;
import com.lothrazar.cyclic.block.solidifier.RecipeSolidifier;
import com.lothrazar.cyclic.block.solidifier.ScreenSolidifier;
import com.lothrazar.cyclic.block.solidifier.TileSolidifier;
import com.lothrazar.cyclic.block.workbench.ContainerWorkbench;
import com.lothrazar.cyclic.compat.jei.ClientRecipeCache;
import com.lothrazar.cyclic.item.crafting.CraftingBagContainer;
import com.lothrazar.cyclic.item.crafting.simple.CraftingStickContainer;
import com.lothrazar.cyclic.registry.BlockRegistry;
import com.lothrazar.cyclic.registry.CyclicRecipeType;
import com.lothrazar.cyclic.registry.ItemRegistry;
import com.lothrazar.cyclic.registry.TextureRegistry;
import com.lothrazar.library.gui.EnergyBar;
import com.lothrazar.library.gui.TexturedProgress;
import com.lothrazar.library.util.ChatUtil;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import me.shedaniel.rei.api.client.registry.transfer.TransferHandlerRegistry;
import me.shedaniel.rei.api.client.registry.transfer.simple.SimpleTransferHandler;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.plugin.common.BuiltinPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;

/**
 * REI version of CyclicPluginJEI. Registered through the "rei_client" entrypoint in fabric.mod.json.
 */
public class CyclicReiClientPlugin implements REIClientPlugin {

  private static final int FONT = 0xFFFFFFFF;

  private static Identifier tex(String name) {
    return Identifier.fromNamespaceAndPath(ModCyclic.MODID, "textures/jei/" + name + ".png");
  }

  private static Component title(Block block) {
    return ChatUtil.ilang(block.getDescriptionId());
  }

  private static Font font() {
    return Minecraft.getInstance().font;
  }

  private static EnergyBar bar(int top, int left, int height) {
    EnergyBar bar = new EnergyBar(font(), TileSolidifier.MAX);
    if (height > 0) {
      bar.setHeight(height);
    }
    bar.guiTop = top;
    bar.guiLeft = left;
    return bar;
  }

  private static <T> List<T> concat(List<T> a, List<T> b) {
    List<T> all = new ArrayList<>(a);
    all.addAll(b);
    return all;
  }

  @Override
  public void registerCategories(CategoryRegistry registry) {
    EnergyBar melterBar = bar(-4, -2, 0);
    TexturedProgress melterProgress = new TexturedProgress(font(), 58, 26, 24, 17, TextureRegistry.ARROW);
    registry.add(new CyclicReiCategory<>(ReiKinds.MELTER, title(BlockRegistry.MELTER.get()), BlockRegistry.MELTER.get(), tex("melter_recipe"), 169, 69,
        new CyclicReiCategory.Layout<RecipeMelter>() {

          @Override
          public void slots(List<Widget> w, CyclicDisplay<RecipeMelter> d, int x, int y) {
            input(w, x + 4, y + 19, d.getInputEntries().get(0));
            input(w, x + 22, y + 19, d.getInputEntries().get(1));
            output(w, x + 132, y + 19, d.getOutputEntries().get(0));
          }

          @Override
          public void draw(GuiGraphicsExtractor gg, RecipeMelter r) {
            gg.text(font(), r.getEnergy().getRfPertick() + " RF/t", 58, 9, FONT);
            melterBar.draw(gg, r.getEnergy().getEnergyTotal());
            melterProgress.draw(gg, 0);
          }

          @Override
          public List<Component> tooltip(RecipeMelter r, int mx, int my) {
            return concat(melterBar.getTooltipLines(mx, my, r.getEnergy().getEnergyTotal()), melterProgress.getTooltipLines(mx, my, r.getEnergy().getTicks()));
          }
        }));
    EnergyBar solidBar = bar(-4, -2, 0);
    TexturedProgress solidProgress = new TexturedProgress(font(), 63, 25, 24, 17, TextureRegistry.ARROW);
    registry.add(new CyclicReiCategory<>(ReiKinds.SOLIDIFIER, title(BlockRegistry.SOLIDIFIER.get()), BlockRegistry.SOLIDIFIER.get(), tex("solidifier_recipe"), 169, 69,
        new CyclicReiCategory.Layout<RecipeSolidifier>() {

          @Override
          public void slots(List<Widget> w, CyclicDisplay<RecipeSolidifier> d, int x, int y) {
            input(w, x + 34, y + 7, d.getInputEntries().get(0));
            input(w, x + 34, y + 25, d.getInputEntries().get(1));
            input(w, x + 34, y + 43, d.getInputEntries().get(2));
            input(w, x + 4, y + 25, d.getInputEntries().get(3));
            output(w, x + 104, y + 25, d.getOutputEntries().get(0));
          }

          @Override
          public void draw(GuiGraphicsExtractor gg, RecipeSolidifier r) {
            gg.text(font(), r.getEnergy().getRfPertick() + " RF/t", 55, 10, FONT);
            solidBar.draw(gg, r.getEnergy().getEnergyTotal());
            solidProgress.draw(gg, 0);
          }

          @Override
          public List<Component> tooltip(RecipeSolidifier r, int mx, int my) {
            return concat(solidBar.getTooltipLines(mx, my, r.getEnergy().getEnergyTotal()), solidProgress.getTooltipLines(mx, my, r.getEnergy().getTicks()));
          }
        }));
    EnergyBar crushBar = bar(-8, -16, 48);
    registry.add(new CyclicReiCategory<>(ReiKinds.CRUSHER, title(BlockRegistry.CRUSHER.get()), BlockRegistry.CRUSHER.get(), tex("crusher"), 155, 49,
        new CyclicReiCategory.Layout<RecipeCrusher>() {

          @Override
          public void slots(List<Widget> w, CyclicDisplay<RecipeCrusher> d, int x, int y) {
            input(w, x + 3, y + 14, d.getInputEntries().get(0));
            output(w, x + 35, y + 6, d.getOutputEntries().get(0));
            if (d.getOutputEntries().size() > 1) {
              output(w, x + 34, y + 31, d.getOutputEntries().get(1));
            }
          }

          @Override
          public void draw(GuiGraphicsExtractor gg, RecipeCrusher r) {
            int ticks = r.energy.getTicks();
            gg.text(font(), ticks < 40 ? ticks + " t" : (ticks / 20) + " s", 78, 6, FONT);
            gg.text(font(), r.energy.getRfPertick() + " RF/t", 78, 16, FONT);
            if (ReiKinds.hasBonus(r)) {
              gg.text(font(), r.getRandOutput().percent + "%", 56, 36, FONT);
            }
            crushBar.draw(gg, r.energy.getEnergyTotal());
          }

          @Override
          public List<Component> tooltip(RecipeCrusher r, int mx, int my) {
            return crushBar.getTooltipLines(mx, my, r.energy.getEnergyTotal());
          }
        }));
    registry.add(new CyclicReiCategory<>(ReiKinds.GENERATOR_ITEM, title(BlockRegistry.GENERATOR_ITEM.get()), BlockRegistry.GENERATOR_ITEM.get(), tex("generator_item"), 118, 32,
        new CyclicReiCategory.Layout<RecipeGeneratorItem>() {

          @Override
          public void slots(List<Widget> w, CyclicDisplay<RecipeGeneratorItem> d, int x, int y) {
            input(w, x + 6, y + 7, d.getInputEntries().get(0));
          }

          @Override
          public void draw(GuiGraphicsExtractor gg, RecipeGeneratorItem r) {
            gg.text(font(), r.getTicks() + " t", 60, 0, FONT);
            gg.text(font(), r.getRfPertick() + " RF/t", 60, 10, FONT);
            gg.text(font(), r.getEnergyTotal() + " RF", 60, 20, FONT);
          }
        }));
    registry.add(new CyclicReiCategory<>(ReiKinds.GENERATOR_FLUID, title(BlockRegistry.GENERATOR_FLUID.get()), BlockRegistry.GENERATOR_FLUID.get(), tex("generator_fluid"), 118, 32,
        new CyclicReiCategory.Layout<RecipeGeneratorFluid>() {

          @Override
          public void slots(List<Widget> w, CyclicDisplay<RecipeGeneratorFluid> d, int x, int y) {
            input(w, x + 6, y + 7, d.getInputEntries().get(0));
          }

          @Override
          public void draw(GuiGraphicsExtractor gg, RecipeGeneratorFluid r) {
            gg.text(font(), r.getTicks() + " t", 60, 0, FONT);
            gg.text(font(), r.getRfpertick() + " RF/t", 60, 10, FONT);
            gg.text(font(), r.getRfTotal() + " RF", 60, 20, FONT);
          }
        }));
    registry.add(new CyclicReiCategory<>(ReiKinds.PACKAGER, title(BlockRegistry.PACKAGER.get()), BlockRegistry.PACKAGER.get(), tex("packager"), 118, 32,
        new CyclicReiCategory.Layout<ReiKinds.PackagerEntry>() {

          @Override
          public void slots(List<Widget> w, CyclicDisplay<ReiKinds.PackagerEntry> d, int x, int y) {
            input(w, x + 6, y + 7, d.getInputEntries().get(0));
            output(w, x + 69, y + 8, d.getOutputEntries().get(0));
          }
        }));
    registry.addWorkstations(ReiKinds.PACKAGER.category, EntryStacks.of(BlockRegistry.PACKAGER.get()));
    registry.addWorkstations(BuiltinPlugin.CRAFTING, EntryStacks.of(BlockRegistry.CRAFTER.get()), EntryStacks.of(ItemRegistry.CRAFTING_BAG.get()),
        EntryStacks.of(ItemRegistry.CRAFTING_STICK.get()), EntryStacks.of(BlockRegistry.WORKBENCH.get()));
    registry.addWorkstations(ReiKinds.MELTER.category, EntryStacks.of(BlockRegistry.MELTER.get()));
    registry.addWorkstations(ReiKinds.SOLIDIFIER.category, EntryStacks.of(BlockRegistry.SOLIDIFIER.get()));
    registry.addWorkstations(ReiKinds.GENERATOR_ITEM.category, EntryStacks.of(BlockRegistry.GENERATOR_ITEM.get()));
    registry.addWorkstations(ReiKinds.GENERATOR_FLUID.category, EntryStacks.of(BlockRegistry.GENERATOR_FLUID.get()));
    registry.addWorkstations(ReiKinds.CRUSHER.category, EntryStacks.of(BlockRegistry.CRUSHER.get()));
  }

  @Override
  public void registerDisplays(DisplayRegistry registry) {
    ClientRecipeCache.getAll(CyclicRecipeType.MELTER.get()).forEach(h -> registry.add(ReiKinds.MELTER.display(h.value())));
    ClientRecipeCache.getAll(CyclicRecipeType.SOLID.get()).forEach(h -> registry.add(ReiKinds.SOLIDIFIER.display(h.value())));
    ClientRecipeCache.getAll(CyclicRecipeType.CRUSHER.get()).forEach(h -> registry.add(ReiKinds.CRUSHER.display(h.value())));
    ClientRecipeCache.getAll(CyclicRecipeType.GENERATOR_ITEM.get()).forEach(h -> registry.add(ReiKinds.GENERATOR_ITEM.display(h.value())));
    ClientRecipeCache.getAll(CyclicRecipeType.GENERATOR_FLUID.get()).forEach(h -> registry.add(ReiKinds.GENERATOR_FLUID.display(h.value())));
    var level = Minecraft.getInstance().level;
    if (level != null) {
      for (RecipeHolder<CraftingRecipe> holder : ClientRecipeCache.getAll(RecipeType.CRAFTING)) {
        ReiKinds.PackagerEntry entry = packagerEntry(holder.value(), level.registryAccess());
        if (entry != null) {
          registry.add(ReiKinds.PACKAGER.display(entry));
        }
      }
    }
  }

  /** same rules as the JEI packager category: N of the first ingredient in, recipe result out */
  private static ReiKinds.PackagerEntry packagerEntry(CraftingRecipe recipe, net.minecraft.core.RegistryAccess ra) {
    if (!UtilPackager.isRecipeValid(recipe, ra)) {
      return null;
    }
    List<Ingredient> ingredients = recipe.placementInfo().ingredients();
    if (ingredients.isEmpty()) {
      return null;
    }
    int count = 0;
    for (Ingredient ing : ingredients) {
      if (!ing.isEmpty() && ing.items().findAny().isPresent()) {
        count++;
      }
    }
    final int sz = count;
    List<ItemStack> inputs = new ArrayList<>();
    ingredients.get(0).items().forEach(item -> inputs.add(new ItemStack(item, sz)));
    try {
      return new ReiKinds.PackagerEntry(inputs, recipe.assemble(CraftingInput.EMPTY));
    }
    catch (Exception e) {
      return null;
    }
  }

  @Override
  public void registerScreens(ScreenRegistry registry) {
    registry.registerContainerClickArea(new Rectangle(68, 37, 24, 17), ScreenMelter.class, ReiKinds.MELTER.category);
    registry.registerContainerClickArea(new Rectangle(68, 37, 24, 17), ScreenSolidifier.class, ReiKinds.SOLIDIFIER.category);
    registry.registerContainerClickArea(new Rectangle(38, 6, 100, 10), ScreenGeneratorDrops.class, ReiKinds.GENERATOR_ITEM.category);
    registry.registerContainerClickArea(new Rectangle(28, 6, 120, 10), ScreenGeneratorFluid.class, ReiKinds.GENERATOR_FLUID.category);
    registry.registerContainerClickArea(new Rectangle(60, 4, 52, 12), ScreenPackager.class, ReiKinds.PACKAGER.category);
    registry.registerContainerClickArea(new Rectangle(76, 38, 20, 20), ScreenCrusher.class, ReiKinds.CRUSHER.category);
  }

  @Override
  public void registerTransferHandlers(TransferHandlerRegistry registry) {
    // same slot ranges as the JEI transfer handlers
    registry.register(SimpleTransferHandler.create(ContainerMelter.class, ReiKinds.MELTER.category, new SimpleTransferHandler.IntRange(0, 2)));
    registry.register(SimpleTransferHandler.create(ContainerSolidifier.class, ReiKinds.SOLIDIFIER.category, new SimpleTransferHandler.IntRange(0, 3)));
    registry.register(SimpleTransferHandler.create(CraftingBagContainer.class, BuiltinPlugin.CRAFTING, new SimpleTransferHandler.IntRange(1, 10)));
    registry.register(SimpleTransferHandler.create(CraftingStickContainer.class, BuiltinPlugin.CRAFTING, new SimpleTransferHandler.IntRange(1, 10)));
    registry.register(SimpleTransferHandler.create(ContainerWorkbench.class, BuiltinPlugin.CRAFTING, new SimpleTransferHandler.IntRange(1, 10)));
    registry.register(SimpleTransferHandler.create(ContainerGeneratorDrops.class, ReiKinds.GENERATOR_ITEM.category, new SimpleTransferHandler.IntRange(0, 1)));
    registry.register(SimpleTransferHandler.create(ContainerCrusher.class, ReiKinds.CRUSHER.category, new SimpleTransferHandler.IntRange(0, 1)));
    registry.register(SimpleTransferHandler.create(ContainerPackager.class, ReiKinds.PACKAGER.category, new SimpleTransferHandler.IntRange(0, 1)));
  }
}
