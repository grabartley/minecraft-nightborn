package com.grahambartley.nightborn.guild;

import net.minecraft.nbt.NbtCompound;

public final class KitBelt {

  static final String HOLY_WATER_KEY = "BeltHolyWater";
  static final String BOLTS_KEY = "BeltBolts";
  static final String LOADED_KEY = "BeltHandCrossbowLoaded";

  private int holyWater;
  private int bolts;
  private boolean loaded;

  public void fill(final HunterKit kit) {
    holyWater = kit.holyWater();
    bolts = kit.pouch() ? kit.bolts() : 0;
    loaded = false;
    if (kit.handCrossbow().isPresent()) {
      load();
    }
  }

  public boolean loaded() {
    return loaded;
  }

  public boolean load() {
    if (loaded || !takeBolt()) {
      return false;
    }
    loaded = true;
    return true;
  }

  public void unload() {
    loaded = false;
  }

  public int holyWater() {
    return holyWater;
  }

  public int bolts() {
    return bolts;
  }

  public boolean takeHolyWater() {
    if (holyWater <= 0) {
      return false;
    }
    holyWater--;
    return true;
  }

  public boolean takeBolt() {
    if (bolts <= 0) {
      return false;
    }
    bolts--;
    return true;
  }

  public void write(final NbtCompound nbt) {
    nbt.putInt(HOLY_WATER_KEY, holyWater);
    nbt.putInt(BOLTS_KEY, bolts);
    nbt.putBoolean(LOADED_KEY, loaded);
  }

  public void read(final NbtCompound nbt, final HunterKit kit) {
    if (nbt.contains(HOLY_WATER_KEY) && nbt.contains(BOLTS_KEY)) {
      holyWater = Math.min(nbt.getInt(HOLY_WATER_KEY), kit.holyWater());
      bolts = Math.min(nbt.getInt(BOLTS_KEY), kit.pouch() ? kit.bolts() : 0);
      loaded = nbt.getBoolean(LOADED_KEY) && kit.handCrossbow().isPresent();
    } else {
      fill(kit);
    }
  }
}
