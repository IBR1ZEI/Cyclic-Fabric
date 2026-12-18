package com.lothrazar.cyclic.item;

import com.lothrazar.library.util.PlayerUtil;
import com.lothrazar.library.data.BlockPosDim;
import com.lothrazar.library.util.ChatUtil;
import com.lothrazar.library.util.ItemStackUtil;
import com.lothrazar.library.util.LevelWorldUtil;
import com.lothrazar.library.util.TagDataUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import com.lothrazar.cyclic.lib.config.ModConfigSpec;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;

import java.util.ArrayList;
import java.util.List;

public class OreProspector extends ItemBaseCyclic {

  private static final int CD = 10;
  private static final String ORESIZE = "oresize";
  private static final String NBT_DIM = "dim";
  public static ModConfigSpec.IntValue RANGE;
  public static ModConfigSpec.IntValue HEIGHT;

  public OreProspector(Properties properties) {
    super(properties);
  }

  @Override
  public InteractionResult use(Level worldIn, Player player, InteractionHand handIn) {
    ItemStack itemstack = player.getItemInHand(handIn);
    if (player.isCrouching()) {
      ItemStackUtil.deleteTag(itemstack);
      PlayerUtil.swing(player, handIn);
    }
    return InteractionResult.FAIL;
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    Player player = context.getPlayer();
    if (player == null) {
      return InteractionResult.PASS;
    }
    InteractionHand hand = context.getHand();
    ItemStack held = player.getItemInHand(hand);
    if (player.getCooldowns().isOnCooldown(held)) {
      return InteractionResult.PASS;
    }
    Level world = context.getLevel();
    if (world.isClientSide()) {
      // the server does the search, then syncs the found positions, the cooldown and the damage back
      return InteractionResult.SUCCESS;
    }
    player.getCooldowns().addCooldown(held, CD);
    //first delete old pos
    ItemStackUtil.deleteTag(held);
    int depth = RANGE.get();
    List<BlockPos> ores = new ArrayList<>();
    for (BlockPos p : searchArea(context.getClickedPos(), context.getClickedFace().getOpposite(), depth, HEIGHT.get())) {
      if (world.isLoaded(p) && world.getBlockState(p).is(ConventionalBlockTags.ORES)) {
        ores.add(p);
      }
    }
    CustomData customData = held.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
    CompoundTag heldTag = customData.copyTag();
    heldTag.putString(NBT_DIM, LevelWorldUtil.dimensionToString(player.level()));
    int i = 0;
    for (BlockPos p : ores) {
      CompoundTag tag = new CompoundTag();
      TagDataUtil.putBlockPos(tag, p);
      heldTag.put("tag" + i, tag);
      i++;
    }
    heldTag.putInt(ORESIZE, i);
    held.set(DataComponents.CUSTOM_DATA, CustomData.of(heldTag));
    PlayerUtil.swing(player, hand);
    ItemStackUtil.damageItem(player, held);
    if (i > 0) {
      ChatUtil.sendStatusMessage(player, Component.translatable("tool_prospector.found").append(String.valueOf(i)));
    }
    else {
      ChatUtil.sendStatusMessage(player, Component.translatable("tool_prospector.none").append(String.valueOf(depth)));
    }
    return InteractionResult.SUCCESS;
  }

  /**
   * Box that starts at the clicked block and goes {@code depth} blocks further in the direction {@code into}
   * (away from the face the player clicked), {@code radius} blocks to each side of that line.
   * Click the top of the ground: a shaft going down. Click a wall: a tunnel going into the wall.
   */
  private static List<BlockPos> searchArea(BlockPos start, Direction into, int depth, int radius) {
    List<BlockPos> area = new ArrayList<>();
    Direction.Axis axis = into.getAxis();
    for (int d = 0; d <= depth; d++) {
      BlockPos center = start.relative(into, d);
      for (int a = -radius; a <= radius; a++) {
        for (int b = -radius; b <= radius; b++) {
          area.add(switch (axis) {
            case X -> center.offset(0, a, b);
            case Y -> center.offset(a, 0, b);
            case Z -> center.offset(a, b, 0);
          });
        }
      }
    }
    return area;
  }

  public static ItemStack getIfHeld(Player player) {
    ItemStack heldItem = player.getMainHandItem();
    if (heldItem.getItem() instanceof OreProspector) {
      return heldItem;
    }
    heldItem = player.getOffhandItem();
    if (heldItem.getItem() instanceof OreProspector) {
      return heldItem;
    }
    return ItemStack.EMPTY;
  }

  public static ArrayList<BlockPosDim> getPosition(ItemStack item) {
    ArrayList<BlockPosDim> list = new ArrayList<BlockPosDim>();
    CustomData customData = item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
    CompoundTag tag = customData.copyTag();
    if (!tag.contains(ORESIZE)) {
      return list;
    }
    int size = tag.getIntOr(ORESIZE, 0);
    String dim = tag.getStringOr(NBT_DIM, "");
    for (int i = 0; i < size; i++) {
      BlockPos pos = TagDataUtil.getBlockPos(tag.getCompoundOrEmpty("tag" + i));
      list.add(new BlockPosDim(pos, dim, tag));
    }
    //    this.read  
    return list;
  }
}
