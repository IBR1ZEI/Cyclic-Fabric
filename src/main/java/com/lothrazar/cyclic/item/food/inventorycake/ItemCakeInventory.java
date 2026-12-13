package com.lothrazar.cyclic.item.food.inventorycake;

import net.minecraft.world.item.Rarity;
import com.lothrazar.cyclic.capabilities.player.PlayerCyclicAttachment;
import com.lothrazar.cyclic.item.ItemBaseCyclic;
import com.lothrazar.cyclic.registry.AttachmentRegistry;
import com.lothrazar.library.util.ChatUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemCakeInventory extends ItemBaseCyclic {

  public ItemCakeInventory(Properties properties) {
    super(properties.rarity(Rarity.UNCOMMON));
  }

  @Override
  public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
    if (!worldIn.isClientSide() && playerIn.isCrouching()) {
      com.lothrazar.cyclic.lib.menu.MenuHelper.openMenu(playerIn, new ContainerProviderCake());
    }
    return super.use(worldIn, playerIn, handIn);
  }

  @Override
  public ItemStack finishUsingItem(ItemStack stack, Level worldIn, LivingEntity entityLiving) {
    if (entityLiving instanceof Player player && !worldIn.isClientSide()) {
      PlayerCyclicAttachment datFile = player.getAttachedOrCreate(AttachmentRegistry.CYCLIC_PLAYER);
      datFile.storageVisible = !datFile.storageVisible;
      ChatUtil.addServerChatMessage(player, "cyclic.unlocks.extended");
    }
    return super.finishUsingItem(stack, worldIn, entityLiving);
  }

  /** server side of the key bind (PacketKeyBind) */
  public static void onKeyPressed(ServerPlayer sender) {
    PlayerCyclicAttachment datFile = sender.getAttachedOrCreate(AttachmentRegistry.CYCLIC_PLAYER);
    if (datFile.storageVisible) {
      com.lothrazar.cyclic.lib.menu.MenuHelper.openMenu(sender, new ContainerProviderCake());
    }
    else {
      ChatUtil.addServerChatMessage(sender, "cyclic.unlocks.extended.locked");
    }
  }
}
