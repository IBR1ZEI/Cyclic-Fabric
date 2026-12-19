package com.lothrazar.cyclic.test.client;

import java.lang.reflect.Field;
import com.lothrazar.cyclic.registry.ItemRegistry;
import com.lothrazar.library.core.IHasClickToggle;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Clicks a Cyclic charm in the player inventory with real mouse input. A left click must pick it up like any
 * item; a right click toggles it on the server and leaves it in its slot. Guards the mouse button numbers,
 * which changed when the game moved from GLFW to SDL.
 */
@SuppressWarnings("UnstableApiUsage")
public class MouseButtonsClientGameTest implements FabricClientGameTest {

  /** First slot of the main inventory, above the hotbar. */
  private static final int INVENTORY_SLOT = 9;
  private static final int DOUBLE_CLICK_GAP_TICKS = 10;

  @Override
  public void runTest(ClientGameTestContext context) {
    if (ClientTestFilter.skip(this)) {
      return;
    }
    try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
      singleplayer.getServer().runCommand("gamemode survival @a");
      singleplayer.getServer().runOnServer(server -> player(server).getInventory()
          .setItem(INVENTORY_SLOT, new ItemStack(ItemRegistry.CHARM_ANTIPOTION.get())));
      singleplayer.getConnection().waitForClientboundPackets();
      context.runOnClient(mc -> mc.gui.setScreen(new InventoryScreen(mc.player)));
      context.waitForScreen(InventoryScreen.class);
      context.waitTicks(2);
      double[] target = context.computeOnClient(mc -> {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) mc.gui.screen();
        for (Slot slot : screen.getMenu().slots) {
          if (slot.container == mc.player.getInventory() && slot.getContainerSlot() == INVENTORY_SLOT) {
            Window window = mc.getWindow();
            double scaleX = (double) window.getScreenWidth() / window.getGuiScaledWidth();
            double scaleY = (double) window.getScreenHeight() / window.getGuiScaledHeight();
            double x = (intField(screen, "leftPos") + slot.x + 8) * scaleX;
            double y = (intField(screen, "topPos") + slot.y + 8) * scaleY;
            return new double[] {x, y, slot.index};
          }
        }
        throw new AssertionError("no menu slot for inventory slot " + INVENTORY_SLOT);
      });
      int menuSlot = (int) target[2];
      context.getInput().setCursorPos(target[0], target[1]);
      context.waitTicks(1);
      int hovered = context.computeOnClient(mc -> {
        SlotWidget widget = ((AbstractContainerScreen<?>) mc.gui.screen()).getHoveredSlot();
        return widget == null ? -1 : widget.slot().index;
      });
      assertTrue(hovered == menuSlot, "cursor is over slot " + hovered + ", expected " + menuSlot);

      // left click picks the charm up, a second one puts it back
      context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
      context.waitTicks(2);
      boolean carried = context.computeOnClient(mc -> mc.player.containerMenu.getCarried().is(ItemRegistry.CHARM_ANTIPOTION.get()));
      assertTrue(carried, "left click did not pick up the charm");
      // past the 250 ms double click window, which would gather the item back into the cursor
      context.waitTicks(DOUBLE_CLICK_GAP_TICKS);
      context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
      context.waitTicks(2);
      boolean placed = context.computeOnClient(mc -> mc.player.containerMenu.getCarried().isEmpty()
          && mc.player.getInventory().getItem(INVENTORY_SLOT).is(ItemRegistry.CHARM_ANTIPOTION.get()));
      assertTrue(placed, "second left click did not put the charm back");

      // right click toggles it on the server and does not pick it up
      context.waitTicks(DOUBLE_CLICK_GAP_TICKS);
      context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
      context.waitTicks(2);
      singleplayer.getConnection().waitForServerboundPackets();
      boolean emptyHand = context.computeOnClient(mc -> mc.player.containerMenu.getCarried().isEmpty());
      assertTrue(emptyHand, "right click picked the charm up instead of toggling it");
      boolean on = singleplayer.getServer().computeOnServer(server -> {
        ItemStack stack = player(server).getInventory().getItem(INVENTORY_SLOT);
        return ((IHasClickToggle) stack.getItem()).isOn(stack);
      });
      assertTrue(!on, "right click did not toggle the charm off");

      context.runOnClient(mc -> mc.player.closeContainer());
      context.waitForScreen(null);
    }
  }

  private static int intField(AbstractContainerScreen<?> screen, String name) {
    try {
      Field field = AbstractContainerScreen.class.getDeclaredField(name);
      field.setAccessible(true);
      return field.getInt(screen);
    }
    catch (ReflectiveOperationException e) {
      throw new AssertionError("cannot read " + name, e);
    }
  }

  private static void assertTrue(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }

  private static ServerPlayer player(MinecraftServer server) {
    return server.getPlayerList().getPlayers().getFirst();
  }
}
