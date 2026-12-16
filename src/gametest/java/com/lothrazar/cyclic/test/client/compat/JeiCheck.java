package com.lothrazar.cyclic.test.client.compat;

import java.util.List;
import com.lothrazar.cyclic.test.client.RecipeViewerClientGameTest;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.resources.Identifier;

/** JEI side of {@link RecipeViewerClientGameTest}. Loaded only when JEI is present. */
@SuppressWarnings("UnstableApiUsage")
public final class JeiCheck {

  private static final int RUNTIME_TIMEOUT_TICKS = 1200;

  private JeiCheck() {}

  public static void run(ClientGameTestContext context, List<String> problems) {
    context.waitFor(mc -> TestJeiPlugin.runtime != null, RUNTIME_TIMEOUT_TICKS);
    for (String path : RecipeViewerClientGameTest.CATEGORIES) {
      String id = "cyclic:" + path;
      IRecipeType<?> type = context.computeOnClient(mc -> runtime().getRecipeManager()
          .getRecipeType(Identifier.fromNamespaceAndPath("cyclic", path)).orElse(null));
      if (type == null) {
        problems.add("JEI: category " + id + " is not registered");
        continue;
      }
      long recipes = context.computeOnClient(mc -> count(runtime().getRecipeManager(), type));
      if (recipes == 0) {
        problems.add("JEI: category " + id + " has no recipes");
        continue;
      }
      context.runOnClient(mc -> runtime().getRecipesGui().showTypes(List.of(type)));
      context.waitTicks(5);
      context.takeScreenshot("jei-" + path);
      context.runOnClient(mc -> mc.gui.setScreen(null));
      context.waitForScreen(null);
    }
  }

  private static <T> long count(IRecipeManager manager, IRecipeType<T> type) {
    return manager.createRecipeLookup(type).get().count();
  }

  private static IJeiRuntime runtime() {
    IJeiRuntime runtime = TestJeiPlugin.runtime;
    if (runtime == null) {
      throw new AssertionError("JEI runtime went away during the test");
    }
    return runtime;
  }
}
