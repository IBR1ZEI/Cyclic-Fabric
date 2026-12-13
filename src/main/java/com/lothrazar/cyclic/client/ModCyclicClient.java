package com.lothrazar.cyclic.client;

import com.lothrazar.cyclic.block.soundmuff.SoundmufflerBlockClient;
import com.lothrazar.cyclic.block.soundrecord.BlockSoundRecorderClient;
import com.lothrazar.cyclic.event.ClientInputEventHandler;
import com.lothrazar.cyclic.lib.client.ClientEventHooks;
import com.lothrazar.cyclic.lib.client.ClientNetworkSetup;
import com.lothrazar.cyclic.lib.event.NeoForge;
import com.lothrazar.cyclic.registry.ClientRegistryCyclic;
import com.lothrazar.cyclic.render.OutlineRenderer;
import net.fabricmc.api.ClientModInitializer;

public class ModCyclicClient implements ClientModInitializer {

  @Override
  public void onInitializeClient() {
    ClientNetworkSetup.registerClientReceivers();
    ClientEventHooks.init();
    ClientRegistryCyclic.init();
    com.lothrazar.cyclic.compat.jei.ClientRecipeCache.init();
    NeoForge.EVENT_BUS.register(new ClientInputEventHandler());
    NeoForge.EVENT_BUS.register(new OutlineRenderer());
    NeoForge.EVENT_BUS.register(SoundmufflerBlockClient.class);
    NeoForge.EVENT_BUS.register(BlockSoundRecorderClient.class);
  }
}
