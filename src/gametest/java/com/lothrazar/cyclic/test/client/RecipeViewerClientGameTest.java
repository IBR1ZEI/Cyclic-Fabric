package com.lothrazar.cyclic.test.client;

import java.util.ArrayList;
import java.util.List;
import com.lothrazar.cyclic.test.client.compat.JeiCheck;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Checks the recipe viewer that runs alongside Cyclic (JEI or REI, never both): every Cyclic recipe category is
 * registered and holds recipes, and each category screen opens (screenshot jei-<category> or rei-<category>).
 */
@SuppressWarnings("UnstableApiUsage")
public class RecipeViewerClientGameTest implements FabricClientGameTest {

  /** Categories both Cyclic plugins register, as cyclic:<path>. */
  public static final List<String> CATEGORIES = List.of("melter", "solidifier", "crusher", "generator_item", "generator_fluid", "packager");

  @Override
  public void runTest(ClientGameTestContext context) {
    if (ClientTestFilter.skip(this)) {
      return;
    }
    boolean jei = FabricLoader.getInstance().isModLoaded("jei");
    boolean rei = FabricLoader.getInstance().isModLoaded("roughlyenoughitems");
    if (!jei && !rei) {
      throw new AssertionError("neither JEI nor REI is loaded, nothing to check");
    }
    List<String> problems = new ArrayList<>();
    try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
      singleplayer.getConnection().waitForChunksRender();
      if (jei) {
        JeiCheck.run(context, problems);
      }
      else {
        // by name: ReiCheck is only compiled when the build has REI (rei_version set)
        try {
          Class.forName("com.lothrazar.cyclic.test.client.compat.ReiCheck")
              .getMethod("run", ClientGameTestContext.class, List.class)
              .invoke(null, context, problems);
        }
        catch (java.lang.reflect.InvocationTargetException e) {
          switch (e.getCause()) {
            case RuntimeException runtime -> throw runtime;
            case Error error -> throw error;
            default -> throw new AssertionError("REI check failed", e.getCause());
          }
        }
        catch (ReflectiveOperationException e) {
          throw new AssertionError("REI check failed to run", e);
        }
      }
    }
    if (!problems.isEmpty()) {
      throw new AssertionError(problems.size() + " recipe viewer problem(s):\n  " + String.join("\n  ", problems));
    }
  }
}
