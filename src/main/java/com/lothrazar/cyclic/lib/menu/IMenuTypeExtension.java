package com.lothrazar.cyclic.lib.menu;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/**
 * Menu types whose opening packet carries a free-form buffer (written by {@link MenuHelper#openMenu}).
 */
public class IMenuTypeExtension {

  public static <T extends AbstractContainerMenu> MenuType<T> create(IContainerFactory<T> factory) {
    return new ExtendedMenuType<T, byte[]>((id, inv, bytes) -> {
      RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes), inv.player.registryAccess());
      return factory.create(id, inv, buf);
    }, ByteBufCodecs.BYTE_ARRAY);
  }
}
