package com.lothrazar.cyclic.data;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

public class DataTags {

  public static final TagKey<Fluid> EXPERIENCE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.FLUID, Identifier.parse("c:experience"));
  public static final TagKey<Fluid> HONEY = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.FLUID, Identifier.parse("c:honey"));
  public static final TagKey<Fluid> BIOMASS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.FLUID, Identifier.parse("c:biomass"));
  public static final TagKey<Fluid> MAGMA = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.FLUID, Identifier.parse("c:magma"));
  public static final TagKey<Fluid> SLIME = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.FLUID, Identifier.parse("c:slime"));
  /** fluids entities treat as water (EntityFluidInteractionMixin) */
  public static final TagKey<Fluid> ENTITY_WATER_PHYSICS = TagKey.create(Registries.FLUID, Identifier.parse("cyclic:entity_water_physics"));
  /** fluids entities do not interact with (EntityFluidInteractionMixin) */
  public static final TagKey<Fluid> NO_ENTITY_PHYSICS = TagKey.create(Registries.FLUID, Identifier.parse("cyclic:no_entity_physics"));
  public static final TagKey<Block> WITH_MATTOCK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, Identifier.parse("minecraft:mineable/mattock"));
  public static final TagKey<Block> GLASS_DARK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, Identifier.parse("c:glass/dark"));
  public static final TagKey<Block> PLANTS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, Identifier.parse("c:plants"));
  public static final TagKey<Block> MUSHROOMS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, Identifier.parse("c:mushrooms"));
  public static final TagKey<Block> VINES = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, Identifier.parse("c:vines"));
  public static final TagKey<Block> CACTUS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, Identifier.parse("c:cactus"));
  public static final TagKey<Block> BREAKER_IGNORED = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, Identifier.parse("cyclic:ignored/breaker"));
  public static final TagKey<Block> MINER_IGNORED = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, Identifier.parse("cyclic:ignored/miner"));
  public static final TagKey<Block> CROP_BLOCKS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, Identifier.parse("c:crop_blocks"));
  public static final TagKey<Item> FISHING_RODS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:fishing_rods"));
  public static final TagKey<Item> GLASS_DARKI = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:glass/dark"));
  public static final TagKey<Item> BOOKS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:books"));
  public static final TagKey<Item> ANVIL_IMMUNE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("cyclic:anvil_immune"));
  public static final TagKey<Item> DISENCHANTER_IMMUNE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("cyclic:disenchanter_immune"));
  public static final TagKey<Item> COPPER_ORE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:ores/copper"));
  public static final TagKey<Item> COPPER_INGOTS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:ingots/copper"));
  public static final TagKey<Item> WRENCH = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:tools/wrench"));
  public static final TagKey<Item> IPLANTS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:plants"));
  public static final TagKey<Item> IMUSHROOMS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:mushrooms"));
  public static final TagKey<Item> IVINES = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:vines"));
  public static final TagKey<Item> ICACTUS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("c:cactus"));
  public static final TagKey<Block> EXCAVATE_IGNORED = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, Identifier.parse("cyclic:ignored/excavate"));
  public static final TagKey<EntityType<?>> MAGICNET_BLOCKED = TagKey.create(Registries.ENTITY_TYPE, Identifier.parse("cyclic:magicnet_blocked"));
  // repair item tags for custom ArmorMaterial/ToolMaterial (no vanilla equivalent exists for these materials)
  public static final TagKey<Item> REPAIR_EMERALD = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("cyclic:repair/emerald"));
  public static final TagKey<Item> REPAIR_GEM_OBSIDIAN = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("cyclic:repair/gem_obsidian"));
  public static final TagKey<Item> REPAIR_GLOWING = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("cyclic:repair/glowing"));
  public static final TagKey<Item> REPAIR_NETHERBRICK = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("cyclic:repair/netherbrick"));
  public static final TagKey<Item> REPAIR_SANDSTONE = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("cyclic:repair/sandstone"));
  public static final TagKey<Item> REPAIR_AMETHYST = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.parse("cyclic:repair/amethyst"));

  public static void setup() {
    // do not delete:! this makes the mod get classloaded so the wrapper tags correctly get added to the registry early, before recipe testing
  }
}
