package com.lothrazar.library;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.lothrazar.library.cap.player.PlayerCapProvider;
import com.lothrazar.library.events.FlibBlockEvents;
import com.lothrazar.library.mod.CommandModule;
import com.lothrazar.library.mod.ConfigModule;
import com.lothrazar.library.mod.DataComponentsFlib;
import com.lothrazar.library.mod.FlibRegistrations;
import com.lothrazar.library.mod.PacketRegistry;

/**
 * Embedded copy of FLib (Future Library), initialised from cyclic's entrypoint.
 */
public class FutureLibMod {

  public static final String MODID = "flib";
  public static final Logger LOGGER = LogManager.getLogger();
  private static boolean initialised;

  public static void init() {
    if (initialised) {
      return;
    }
    initialised = true;
    new ConfigModule();
    new CommandModule();
    new FlibBlockEvents();
    DataComponentsFlib.DATA_COMPONENT_TYPES.register();
    PlayerCapProvider.init();
    FlibRegistrations.register();
    com.lothrazar.library.registry.FlibFuel.init();
    PacketRegistry.onRegisterPayloads();
  }
}
