package com.lothrazar.cyclic;

import org.apache.logging.log4j.LogManager;
import com.lothrazar.cyclic.block.crusher.RecipeCrusher;
import com.lothrazar.cyclic.block.generatorfluid.RecipeGeneratorFluid;
import com.lothrazar.cyclic.block.generatoritem.RecipeGeneratorItem;
import com.lothrazar.cyclic.block.melter.RecipeMelter;
import com.lothrazar.cyclic.block.solidifier.RecipeSolidifier;
import com.lothrazar.cyclic.config.ConfigRegistry;
import com.lothrazar.cyclic.data.DataTags;
import com.lothrazar.cyclic.enchant.AutoSmeltEnchant;
import com.lothrazar.cyclic.lib.event.CommonEventHooks;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.lib.util.ServerLifecycleHooks;
import com.lothrazar.cyclic.registry.AttachmentRegistry;
import com.lothrazar.cyclic.registry.BlockRegistry;
import com.lothrazar.cyclic.registry.CapabilityRegistry;
import com.lothrazar.cyclic.registry.CommandRegistry;
import com.lothrazar.cyclic.registry.CyclicRecipeType;
import com.lothrazar.cyclic.registry.EntityRegistry;
import com.lothrazar.cyclic.registry.EventRegistry;
import com.lothrazar.cyclic.registry.FluidRegistry;
import com.lothrazar.cyclic.registry.ItemRegistry;
import com.lothrazar.cyclic.registry.MaterialRegistry;
import com.lothrazar.cyclic.registry.MenuTypeRegistry;
import com.lothrazar.cyclic.registry.PacketRegistry;
import com.lothrazar.cyclic.registry.PotionEffectRegistry;
import com.lothrazar.cyclic.registry.PotionRegistry;
import com.lothrazar.cyclic.registry.SoundRegistry;
import com.lothrazar.cyclic.registry.TileRegistry;
import com.lothrazar.library.FutureLibMod;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;

public class ModCyclic implements ModInitializer {

  public static final String MODID = "cyclic";
  public static final CyclicLogger LOGGER = new CyclicLogger(LogManager.getLogger());

  @Override
  public void onInitialize() {
    FutureLibMod.init();
    ServerLifecycleHooks.init();
    CommonEventHooks.init();
    ConfigRegistry cfg = new ConfigRegistry();
    cfg.setupMain();
    cfg.setupClient();
    MaterialRegistry.setup(); // after config load: materials read armor/tool values from config like 1.20.1
    DataTags.setup();
    NeoForge.EVENT_BUS.register(new CommandRegistry());
    SoundRegistry.SOUND_EVENTS.register();
    FluidRegistry.FLUID_TYPES.register();
    FluidRegistry.registerFluids();
    BlockRegistry.BLOCKS.register();
    ItemRegistry.ITEMS.register();
    TileRegistry.TILES.register();
    MenuTypeRegistry.CONTAINERS.register();
    CyclicRecipeType.RECIPE_TYPES.register();
    CyclicRecipeType.RECIPE_SERIALIZERS.register();
    // 26.1 does not send recipes to clients; sync Cyclic types so JEI (and other viewers) can show them
    RecipeSynchronization.synchronizeRecipeSerializer(RecipeMelter.SERIALIZER);
    RecipeSynchronization.synchronizeRecipeSerializer(RecipeSolidifier.SERIALIZER);
    RecipeSynchronization.synchronizeRecipeSerializer(RecipeCrusher.SERIALIZER);
    RecipeSynchronization.synchronizeRecipeSerializer(RecipeGeneratorItem.SERIALIZER);
    RecipeSynchronization.synchronizeRecipeSerializer(RecipeGeneratorFluid.SERIALIZER);
    EntityRegistry.ENTITIES.register();
    PotionEffectRegistry.MOB_EFFECTS.register();
    PotionRegistry.POTIONS.register();
    PotionRegistry.registerBrewing();
    AttachmentRegistry.init();
    BlockRegistry.CREATIVE_MODE_TABS.register();
    AutoSmeltEnchant.register();
    com.lothrazar.cyclic.item.bauble.CharmBase.registerSwimSpeed();
    com.lothrazar.cyclic.world.FlowerWorldgen.register();
    CapabilityRegistry.register();
    PacketRegistry.setup();
    EventRegistry.setup();
    if (com.lothrazar.cyclic.compat.ModList.get().isLoaded(com.lothrazar.cyclic.compat.CompatConstants.TRINKETS)) {
      com.lothrazar.cyclic.compat.trinkets.TrinketsCompat.init();
    }
  }
}
