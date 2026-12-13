package com.lothrazar.cyclic.compat.jei;

import java.util.Collection;
import java.util.List;
import com.lothrazar.cyclic.ModCyclic;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.recipe.v1.FabricRecipeAccess;
import net.fabricmc.fabric.api.recipe.v1.sync.SynchronizedRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Client view of server recipes. Since 1.21.2 vanilla no longer sends recipes to the client, so Cyclic serializers are registered with Fabric recipe sync (see ModCyclic) and the synced set is cached here before JEI reads it. Free of JEI classes so it can load without JEI installed.
 */
public final class ClientRecipeCache {

  private static final Identifier PHASE = Identifier.fromNamespaceAndPath(ModCyclic.MODID, "recipe_cache");
  private static SynchronizedRecipes synced;

  private ClientRecipeCache() {}

  public static void init() {
    ClientRecipeSynchronizedEvent.EVENT.register(PHASE, (mc, recipes) -> synced = recipes);
    ClientRecipeSynchronizedEvent.EVENT.addPhaseOrdering(PHASE, Event.DEFAULT_PHASE);
  }

  public static <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> getAll(RecipeType<T> type) {
    SynchronizedRecipes recipes = synced;
    Minecraft mc = Minecraft.getInstance();
    if (recipes == null && mc.level != null && (Object) mc.level.recipeAccess() instanceof FabricRecipeAccess access) {
      recipes = access.getSynchronizedRecipes();
    }
    if (recipes != null) {
      Collection<RecipeHolder<T>> found = recipes.getAllOfType(type);
      if (!found.isEmpty()) {
        return List.copyOf(found);
      }
    }
    MinecraftServer server = mc.getSingleplayerServer();
    if (server != null) {
      return List.copyOf(server.getRecipeManager().recipes.byType(type));
    }
    return List.of();
  }
}
