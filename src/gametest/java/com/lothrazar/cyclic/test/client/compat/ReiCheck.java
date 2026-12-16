package com.lothrazar.cyclic.test.client.compat;

import java.util.List;
import com.lothrazar.cyclic.test.client.RecipeViewerClientGameTest;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.view.ViewSearchBuilder;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.plugins.PluginManager;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** REI side of {@link RecipeViewerClientGameTest}. Loaded only when REI is present. */
@SuppressWarnings("UnstableApiUsage")
public final class ReiCheck {

  private static final int RELOAD_TIMEOUT_TICKS = 1200;

  private ReiCheck() {}

  public static void run(ClientGameTestContext context, List<String> problems) {
    // REI reloads its plugins in the background after joining a world
    context.waitFor(mc -> !PluginManager.areAnyReloading()
        && CategoryRegistry.getInstance().tryGet(CategoryIdentifier.of("cyclic", RecipeViewerClientGameTest.CATEGORIES.getFirst())).isPresent(),
        RELOAD_TIMEOUT_TICKS);
    for (String path : RecipeViewerClientGameTest.CATEGORIES) {
      CategoryIdentifier<?> id = CategoryIdentifier.of("cyclic", path);
      boolean registered = context.computeOnClient(mc -> CategoryRegistry.getInstance().tryGet(id).isPresent());
      if (!registered) {
        problems.add("REI: category " + id + " is not registered");
        continue;
      }
      int displays = context.computeOnClient(mc -> DisplayRegistry.getInstance().get(id).size());
      if (displays == 0) {
        problems.add("REI: category " + id + " has no recipes");
        continue;
      }
      boolean opened = context.computeOnClient(mc -> ViewSearchBuilder.builder().addCategory(id).open());
      if (!opened) {
        problems.add("REI: category " + id + " did not open");
        continue;
      }
      context.waitTicks(5);
      context.takeScreenshot("rei-" + path);
      context.runOnClient(mc -> mc.gui.setScreen(null));
      context.waitForScreen(null);
    }
  }
}
