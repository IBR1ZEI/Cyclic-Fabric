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
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;

public class ClientRegistryCyclic {

  public static final HudElement ENERGY_HUD_LAYER = (guiGraphics, deltaTracker) -> {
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
    BlockEntityRendererRegistry.register(TileRegistry.PEAT_FARM.get(), RenderPeatFarm::new);
    BlockEntityRendererRegistry.register(TileRegistry.STRUCTURE.get(), RenderStructure::new);
    BlockEntityRendererRegistry.register(TileRegistry.COLLECTOR_FLUID.get(), RenderFluidCollect::new);
    BlockEntityRendererRegistry.register(TileRegistry.COLLECTOR.get(), RenderItemCollect::new);
    BlockEntityRendererRegistry.register(TileRegistry.DETECTOR_ENTITY.get(), RenderDetector::new);
    BlockEntityRendererRegistry.register(TileRegistry.DETECTOR_ITEM.get(), RenderDetectorItem::new);
    BlockEntityRendererRegistry.register(TileRegistry.DISENCHANTER.get(), RenderDisenchant::new);
    BlockEntityRendererRegistry.register(TileRegistry.DROPPER.get(), RenderDropper::new);
    BlockEntityRendererRegistry.register(TileRegistry.SHELF.get(), ItemShelfRenderer::new);
    BlockEntityRendererRegistry.register(TileRegistry.FAN.get(), RenderFan::new);
    BlockEntityRendererRegistry.register(TileRegistry.ENDER_SHELF.get(), EnderShelfRenderer::new);
    BlockEntityRendererRegistry.register(TileRegistry.FISHER.get(), RenderFisher::new);
    BlockEntityRendererRegistry.register(TileRegistry.FORESTER.get(), RenderForester::new);
    BlockEntityRendererRegistry.register(TileRegistry.HARVESTER.get(), RenderHarvester::new);
    BlockEntityRendererRegistry.register(TileRegistry.LASER.get(), RenderLaser::new);
    BlockEntityRendererRegistry.register(TileRegistry.LIGHT_CAMO.get(), RenderLightFacade::new);
    BlockEntityRendererRegistry.register(TileRegistry.MELTER.get(), RenderMelter::new);
    BlockEntityRendererRegistry.register(TileRegistry.MINER.get(), RenderMiner::new);
    BlockEntityRendererRegistry.register(TileRegistry.SCREEN.get(), RenderScreentext::new);
    BlockEntityRendererRegistry.register(TileRegistry.COMPUTER_SHAPE.get(), RenderShapedata::new);
    BlockEntityRendererRegistry.register(TileRegistry.SOLIDIFIER.get(), RenderSolidifier::new);
    BlockEntityRendererRegistry.register(TileRegistry.SOUNDPROOFING_GHOST.get(), SoundmuffRenderFacade::new);
    BlockEntityRendererRegistry.register(TileRegistry.SPRINKLER.get(), RenderSprinkler::new);
    BlockEntityRendererRegistry.register(TileRegistry.TANK.get(), RenderTank::new);
    BlockEntityRendererRegistry.register(TileRegistry.WIRELESS_TRANSMITTER.get(), RenderTransmit::new);
    BlockEntityRendererRegistry.register(TileRegistry.BEACON.get(), RenderBeaconPotion::new);
    BlockEntityRendererRegistry.register(TileRegistry.BEACON_SPONGE.get(), RenderBeaconAnti::new);
    BlockEntityRendererRegistry.register(TileRegistry.BEACON_REDSTONE.get(), RenderBeaconRedstone::new);
    net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<com.lothrazar.cyclic.block.cable.TileCableBase, RenderCableFacade.State> cableRenderer = RenderCableFacade::new;
    BlockEntityRendererRegistry.register(TileRegistry.ENERGY_PIPE.get(), cableRenderer);
    BlockEntityRendererRegistry.register(TileRegistry.ITEM_PIPE.get(), cableRenderer);
    BlockEntityRendererRegistry.register(TileRegistry.FLUID_PIPE.get(), cableRenderer);
  }

  private static void registerEntityRenderers() {
    EntityRendererRegistry.register(EntityRegistry.SNOW_BOLT.get(), ThrownItemRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.BOOMERANG_STUN.get(), BoomerangRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.BOOMERANG_CARRY.get(), BoomerangRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.BOOMERANG_DAMAGE.get(), BoomerangRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.MOB_CONTAINER_EMPTY.get(), ThrownItemRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.TORCH_BOLT.get(), ThrownItemRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.DUNGEON.get(), ThrownItemRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.EYE.get(), ThrownItemRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.FIRE_BOLT.get(), ThrownItemRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.DARKFIRE_BOLT.get(), ThrownItemRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.ENDER_FISHING.get(), ThrownItemRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.STONE_BOLT.get(), ThrownItemRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.LIGHTNING_BOLT.get(), ThrownItemRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.MAGIC_MISSILE.get(), ThrownItemRenderer::new);
    EntityRendererRegistry.register(EntityRegistry.CONVEYOR_ITEM.get(), ConveyorItemRenderer::new);
  }

  private static void registerMenuScreens() {
    MenuScreens.register(MenuTypeRegistry.STORAGE_BAG.get(), ScreenStorageBag::new);
    MenuScreens.register(MenuTypeRegistry.CRAFTING_BAG.get(), CraftingBagScreen::new);
    MenuScreens.register(MenuTypeRegistry.ENDER_BOOK.get(), EnderBookScreen::new);
    MenuScreens.register(MenuTypeRegistry.INVENTORY_CAKE.get(), com.lothrazar.cyclic.item.food.inventorycake.ScreenCake::new);
    MenuScreens.register(MenuTypeRegistry.CRAFTING_STICK.get(), CraftingStickScreen::new);
    MenuScreens.register(MenuTypeRegistry.FILTER_DATA.get(), ScreenFilterCard::new);
    MenuScreens.register(MenuTypeRegistry.DROPPER.get(), ScreenDropper::new);
    MenuScreens.register(MenuTypeRegistry.FISHER.get(), ScreenFisher::new);
    MenuScreens.register(MenuTypeRegistry.DETECTOR_ITEM.get(), ScreenDetectorItem::new);
    MenuScreens.register(MenuTypeRegistry.GENERATOR_DROPS.get(), ScreenGeneratorDrops::new);
    MenuScreens.register(MenuTypeRegistry.BREAKER.get(), ScreenBreaker::new);
    MenuScreens.register(MenuTypeRegistry.GENERATOR_FOOD.get(), ScreenGeneratorFood::new);
    MenuScreens.register(MenuTypeRegistry.SOLIDIFIER.get(), ScreenSolidifier::new);
    MenuScreens.register(MenuTypeRegistry.HARVESTER.get(), ScreenHarvester::new);
    MenuScreens.register(MenuTypeRegistry.DETECTOR_ENTITY.get(), ScreenDetector::new);
    MenuScreens.register(MenuTypeRegistry.STRUCTURE.get(), ScreenStructure::new);
    MenuScreens.register(MenuTypeRegistry.CRATE_MINI.get(), ScreenCrateMini::new);
    MenuScreens.register(MenuTypeRegistry.COLLECTOR_FLUID.get(), ScreenFluidCollect::new);
    MenuScreens.register(MenuTypeRegistry.CRUSHER.get(), ScreenCrusher::new);
    MenuScreens.register(MenuTypeRegistry.PLACER.get(), ScreenPlacer::new);
    MenuScreens.register(MenuTypeRegistry.MELTER.get(), ScreenMelter::new);
    MenuScreens.register(MenuTypeRegistry.ANVIL_VOID.get(), ScreenAnvilVoid::new);
    MenuScreens.register(MenuTypeRegistry.TELEPORT.get(), ScreenTeleport::new);
    MenuScreens.register(MenuTypeRegistry.USER.get(), ScreenUser::new);
    MenuScreens.register(MenuTypeRegistry.EXPERIENCE_PYLON.get(), ScreenExpPylon::new);
    MenuScreens.register(MenuTypeRegistry.UNCRAFTER.get(), ScreenUncraft::new);
    MenuScreens.register(MenuTypeRegistry.GENERATOR_FLUID.get(), ScreenGeneratorFluid::new);
    MenuScreens.register(MenuTypeRegistry.DISENCHANTER.get(), ScreenDisenchant::new);
    MenuScreens.register(MenuTypeRegistry.LASER.get(), ScreenLaser::new);
    MenuScreens.register(MenuTypeRegistry.GENERATOR_FUEL.get(), ScreenGeneratorFuel::new);
    MenuScreens.register(MenuTypeRegistry.CRATE.get(), ScreenCrate::new);
    MenuScreens.register(MenuTypeRegistry.WORKBENCH.get(), ScreenWorkbench::new);
    MenuScreens.register(MenuTypeRegistry.SOUND_RECORDER.get(), ScreenSoundRecorder::new);
    MenuScreens.register(MenuTypeRegistry.FLUID_PIPE.get(), ScreenCableFluid::new);
    MenuScreens.register(MenuTypeRegistry.ITEM_PIPE.get(), ScreenCableItem::new);
    MenuScreens.register(MenuTypeRegistry.WIRELESS_ENERGY.get(), ScreenWirelessEnergy::new);
    MenuScreens.register(MenuTypeRegistry.WIRELESS_TRANSMITTER.get(), ScreenTransmit::new);
    MenuScreens.register(MenuTypeRegistry.WIRELESS_FLUID.get(), ScreenWirelessFluid::new);
    MenuScreens.register(MenuTypeRegistry.WIRELESS_ITEM.get(), ScreenWirelessItem::new);
    MenuScreens.register(MenuTypeRegistry.SCREEN.get(), ScreenScreentext::new);
    MenuScreens.register(MenuTypeRegistry.PACKAGER.get(), ScreenPackager::new);
    MenuScreens.register(MenuTypeRegistry.FORESTER.get(), ScreenForester::new);
    MenuScreens.register(MenuTypeRegistry.FAN.get(), ScreenFan::new);
    MenuScreens.register(MenuTypeRegistry.ANVIL_MAGMA.get(), ScreenAnvilMagma::new);
    MenuScreens.register(MenuTypeRegistry.CRAFTER.get(), ScreenCrafter::new);
    MenuScreens.register(MenuTypeRegistry.BATTERY.get(), ScreenBattery::new);
    MenuScreens.register(MenuTypeRegistry.COLLECTOR.get(), ScreenItemCollector::new);
    MenuScreens.register(MenuTypeRegistry.BEACON.get(), ScreenPotion::new);
    MenuScreens.register(MenuTypeRegistry.ANVIL.get(), ScreenAnvil::new);
    MenuScreens.register(MenuTypeRegistry.PEAT_FARM.get(), ScreenPeatFarm::new);
    MenuScreens.register(MenuTypeRegistry.PLACER_FLUID.get(), ScreenPlacerFluid::new);
    MenuScreens.register(MenuTypeRegistry.BATTERY_CLAY.get(), ScreenClayBattery::new);
    MenuScreens.register(MenuTypeRegistry.CLOCK.get(), ScreenClock::new);
    MenuScreens.register(MenuTypeRegistry.GENERATOR_SOLAR.get(), ScreenGeneratorSolar::new);
    MenuScreens.register(MenuTypeRegistry.SOUND_PLAYER.get(), ScreenSoundPlayer::new);
    MenuScreens.register(MenuTypeRegistry.COMPUTER_SHAPE.get(), ScreenShapedata::new);
    MenuScreens.register(MenuTypeRegistry.MINER.get(), ScreenMiner::new);
    MenuScreens.register(MenuTypeRegistry.LUNCHBOX.get(), ScreenLunchbox::new);
  }

  // the | 0xFF000000 is to force max alpha
  private static void registerFluidModels() {
    registerFluidModel(FluidXpJuiceHolder.FLUID_STILL, FluidXpJuiceHolder.FLUID_FLOW, FluidXpJuiceHolder.COLOR, FluidXpJuiceHolder.STILL, FluidXpJuiceHolder.FLOWING);
    registerFluidModel(FluidMagmaHolder.FLUID_STILL, FluidMagmaHolder.FLUID_FLOW, FluidMagmaHolder.COLOR, FluidMagmaHolder.STILL, FluidMagmaHolder.FLOWING);
    registerFluidModel(FluidSlimeHolder.FLUID_STILL, FluidSlimeHolder.FLUID_FLOW, FluidSlimeHolder.COLOR, FluidSlimeHolder.STILL, FluidSlimeHolder.FLOWING);
    registerFluidModel(FluidWaxHolder.FLUID_STILL, FluidWaxHolder.FLUID_FLOW, FluidWaxHolder.COLOR, FluidWaxHolder.STILL, FluidWaxHolder.FLOWING);
    registerFluidModel(FluidBiomassHolder.FLUID_STILL, FluidBiomassHolder.FLUID_FLOW, FluidBiomassHolder.COLOR, FluidBiomassHolder.STILL, FluidBiomassHolder.FLOWING);
    registerFluidModel(FluidHoneyHolder.FLUID_STILL, FluidHoneyHolder.FLUID_FLOW, FluidHoneyHolder.COLOR, FluidHoneyHolder.STILL, FluidHoneyHolder.FLOWING);
  }

  private static void registerFluidModel(Identifier stillTexture, Identifier flowTexture, int color,
      Supplier<? extends Fluid> stillFluid, Supplier<? extends Fluid> flowingFluid) {
    FluidModel.Unbaked model = new FluidModel.Unbaked(new Material(stillTexture, false), new Material(flowTexture, false), null,
        BlockTintSources.constant(color | 0xFF000000));
    FluidRenderingRegistry.register(stillFluid.get(), flowingFluid.get(), model);
  }

  private static void registerItemModelTypes() {
    SpecialModelRenderers.ID_MAPPER.put(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "shield_wood"), ShieldMaterialSpecialRenderer.WoodUnbaked.MAP_CODEC);
    SpecialModelRenderers.ID_MAPPER.put(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "shield_leather"), ShieldMaterialSpecialRenderer.LeatherUnbaked.MAP_CODEC);
    SpecialModelRenderers.ID_MAPPER.put(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "shield_flint"), ShieldMaterialSpecialRenderer.FlintUnbaked.MAP_CODEC);
    SpecialModelRenderers.ID_MAPPER.put(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "shield_bone"), ShieldMaterialSpecialRenderer.BoneUnbaked.MAP_CODEC);
    SpecialModelRenderers.ID_MAPPER.put(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "shield_obsidian"), ShieldMaterialSpecialRenderer.ObsidianUnbaked.MAP_CODEC);
    ItemTintSources.ID_MAPPER.put(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "lunchbox_overlay"), LunchboxOverlayTintSource.MAP_CODEC);
    ItemTintSources.ID_MAPPER.put(Identifier.fromNamespaceAndPath(ModCyclic.MODID, "storage_bag_body"), StorageBagBodyTintSource.MAP_CODEC);
  }
}
