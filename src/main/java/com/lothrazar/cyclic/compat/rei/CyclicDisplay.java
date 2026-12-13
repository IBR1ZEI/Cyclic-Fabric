package com.lothrazar.cyclic.compat.rei;

import java.util.List;
import java.util.function.Function;
import com.lothrazar.cyclic.ModCyclic;
import com.mojang.serialization.MapCodec;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * One REI display per Cyclic recipe; the recipe itself is kept for drawing energy/ticks like the JEI categories.
 */
public class CyclicDisplay<R> extends BasicDisplay {

  private final Kind<R> kind;
  private final R recipe;

  public CyclicDisplay(Kind<R> kind, R recipe) {
    super(kind.inputs.apply(recipe), kind.outputs.apply(recipe));
    this.kind = kind;
    this.recipe = recipe;
  }

  public R getRecipe() {
    return recipe;
  }

  @Override
  public CategoryIdentifier<?> getCategoryIdentifier() {
    return kind.category;
  }

  @Override
  public DisplaySerializer<? extends CyclicDisplay<R>> getSerializer() {
    return kind.serializer;
  }

  public static final class Kind<R> {

    final CategoryIdentifier<CyclicDisplay<R>> category;
    final DisplaySerializer<CyclicDisplay<R>> serializer;
    private final Function<R, List<EntryIngredient>> inputs;
    private final Function<R, List<EntryIngredient>> outputs;

    Kind(String path, MapCodec<R> codec, StreamCodec<RegistryFriendlyByteBuf, R> stream, Function<R, List<EntryIngredient>> inputs, Function<R, List<EntryIngredient>> outputs) {
      this.category = CategoryIdentifier.of(ModCyclic.MODID, path);
      this.inputs = inputs;
      this.outputs = outputs;
      this.serializer = DisplaySerializer.of(
          codec.xmap(r -> new CyclicDisplay<>(this, r), CyclicDisplay::getRecipe),
          stream.map(r -> new CyclicDisplay<>(this, r), CyclicDisplay::getRecipe),
          false);
    }

    CyclicDisplay<R> display(R recipe) {
      return new CyclicDisplay<>(this, recipe);
    }
  }
}
