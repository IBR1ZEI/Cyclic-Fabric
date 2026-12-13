package com.lothrazar.cyclic.lib.fluids;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Rarity;

/**
 * Fluid attributes (registered in {@code FluidRegistry}, exposed through Fabric's FluidVariantAttributes).
 */
public class FluidType {

  public static final int BUCKET_VOLUME = 1000;
  private final Properties properties;
  private String descriptionId = "block.minecraft.water";

  public FluidType(Properties properties) {
    this.properties = properties;
  }

  public Properties getProperties() {
    return properties;
  }

  public int getDensity() {
    return properties.density;
  }

  public int getViscosity() {
    return properties.viscosity;
  }

  public int getTemperature() {
    return properties.temperature;
  }

  public int getLightLevel() {
    return properties.lightLevel;
  }

  public boolean canConvertToSource() {
    return properties.canConvertToSource;
  }

  public SoundEvent getSound(SoundActions action) {
    return properties.sounds.get(action);
  }

  public Rarity getRarity() {
    return properties.rarity;
  }

  public String getDescriptionId() {
    return descriptionId;
  }

  public void setDescriptionId(String descriptionId) {
    this.descriptionId = descriptionId;
  }

  public static class Properties {

    int density = 1000;
    int viscosity = 1000;
    int temperature = 300;
    int lightLevel = 0;
    boolean canConvertToSource = false;
    boolean canExtinguish = false;
    boolean canSwim = true;
    boolean canDrown = true;
    boolean canHydrate = false;
    boolean supportsBoating = false;
    double motionScale = 0.014D;
    float fallDistanceModifier = 0.5F;
    Rarity rarity = Rarity.COMMON;
    final Map<SoundActions, SoundEvent> sounds = new EnumMap<>(SoundActions.class);
    String descriptionId;

    public static Properties create() {
      return new Properties();
    }

    public Properties density(int v) {
      density = v;
      return this;
    }

    public Properties viscosity(int v) {
      viscosity = v;
      return this;
    }

    public Properties temperature(int v) {
      temperature = v;
      return this;
    }

    public Properties lightLevel(int v) {
      lightLevel = v;
      return this;
    }

    public Properties canConvertToSource(boolean v) {
      canConvertToSource = v;
      return this;
    }

    public Properties canExtinguish(boolean v) {
      canExtinguish = v;
      return this;
    }

    public Properties canSwim(boolean v) {
      canSwim = v;
      return this;
    }

    public Properties canDrown(boolean v) {
      canDrown = v;
      return this;
    }

    public Properties canHydrate(boolean v) {
      canHydrate = v;
      return this;
    }

    public Properties supportsBoating(boolean v) {
      supportsBoating = v;
      return this;
    }

    public Properties canPushEntity(boolean v) {
      return this;
    }

    public Properties pathType(Object v) {
      return this;
    }

    public Properties adjacentPathType(Object v) {
      return this;
    }

    public Properties motionScale(double v) {
      motionScale = v;
      return this;
    }

    public Properties fallDistanceModifier(float v) {
      fallDistanceModifier = v;
      return this;
    }

    public Properties rarity(Rarity v) {
      rarity = v;
      return this;
    }

    public Properties sound(SoundActions action, SoundEvent sound) {
      sounds.put(action, sound);
      return this;
    }

    public Properties descriptionId(String id) {
      descriptionId = id;
      return this;
    }
  }
}
