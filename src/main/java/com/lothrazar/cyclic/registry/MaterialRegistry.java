package com.lothrazar.cyclic.registry;

import com.lothrazar.cyclic.ModCyclic;
import com.lothrazar.cyclic.data.DataTags;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import com.lothrazar.cyclic.lib.config.ModConfigSpec;
import com.lothrazar.cyclic.lib.config.ModConfigSpec.IntValue;

import java.util.Map;

public class MaterialRegistry {

  public static ModConfigSpec.IntValue EMERALD_BOOTS;
  public static ModConfigSpec.IntValue EMERALD_LEG;
  public static ModConfigSpec.IntValue EMERALD_CHEST;
  public static ModConfigSpec.IntValue EMERALD_HELM;
  public static ModConfigSpec.IntValue OBS_BOOTS;
  public static ModConfigSpec.IntValue OBS_LEG;
  public static ModConfigSpec.IntValue OBS_CHEST;
  public static ModConfigSpec.IntValue OBS_HELM;
  public static ModConfigSpec.DoubleValue EMERALD_TOUGH;
  public static ModConfigSpec.DoubleValue EMERALD_DMG;
  public static ModConfigSpec.DoubleValue OBS_TOUGH;
  public static ModConfigSpec.DoubleValue OBS_DMG;

  public static void setup() { // do not delete!!!
    Object a = ArmorMats.EMERALD;
    Object b = ToolMats.EMERALD;
  }

  private static ResourceKey<EquipmentAsset> equipmentAsset(String name) {
    return ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(ModCyclic.MODID, name));
  }

  private static Map<ArmorType, Integer> defense(IntValue boots, IntValue legs, IntValue chest, IntValue helm) {
    return Map.of(ArmorType.BOOTS, boots.get(), ArmorType.LEGGINGS, legs.get(), ArmorType.CHESTPLATE, chest.get(), ArmorType.HELMET, helm.get(), ArmorType.BODY, chest.get());
  }

  public static class ArmorMats {

    // 1.20.1: durability = average of diamond and netherite per slot
    public static final ArmorMaterial EMERALD = new ArmorMaterial(
        (ArmorMaterials.DIAMOND.durability() + ArmorMaterials.NETHERITE.durability()) / 2,
        defense(EMERALD_BOOTS, EMERALD_LEG, EMERALD_CHEST, EMERALD_HELM),
        ArmorMaterials.GOLD.enchantmentValue(),
        SoundRegistry.EQUIP_EMERALD,
        EMERALD_TOUGH.get().floatValue(),
        (ArmorMaterials.DIAMOND.knockbackResistance() + ArmorMaterials.NETHERITE.knockbackResistance()) / 2.0F,
        DataTags.REPAIR_EMERALD,
        equipmentAsset("emerald"));
    // 1.20.1: durability = diamond * 4 per slot
    public static final ArmorMaterial GEMOBSIDIAN = new ArmorMaterial(
        ArmorMaterials.DIAMOND.durability() * 4,
        defense(OBS_BOOTS, OBS_LEG, OBS_CHEST, OBS_HELM),
        ArmorMaterials.GOLD.enchantmentValue() + 3,
        SoundRegistry.EQUIP_EMERALD,
        OBS_TOUGH.get().floatValue(),
        ArmorMaterials.NETHERITE.knockbackResistance(),
        DataTags.REPAIR_GEM_OBSIDIAN,
        equipmentAsset("gem_obsidian"));
    public static final ArmorMaterial GLOWING = new ArmorMaterial(
        ArmorMaterials.IRON.durability(),
        ArmorMaterials.IRON.defense(),
        ArmorMaterials.IRON.enchantmentValue() + 1,
        SoundRegistry.EQUIP_EMERALD,
        ArmorMaterials.IRON.toughness(),
        ArmorMaterials.IRON.knockbackResistance(),
        DataTags.REPAIR_GLOWING,
        equipmentAsset("glowing"));
  }

  public static class ToolMats {
    public static final ToolMaterial NETHERBRICK = new ToolMaterial(
        BlockTags.INCORRECT_FOR_IRON_TOOL, // 1.20.1 harvest level = iron
        (ToolMaterial.IRON.durability() + ToolMaterial.GOLD.durability()) / 2,
        (ToolMaterial.IRON.speed() + ToolMaterial.GOLD.speed()) / 2,
        (ToolMaterial.IRON.attackDamageBonus() + ToolMaterial.GOLD.attackDamageBonus()) / 2,
        ToolMaterial.GOLD.enchantmentValue() + 2,
        DataTags.REPAIR_NETHERBRICK);

    public static final ToolMaterial SANDSTONE = new ToolMaterial(
        BlockTags.INCORRECT_FOR_STONE_TOOL,
        ToolMaterial.STONE.durability() + 20, ToolMaterial.STONE.speed(),
        (ToolMaterial.WOOD.attackDamageBonus() + ToolMaterial.STONE.attackDamageBonus()) / 2,
        ToolMaterial.IRON.enchantmentValue() + 2,
        DataTags.REPAIR_SANDSTONE);

    public static final ToolMaterial COPPER = new ToolMaterial(
        BlockTags.INCORRECT_FOR_IRON_TOOL,
        (ToolMaterial.STONE.durability() + ToolMaterial.IRON.durability()) / 2,
        (ToolMaterial.STONE.speed() + ToolMaterial.IRON.speed()) / 2,
        (ToolMaterial.STONE.attackDamageBonus() + ToolMaterial.IRON.attackDamageBonus()) / 2,
        ToolMaterial.DIAMOND.enchantmentValue() + 2,
        ItemTags.COPPER_TOOL_MATERIALS); // vanilla tag reused: fits exactly

    public static final ToolMaterial AMETHYST = new ToolMaterial(
        BlockTags.INCORRECT_FOR_IRON_TOOL,
        ToolMaterial.IRON.durability() + 5, ToolMaterial.IRON.speed() + 0.2F,
        ToolMaterial.IRON.attackDamageBonus() + 0.1F, ToolMaterial.GOLD.enchantmentValue() * 2,
        DataTags.REPAIR_AMETHYST);

    public static final ToolMaterial EMERALD = new ToolMaterial(
        BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
        ToolMaterial.DIAMOND.durability() + ToolMaterial.GOLD.durability(), ToolMaterial.DIAMOND.speed() * 2,
        EMERALD_DMG.get().floatValue(),
        ToolMaterial.GOLD.enchantmentValue() + 1,
        DataTags.REPAIR_EMERALD);

    public static final ToolMaterial GEMOBSIDIAN = new ToolMaterial(
        BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
        ToolMaterial.DIAMOND.durability() * 4, ToolMaterial.DIAMOND.speed() * 4,
        OBS_DMG.get().floatValue(),
        ToolMaterial.GOLD.enchantmentValue() + 1,
        DataTags.REPAIR_GEM_OBSIDIAN);
  }
}
