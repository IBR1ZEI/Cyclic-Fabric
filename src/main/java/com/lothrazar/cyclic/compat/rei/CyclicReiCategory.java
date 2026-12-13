package com.lothrazar.cyclic.compat.rei;

import java.util.ArrayList;
import java.util.List;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ItemLike;

/**
 * Same layout as the JEI categories: background texture, slots at the 1.20.1 positions, texts and energy bar drawn on top.
 */
public class CyclicReiCategory<R> implements DisplayCategory<CyclicDisplay<R>> {

  private static final int PAD = 4;

  public interface Layout<R> {

    /** add slots; x/y are the recipe origin on screen */
    void slots(List<Widget> widgets, CyclicDisplay<R> display, int x, int y);

    /** draw texts/bars relative to the recipe origin */
    default void draw(GuiGraphicsExtractor gg, R recipe) {}

    /** tooltip lines for a mouse position relative to the recipe origin */
    default List<Component> tooltip(R recipe, int mouseX, int mouseY) {
      return List.of();
    }
  }

  private final CyclicDisplay.Kind<R> kind;
  private final Component title;
  private final Renderer icon;
  private final Identifier texture;
  private final int width;
  private final int height;
  private final Layout<R> layout;

  public CyclicReiCategory(CyclicDisplay.Kind<R> kind, Component title, ItemLike icon, Identifier texture, int width, int height, Layout<R> layout) {
    this.kind = kind;
    this.title = title;
    this.icon = EntryStacks.of(icon);
    this.texture = texture;
    this.width = width;
    this.height = height;
    this.layout = layout;
  }

  @Override
  public CategoryIdentifier<? extends CyclicDisplay<R>> getCategoryIdentifier() {
    return kind.category;
  }

  @Override
  public Component getTitle() {
    return title;
  }

  @Override
  public Renderer getIcon() {
    return icon;
  }

  @Override
  public int getDisplayHeight() {
    return height + 2 * PAD;
  }

  @Override
  public int getDisplayWidth(CyclicDisplay<R> display) {
    return width + 2 * PAD;
  }

  @Override
  public List<Widget> setupDisplay(CyclicDisplay<R> display, Rectangle bounds) {
    List<Widget> widgets = new ArrayList<>();
    final int x = bounds.x + PAD;
    final int y = bounds.y + PAD;
    widgets.add(Widgets.createRecipeBase(bounds));
    widgets.add(Widgets.createTexturedWidget(texture, x, y, 0, 0, width, height, width, height));
    widgets.add(Widgets.createDrawableWidget((gg, mouseX, mouseY, delta) -> {
      gg.pose().pushMatrix();
      gg.pose().translate(x, y);
      layout.draw(gg, display.getRecipe());
      gg.pose().popMatrix();
    }));
    widgets.add(Widgets.createTooltip(point -> {
      List<Component> lines = layout.tooltip(display.getRecipe(), point.x - x, point.y - y);
      return lines.isEmpty() ? null : me.shedaniel.rei.api.client.gui.widgets.Tooltip.create(point, lines);
    }));
    layout.slots(widgets, display, x, y);
    return widgets;
  }

  /** the background textures already contain slot art, like in JEI */
  static void input(List<Widget> widgets, int x, int y, EntryIngredient entries) {
    if (!entries.isEmpty()) {
      widgets.add(Widgets.createSlot(new Point(x, y)).entries(entries).disableBackground().markInput());
    }
  }

  static void output(List<Widget> widgets, int x, int y, EntryIngredient entries) {
    if (!entries.isEmpty()) {
      widgets.add(Widgets.createSlot(new Point(x, y)).entries(entries).disableBackground().markOutput());
    }
  }
}
