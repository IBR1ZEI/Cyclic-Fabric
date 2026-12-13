package com.lothrazar.cyclic.capabilities.player;

import java.util.ArrayList;
import java.util.List;
import com.lothrazar.cyclic.lib.items.ItemStackHandler;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;

/**
 * Per player data, the 1.20.1 CyclicFile (player file system) stored as a Fabric data attachment.
 */
public class PlayerCyclicAttachment {

  /** first 27 slots are the inventory cake storage, remaining unused (same as 1.20.1) */
  public static final int INVENTORY_SIZE = 5 * 9;
  public static final MapCodec<PlayerCyclicAttachment> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
      Codec.BOOL.optionalFieldOf("stepHeight", false).forGetter(a -> a.stepHeight),
      Codec.BOOL.optionalFieldOf("stepHeightForceOff", false).forGetter(a -> a.stepHeightForceOff),
      Codec.STRING.listOf().optionalFieldOf("todoTasks", List.of()).forGetter(a -> a.todoTasks),
      Codec.BOOL.optionalFieldOf("storageVisible", false).forGetter(a -> a.storageVisible),
      ItemStack.OPTIONAL_CODEC.listOf().optionalFieldOf("inv", List.of()).forGetter(PlayerCyclicAttachment::inventoryList)
  ).apply(inst, PlayerCyclicAttachment::new));

  public boolean stepHeight;
  public boolean stepHeightForceOff;
  public List<String> todoTasks;
  public boolean storageVisible;
  public final ItemStackHandler inventory = new ItemStackHandler(INVENTORY_SIZE);

  public PlayerCyclicAttachment() {
    this(false, false, List.of(), false, List.of());
  }

  public PlayerCyclicAttachment(boolean stepHeight, boolean stepHeightForceOff, List<String> todoTasks, boolean storageVisible, List<ItemStack> inv) {
    this.stepHeight = stepHeight;
    this.stepHeightForceOff = stepHeightForceOff;
    this.todoTasks = new ArrayList<>(todoTasks);
    this.storageVisible = storageVisible;
    for (int i = 0; i < inv.size() && i < INVENTORY_SIZE; i++) {
      inventory.setStackInSlot(i, inv.get(i));
    }
  }

  private List<ItemStack> inventoryList() {
    List<ItemStack> list = new ArrayList<>(INVENTORY_SIZE);
    for (int i = 0; i < INVENTORY_SIZE; i++) {
      list.add(inventory.getStackInSlot(i));
    }
    return list;
  }

  public void toggleStepHeight() {
    this.stepHeight = !this.stepHeight;
    if (!this.stepHeight) {
      this.stepHeightForceOff = true;
    }
  }
}
