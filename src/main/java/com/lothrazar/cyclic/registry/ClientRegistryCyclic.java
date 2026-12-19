package com.lothrazar.cyclic.registry;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.block.antipotion.RenderBeaconAnti;
import com.lothrazar.cyclic.block.anvil.ScreenAnvil;
import com.lothrazar.cyclic.block.anvilmagma.ScreenAnvilMagma;
import com.lothrazar.cyclic.block.anvilvoid.ScreenAnvilVoid;
import com.lothrazar.cyclic.block.battery.ScreenBattery;
import com.lothrazar.cyclic.block.batteryclay.ScreenClayBattery;
import com.lothrazar.cyclic.block.beaconpotion.RenderBeaconPotion;
import com.lothrazar.cyclic.block.beaconpotion.ScreenPotion;
import com.lothrazar.cyclic.block.beaconredstone.RenderBeaconRedstone;
import com.lothrazar.cyclic.block.breaker.ScreenBreaker;
import com.lothrazar.cyclic.block.cable.TileCableBase;
import com.lothrazar.cyclic.block.cable.fluid.ScreenCableFluid;
import com.lothrazar.cyclic.block.cable.item.ScreenCableItem;
import com.lothrazar.cyclic.block.clock.ScreenClock;
import com.lothrazar.cyclic.block.collectfluid.RenderFluidCollect;
import com.lothrazar.cyclic.block.collectfluid.ScreenFluidCollect;
import com.lothrazar.cyclic.block.collectitem.RenderItemCollect;
import com.lothrazar.cyclic.block.collectitem.ScreenItemCollector;
import com.lothrazar.cyclic.block.conveyor.ConveyorItemRenderer;
import com.lothrazar.cyclic.block.crafter.ScreenCrafter;
import com.lothrazar.cyclic.block.crate.ScreenCrate;
import com.lothrazar.cyclic.block.cratemini.ScreenCrateMini;
import com.lothrazar.cyclic.block.crusher.ScreenCrusher;
import com.lothrazar.cyclic.block.detectorentity.RenderDetector;
import com.lothrazar.cyclic.block.detectorentity.ScreenDetector;
import com.lothrazar.cyclic.block.detectoritem.RenderDetectorItem;
import com.lothrazar.cyclic.block.detectoritem.ScreenDetectorItem;
import com.lothrazar.cyclic.block.disenchant.RenderDisenchant;
import com.lothrazar.cyclic.block.disenchant.ScreenDisenchant;
import com.lothrazar.cyclic.block.dropper.RenderDropper;
import com.lothrazar.cyclic.block.dropper.ScreenDropper;
import com.lothrazar.cyclic.block.enderitemshelf.ItemShelfRenderer;
import com.lothrazar.cyclic.block.endershelf.EnderShelfRenderer;
import com.lothrazar.cyclic.block.expcollect.ScreenExpPylon;
import com.lothrazar.cyclic.block.facade.RenderCableFacade;
import com.lothrazar.cyclic.block.facade.light.RenderLightFacade;
import com.lothrazar.cyclic.block.facade.soundmuff.SoundmuffRenderFacade;
import com.lothrazar.cyclic.block.fan.RenderFan;
import com.lothrazar.cyclic.block.fan.ScreenFan;
import com.lothrazar.cyclic.block.fishing.RenderFisher;
import com.lothrazar.cyclic.block.fishing.ScreenFisher;
import com.lothrazar.cyclic.block.forester.RenderForester;
import com.lothrazar.cyclic.block.forester.ScreenForester;
import com.lothrazar.cyclic.block.generatorfluid.ScreenGeneratorFluid;
import com.lothrazar.cyclic.block.generatorfood.ScreenGeneratorFood;
import com.lothrazar.cyclic.block.generatorfuel.ScreenGeneratorFuel;
import com.lothrazar.cyclic.block.generatoritem.ScreenGeneratorDrops;
import com.lothrazar.cyclic.block.generatorsolar.ScreenGeneratorSolar;
import com.lothrazar.cyclic.block.harvester.RenderHarvester;
import com.lothrazar.cyclic.block.harvester.ScreenHarvester;
import com.lothrazar.cyclic.block.laser.RenderLaser;
import com.lothrazar.cyclic.block.laser.ScreenLaser;
import com.lothrazar.cyclic.block.melter.RenderMelter;
import com.lothrazar.cyclic.block.melter.ScreenMelter;
import com.lothrazar.cyclic.block.miner.RenderMiner;
import com.lothrazar.cyclic.block.miner.ScreenMiner;
import com.lothrazar.cyclic.block.packager.ScreenPackager;
import com.lothrazar.cyclic.block.peatfarm.RenderPeatFarm;
import com.lothrazar.cyclic.block.peatfarm.ScreenPeatFarm;
import com.lothrazar.cyclic.block.placer.ScreenPlacer;
import com.lothrazar.cyclic.block.placerfluid.ScreenPlacerFluid;
import com.lothrazar.cyclic.block.screen.RenderScreentext;
import com.lothrazar.cyclic.block.screen.ScreenScreentext;
import com.lothrazar.cyclic.block.shapebuilder.RenderStructure;
import com.lothrazar.cyclic.block.shapebuilder.ScreenStructure;
import com.lothrazar.cyclic.block.shapedata.RenderShapedata;
import com.lothrazar.cyclic.block.shapedata.ScreenShapedata;
import com.lothrazar.cyclic.block.solidifier.RenderSolidifier;
import com.lothrazar.cyclic.block.solidifier.ScreenSolidifier;
import com.lothrazar.cyclic.block.soundplay.ScreenSoundPlayer;
import com.lothrazar.cyclic.block.soundrecord.ScreenSoundRecorder;
import com.lothrazar.cyclic.block.sprinkler.RenderSprinkler;
import com.lothrazar.cyclic.block.tank.RenderTank;
import com.lothrazar.cyclic.block.tp.ScreenTeleport;
import com.lothrazar.cyclic.block.uncrafter.ScreenUncraft;
import com.lothrazar.cyclic.block.user.ScreenUser;
import com.lothrazar.cyclic.block.wireless.energy.ScreenWirelessEnergy;
import com.lothrazar.cyclic.block.wireless.fluid.ScreenWirelessFluid;
import com.lothrazar.cyclic.block.wireless.item.ScreenWirelessItem;
import com.lothrazar.cyclic.block.wireless.redstone.RenderTransmit;
import com.lothrazar.cyclic.block.wireless.redstone.ScreenTransmit;
import com.lothrazar.cyclic.block.workbench.ScreenWorkbench;
import com.lothrazar.cyclic.config.ClientConfigCyclic;
import com.lothrazar.cyclic.fluid.FluidBiomassHolder;
import com.lothrazar.cyclic.fluid.FluidHoneyHolder;
import com.lothrazar.cyclic.fluid.FluidMagmaHolder;
import com.lothrazar.cyclic.fluid.FluidSlimeHolder;
import com.lothrazar.cyclic.fluid.FluidWaxHolder;
import com.lothrazar.cyclic.fluid.FluidXpJuiceHolder;
import com.lothrazar.cyclic.item.boomerang.BoomerangRenderer;
import com.lothrazar.cyclic.item.crafting.CraftingBagScreen;
import com.lothrazar.cyclic.item.crafting.simple.CraftingStickScreen;
import com.lothrazar.cyclic.item.datacard.filter.ScreenFilterCard;
import com.lothrazar.cyclic.item.enderbook.EnderBookScreen;
import com.lothrazar.cyclic.item.lunchbox.LunchboxOverlayTintSource;
import com.lothrazar.cyclic.item.lunchbox.ScreenLunchbox;
import com.lothrazar.cyclic.item.storagebag.ScreenStorageBag;
import com.lothrazar.cyclic.item.storagebag.StorageBagBodyTintSource;
import com.lothrazar.cyclic.render.ShieldMaterialSpecialRenderer;
import com.lothrazar.cyclic.util.CapabilityUtil;
import com.lothrazar.cyclic.util.RegistryHolder;
import com.lothrazar.library.render.type.FakeBlockRenderTypes;
import com.lothrazar.library.render.type.FluidTankRenderType;
import com.lothrazar.library.render.type.LaserRenderType;
import com.lothrazar.library.render.type.LineRenderType;
import com.lothrazar.library.render.type.OverlayRenderType;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;

public class ClientRegistryCyclic {

  // 26.4: renderers and screens are client registries; their register helpers take the writable registry
  @SuppressWarnings({ "unchecked", "rawtypes" })
  private static final WritableRegistry<BlockEntityRendererProvider<?, ?>> BLOCK_ENTITY_RENDERERS = (WritableRegistry) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER;
  @SuppressWarnings({ "unchecked", "rawtypes" })
  private static final WritableRegistry<MenuScreens.ScreenConstructor<?, ?>> MENU_SCREENS = (WritableRegistry) BuiltInClientRegistries.MENU_SCREEN;

  public static final HudElement ENERGY_HUD_LAYER = guiGraphics -> {
    if (!ClientConfigCyclic.ENERGY_HUD.get()) {
      return;
    }
    LocalPlayer player = Minecraft.getInstance().player;
    if (player == null) {
      return;
    }
    var e = CapabilityUtil.energy(player.getMainHandItem());
    if (e != null) {
      final String toDisplay = e.getEnergyStored() + "/" + e.getMaxEnergyStored();
      guiGraphics.text(Minecraft.getInstance().font, toDisplay, 10, 10, 0xFFFF0000);
    }
  };

  public static final net.minecraft.client.KeyMapping.Category KEY_CATEGORY = net.minecraft.client.KeyMapping.Category.register(net.minecraft.resources.Identifier.fromNamespaceAndPath(ModCyclic.MODID, "category"));
  // 26.3: SDL replaces GLFW; default keys are InputConstants.KEY_* (SDL scancodes)
  public static final net.minecraft.client.KeyMapping CAKE = new net.minecraft.client.KeyMapping("key." + ModCyclic.MODID + ".cake", com.mojang.blaze3d.platform.InputConstants.KEY_X, KEY_CATEGORY);

  public static void init() {
    net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(CAKE);
    initClientRegistries();
    HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Identifier.fromNamespaceAndPath(ModCyclic.MODID, "energy_hud"), ENERGY_HUD_LAYER);
    HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "hud_text"), com.lothrazar.cyclic.render.CyclicHudOverlay.LAYER);
    registerBlockEntityRenderers();
    registerEntityRenderers();
    registerMenuScreens();
    registerFluidModels();
    registerItemModelTypes();
    registerFluidOverlayBlocks();
  }

  /** blocks that declared NeoForge shouldDisplayFluidOverlay now show the water overlay through Fabric */
  private static void registerFluidOverlayBlocks() {
    for (var holder : BlockRegistry.BLOCKS.getEntries()) {
      net.minecraft.world.level.block.Block b = holder.get();
      for (Class<?> c = b.getClass(); c != null && c != net.minecraft.world.level.block.Block.class; c = c.getSuperclass()) {
        boolean declares = false;
        for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
          if (m.getName().equals("shouldDisplayFluidOverlay")) {
            declares = true;
            break;
          }
        }
        if (declares) {
          FluidRenderingRegistry.setBlockTransparency(b, true);
          break;
        }
      }
    }
  }

  public static void initClientRegistries() {
    RegistryHolder.CLIENT_LOOKUP = () -> {
      var mc = Minecraft.getInstance();
      if (mc.level != null) {
        return mc.level.registryAccess();
      }
      var conn = mc.getConnection();
      if (conn != null) {
        return conn.registryAccess();
      }
      return null;
    };
  }

  private static void registerBlockEntityRenderers() {
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.PEAT_FARM.get(), RenderPeatFarm::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.STRUCTURE.get(), RenderStructure::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.COLLECTOR_FLUID.get(), RenderFluidCollect::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.COLLECTOR.get(), RenderItemCollect::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.DETECTOR_ENTITY.get(), RenderDetector::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.DETECTOR_ITEM.get(), RenderDetectorItem::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.DISENCHANTER.get(), RenderDisenchant::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.DROPPER.get(), RenderDropper::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.SHELF.get(), ItemShelfRenderer::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.FAN.get(), RenderFan::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.ENDER_SHELF.get(), EnderShelfRenderer::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.FISHER.get(), RenderFisher::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.FORESTER.get(), RenderForester::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.HARVESTER.get(), RenderHarvester::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.LASER.get(), RenderLaser::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.LIGHT_CAMO.get(), RenderLightFacade::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.MELTER.get(), RenderMelter::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.MINER.get(), RenderMiner::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.SCREEN.get(), RenderScreentext::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.COMPUTER_SHAPE.get(), RenderShapedata::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.SOLIDIFIER.get(), RenderSolidifier::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.SOUNDPROOFING_GHOST.get(), SoundmuffRenderFacade::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.SPRINKLER.get(), RenderSprinkler::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.TANK.get(), RenderTank::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.WIRELESS_TRANSMITTER.get(), RenderTransmit::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.BEACON.get(), RenderBeaconPotion::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.BEACON_SPONGE.get(), RenderBeaconAnti::new);
    BlockEntityRenderers.register(BLOCK_ENTITY_RENDERERS, TileRegistry.BEACON_REDSTONE.get(), RenderBeaconRedstone::new);
    // each type needs its own provider object, a client registry rejects the same value twice
    BlockEntityRenderers.<TileCableBase, RenderCableFacade.State>register(BLOCK_ENTITY_RENDERERS, TileRegistry.ENERGY_PIPE.get(), RenderCableFacade::new);
    BlockEntityRenderers.<TileCableBase, RenderCableFacade.State>register(BLOCK_ENTITY_RENDERERS, TileRegistry.ITEM_PIPE.get(), RenderCableFacade::new);
    BlockEntityRenderers.<TileCableBase, RenderCableFacade.State>register(BLOCK_ENTITY_RENDERERS, TileRegistry.FLUID_PIPE.get(), RenderCableFacade::new);
  }

  private static void registerEntityRenderers() {
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.SNOW_BOLT.get(), ThrownItemRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.BOOMERANG_STUN.get(), BoomerangRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.BOOMERANG_CARRY.get(), BoomerangRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.BOOMERANG_DAMAGE.get(), BoomerangRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.MOB_CONTAINER_EMPTY.get(), ThrownItemRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.TORCH_BOLT.get(), ThrownItemRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.DUNGEON.get(), ThrownItemRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.EYE.get(), ThrownItemRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.FIRE_BOLT.get(), ThrownItemRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.DARKFIRE_BOLT.get(), ThrownItemRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.ENDER_FISHING.get(), ThrownItemRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.STONE_BOLT.get(), ThrownItemRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.LIGHTNING_BOLT.get(), ThrownItemRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.MAGIC_MISSILE.get(), ThrownItemRenderer::new);
    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, EntityRegistry.CONVEYOR_ITEM.get(), ConveyorItemRenderer::new);
  }

  private static void registerMenuScreens() {
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.STORAGE_BAG.get(), ScreenStorageBag::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.CRAFTING_BAG.get(), CraftingBagScreen::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.ENDER_BOOK.get(), EnderBookScreen::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.INVENTORY_CAKE.get(), com.lothrazar.cyclic.item.food.inventorycake.ScreenCake::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.CRAFTING_STICK.get(), CraftingStickScreen::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.FILTER_DATA.get(), ScreenFilterCard::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.DROPPER.get(), ScreenDropper::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.FISHER.get(), ScreenFisher::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.DETECTOR_ITEM.get(), ScreenDetectorItem::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.GENERATOR_DROPS.get(), ScreenGeneratorDrops::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.BREAKER.get(), ScreenBreaker::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.GENERATOR_FOOD.get(), ScreenGeneratorFood::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.SOLIDIFIER.get(), ScreenSolidifier::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.HARVESTER.get(), ScreenHarvester::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.DETECTOR_ENTITY.get(), ScreenDetector::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.STRUCTURE.get(), ScreenStructure::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.CRATE_MINI.get(), ScreenCrateMini::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.COLLECTOR_FLUID.get(), ScreenFluidCollect::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.CRUSHER.get(), ScreenCrusher::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.PLACER.get(), ScreenPlacer::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.MELTER.get(), ScreenMelter::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.ANVIL_VOID.get(), ScreenAnvilVoid::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.TELEPORT.get(), ScreenTeleport::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.USER.get(), ScreenUser::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.EXPERIENCE_PYLON.get(), ScreenExpPylon::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.UNCRAFTER.get(), ScreenUncraft::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.GENERATOR_FLUID.get(), ScreenGeneratorFluid::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.DISENCHANTER.get(), ScreenDisenchant::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.LASER.get(), ScreenLaser::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.GENERATOR_FUEL.get(), ScreenGeneratorFuel::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.CRATE.get(), ScreenCrate::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.WORKBENCH.get(), ScreenWorkbench::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.SOUND_RECORDER.get(), ScreenSoundRecorder::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.FLUID_PIPE.get(), ScreenCableFluid::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.ITEM_PIPE.get(), ScreenCableItem::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.WIRELESS_ENERGY.get(), ScreenWirelessEnergy::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.WIRELESS_TRANSMITTER.get(), ScreenTransmit::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.WIRELESS_FLUID.get(), ScreenWirelessFluid::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.WIRELESS_ITEM.get(), ScreenWirelessItem::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.SCREEN.get(), ScreenScreentext::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.PACKAGER.get(), ScreenPackager::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.FORESTER.get(), ScreenForester::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.FAN.get(), ScreenFan::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.ANVIL_MAGMA.get(), ScreenAnvilMagma::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.CRAFTER.get(), ScreenCrafter::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.BATTERY.get(), ScreenBattery::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.COLLECTOR.get(), ScreenItemCollector::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.BEACON.get(), ScreenPotion::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.ANVIL.get(), ScreenAnvil::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.PEAT_FARM.get(), ScreenPeatFarm::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.PLACER_FLUID.get(), ScreenPlacerFluid::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.BATTERY_CLAY.get(), ScreenClayBattery::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.CLOCK.get(), ScreenClock::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.GENERATOR_SOLAR.get(), ScreenGeneratorSolar::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.SOUND_PLAYER.get(), ScreenSoundPlayer::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.COMPUTER_SHAPE.get(), ScreenShapedata::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.MINER.get(), ScreenMiner::new);
    MenuScreens.register(MENU_SCREENS, MenuTypeRegistry.LUNCHBOX.get(), ScreenLunchbox::new);
  }

  // the | 0xFF000000 is to force max alpha
  private static void registerFluidModels() {
    registerFluidModel(FluidXpJuiceHolder.FLUID_STILL, FluidXpJuiceHolder.FLUID_FLOW, FluidXpJuiceHolder.COLOR, FluidXpJuiceHolder.STILL);
    registerFluidModel(FluidMagmaHolder.FLUID_STILL, FluidMagmaHolder.FLUID_FLOW, FluidMagmaHolder.COLOR, FluidMagmaHolder.STILL);
    registerFluidModel(FluidSlimeHolder.FLUID_STILL, FluidSlimeHolder.FLUID_FLOW, FluidSlimeHolder.COLOR, FluidSlimeHolder.STILL);
    registerFluidModel(FluidWaxHolder.FLUID_STILL, FluidWaxHolder.FLUID_FLOW, FluidWaxHolder.COLOR, FluidWaxHolder.STILL);
    registerFluidModel(FluidBiomassHolder.FLUID_STILL, FluidBiomassHolder.FLUID_FLOW, FluidBiomassHolder.COLOR, FluidBiomassHolder.STILL);
    registerFluidModel(FluidHoneyHolder.FLUID_STILL, FluidHoneyHolder.FLUID_FLOW, FluidHoneyHolder.COLOR, FluidHoneyHolder.STILL);
  }

  private static void registerFluidModel(Identifier stillTexture, Identifier flowTexture, int color, Supplier<? extends Fluid> fluid) {
    FluidModel.Unbaked model = new FluidModel.Unbaked(new Material(stillTexture, false), new Material(flowTexture, false), null,
        BlockTintSources.constant(color | 0xFF000000));
    FluidRenderingRegistry.register(fluid.get(), model);
  }

  private static void registerItemModelTypes() {
    Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Identifier.fromNamespaceAndPath(ModCyclic.MODID, "shield_wood"), ShieldMaterialSpecialRenderer.WoodUnbaked.MAP_CODEC);
    Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Identifier.fromNamespaceAndPath(ModCyclic.MODID, "shield_leather"), ShieldMaterialSpecialRenderer.LeatherUnbaked.MAP_CODEC);
    Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Identifier.fromNamespaceAndPath(ModCyclic.MODID, "shield_flint"), ShieldMaterialSpecialRenderer.FlintUnbaked.MAP_CODEC);
    Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Identifier.fromNamespaceAndPath(ModCyclic.MODID, "shield_bone"), ShieldMaterialSpecialRenderer.BoneUnbaked.MAP_CODEC);
    Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Identifier.fromNamespaceAndPath(ModCyclic.MODID, "shield_obsidian"), ShieldMaterialSpecialRenderer.ObsidianUnbaked.MAP_CODEC);
    Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, Identifier.fromNamespaceAndPath(ModCyclic.MODID, "lunchbox_overlay"), LunchboxOverlayTintSource.MAP_CODEC);
    Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, Identifier.fromNamespaceAndPath(ModCyclic.MODID, "storage_bag_body"), StorageBagBodyTintSource.MAP_CODEC);
  }
}
