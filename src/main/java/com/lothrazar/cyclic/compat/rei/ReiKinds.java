package com.lothrazar.cyclic.compat.rei;

import java.util.ArrayList;
import java.util.List;
import com.lothrazar.cyclic.block.crusher.RecipeCrusher;
import com.lothrazar.cyclic.block.generatorfluid.RecipeGeneratorFluid;
import com.lothrazar.cyclic.block.generatoritem.RecipeGeneratorItem;
import com.lothrazar.cyclic.block.melter.RecipeMelter;
import com.lothrazar.cyclic.block.solidifier.RecipeSolidifier;
import com.lothrazar.cyclic.lib.fluids.FluidStack;
import com.lothrazar.cyclic.lib.fluids.FluidUnits;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Display kinds shared by the common plugin (serializers) and the client plugin (categories).
 */
public final class ReiKinds {

  /** Packager view of a 2x2/3x3 compression crafting recipe: N of one item in, one item out. */
  public record PackagerEntry(List<ItemStack> inputs, ItemStack output) {

    static final MapCodec<PackagerEntry> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        ItemStack.OPTIONAL_CODEC.listOf().fieldOf("inputs").forGetter(PackagerEntry::inputs),
        ItemStack.OPTIONAL_CODEC.fieldOf("output").forGetter(PackagerEntry::output)).apply(i, PackagerEntry::new));
    static final StreamCodec<RegistryFriendlyByteBuf, PackagerEntry> STREAM_CODEC = StreamCodec.composite(
        ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), PackagerEntry::inputs,
        ItemStack.OPTIONAL_STREAM_CODEC, PackagerEntry::output,
        PackagerEntry::new);
  }

  public static final CyclicDisplay.Kind<RecipeMelter> MELTER = new CyclicDisplay.Kind<>("melter", RecipeMelter.CODEC, RecipeMelter.STREAM_CODEC,
      r -> {
        List<EntryIngredient> in = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
          Ingredient ing = r.at(i);
          in.add(ing == null ? EntryIngredient.empty() : EntryIngredients.ofIngredient(ing));
        }
        return in;
      },
      r -> List.of(fluids(List.of(r.getRecipeFluid()))));
  public static final CyclicDisplay.Kind<RecipeSolidifier> SOLIDIFIER = new CyclicDisplay.Kind<>("solidifier", RecipeSolidifier.CODEC, RecipeSolidifier.STREAM_CODEC,
      r -> {
        List<EntryIngredient> in = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
          in.add(r.at(i).map(EntryIngredients::ofIngredient).orElse(EntryIngredient.empty()));
        }
        in.add(fluids(r.getMatchingFluids()));
        return in;
      },
      r -> List.of(EntryIngredients.of(r.getResult())));
  public static final CyclicDisplay.Kind<RecipeCrusher> CRUSHER = new CyclicDisplay.Kind<>("crusher", RecipeCrusher.CODEC, RecipeCrusher.STREAM_CODEC,
      r -> List.of(EntryIngredients.ofIngredient(r.at(0))),
      r -> hasBonus(r)
          ? List.of(EntryIngredients.of(r.getResult()), EntryIngredients.of(r.getRandOutput().bonus))
          : List.of(EntryIngredients.of(r.getResult())));
  public static final CyclicDisplay.Kind<RecipeGeneratorItem> GENERATOR_ITEM = new CyclicDisplay.Kind<>("generator_item", RecipeGeneratorItem.CODEC, RecipeGeneratorItem.STREAM_CODEC,
      r -> List.of(EntryIngredients.ofIngredient(r.at(0))),
      r -> List.of());
  public static final CyclicDisplay.Kind<RecipeGeneratorFluid> GENERATOR_FLUID = new CyclicDisplay.Kind<>("generator_fluid", RecipeGeneratorFluid.CODEC, RecipeGeneratorFluid.STREAM_CODEC,
      r -> List.of(fluids(r.getMatchingFluids())),
      r -> List.of());
  public static final CyclicDisplay.Kind<PackagerEntry> PACKAGER = new CyclicDisplay.Kind<>("packager", PackagerEntry.CODEC, PackagerEntry.STREAM_CODEC,
      r -> List.of(EntryIngredients.ofItemStacks(r.inputs())),
      r -> List.of(EntryIngredients.of(r.output())));

  private ReiKinds() {}

  static boolean hasBonus(RecipeCrusher r) {
    return r.getRandOutput() != null && !r.getRandOutput().bonus.isEmpty() && r.getRandOutput().percent > 0;
  }

  /** Cyclic amounts are mB; REI on Fabric counts droplets. */
  static EntryIngredient fluids(List<FluidStack> list) {
    List<EntryStack<?>> stacks = new ArrayList<>();
    for (FluidStack fs : list) {
      if (!fs.isEmpty()) {
        stacks.add(EntryStacks.of(fs.getFluid(), fs.getAmount() * FluidUnits.DROPLETS_PER_MB));
      }
    }
    return EntryIngredient.of(stacks);
  }
}
