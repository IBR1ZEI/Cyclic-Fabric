package com.lothrazar.library.events;

import com.lothrazar.cyclic.lib.event.NeoForge;

public abstract class EventFlib {

  /**
   * Create this in your mods constructor or any time after that. Instance does not need to be stored
   */
  public EventFlib() {
    /**
     * NOT loaded by default load this into your event bus to pull in
     *
     *
     * Import @MinecraftForge and run
     * 
     * MinecraftForge.EVENT_BUS.register(new CapabilityEvents());
     * 
     * inside of the event @FMLCommonSetupEvent
     */
    NeoForge.EVENT_BUS.register(this);
  }
}
