package com.lothrazar.cyclic.lib.client.event.sound;

import com.lothrazar.cyclic.lib.event.Event;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;

public class PlaySoundEvent extends Event {

  private final SoundEngine engine;
  private final SoundInstance originalSound;
  private SoundInstance sound;

  public PlaySoundEvent(SoundEngine engine, SoundInstance sound) {
    this.engine = engine;
    this.originalSound = this.sound = sound;
  }

  public SoundEngine getEngine() {
    return engine;
  }

  public String getName() {
    return originalSound.getIdentifier().getPath();
  }

  public SoundInstance getOriginalSound() {
    return originalSound;
  }

  public SoundInstance getSound() {
    return sound;
  }

  /** null to stop the sound from playing */
  public void setSound(SoundInstance newSound) {
    this.sound = newSound;
  }
}
