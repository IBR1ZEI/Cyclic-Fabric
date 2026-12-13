package com.lothrazar.cyclic.lib.menu;

import java.util.function.Consumer;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class MenuHelper {

  /** for menu types created with IMenuTypeExtension that need no extra data */
  public static void openMenu(Player player, MenuProvider provider) {
    openMenu(player, provider, buf -> {
    });
  }

  public static void openMenu(Player player, MenuProvider provider, BlockPos pos) {
    openMenu(player, provider, buf -> buf.writeBlockPos(pos));
  }

  public static void openMenu(Player player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extraData) {
    if (!(player instanceof ServerPlayer sp)) {
      return;
    }
    RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), sp.registryAccess());
    extraData.accept(buf);
    byte[] bytes = new byte[buf.readableBytes()];
    buf.readBytes(bytes);
    buf.release();
    sp.openMenu(new ExtendedMenuProvider<byte[]>() {

      @Override
      public byte[] getScreenOpeningData(ServerPlayer p) {
        return bytes;
      }

      @Override
      public Component getDisplayName() {
        return provider.getDisplayName();
      }

      @Override
      public AbstractContainerMenu createMenu(int id, Inventory inv, Player pl) {
        return provider.createMenu(id, inv, pl);
      }
    });
  }
}
