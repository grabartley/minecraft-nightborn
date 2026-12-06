package com.grahambartley.nightborn.guild;

import com.mojang.serialization.DynamicOps;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

public final class KitBelt {

  static final String HOLY_WATER_KEY = "BeltHolyWater";
  static final String BOLTS_KEY = "BeltBolts";
  static final String LOADED_KEY = "BeltHandCrossbowLoaded";
  static final String ROUNDS_KEY = "BeltRounds";
  static final String PISTOL_KEY = "BeltPistol";
  static final String RARE_KEY = "BeltRare";
  static final String RARE_ITEM_KEY = "BeltRareItem";

  private int holyWater;
  private int bolts;
  private boolean loaded;
  private int rounds;
  private boolean pistolCarried;
  private int rare = KitRare.NONE;
  private int kitRares;
  private String rareItem = "";
  private ItemStack pistol = ItemStack.EMPTY;

  public void fill(final HunterKit kit, final float pistolRoll) {
    fill(kit, pistolRoll, 1.0F);
  }

  public void fill(final HunterKit kit, final float pistolRoll, final float rareRoll) {
    rare = KitRare.pick(kit.rareWeapons(), rareRoll);
    remember(kit);
    holyWater = kit.holyWater();
    bolts = kit.pouch() ? kit.bolts() : 0;
    loaded = false;
    if (kit.handCrossbow().isPresent()) {
      load();
    }
    pistolCarried = kit.pistol().filter(carried -> carried.carried(pistolRoll)).isPresent();
    rounds = pistolCarried ? kit.pistol().orElseThrow().rounds() : 0;
    pistol = ItemStack.EMPTY;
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

  public int rounds() {
    return rounds;
  }

  public int rare() {
    return rare;
  }

  public boolean carriesPistol() {
    return pistolCarried;
  }

  public ItemStack pistol() {
    return pistol;
  }

  public void holdPistol(final ItemStack held) {
    pistol = held;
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

  public boolean takeRound() {
    if (rounds <= 0) {
      return false;
    }
    rounds--;
    return true;
  }

  static int rare(final int saved, final HunterKit kit) {
    return saved >= 0 && saved < kit.rareWeapons().size() ? saved : KitRare.NONE;
  }

  static int rare(final String saved, final HunterKit kit) {
    for (int index = 0; index < kit.rareWeapons().size(); index++) {
      if (kit.rareWeapons().get(index).item().toString().equals(saved)) {
        return index;
      }
    }
    return KitRare.NONE;
  }

  private void remember(final HunterKit kit) {
    kitRares = kit.rareWeapons().size();
    rareItem = rare >= 0 && rare < kitRares ? kit.rareWeapons().get(rare).item().toString() : "";
  }

  public void write(final NbtCompound nbt, final DynamicOps<NbtElement> ops) {
    nbt.putInt(HOLY_WATER_KEY, holyWater);
    nbt.putInt(BOLTS_KEY, bolts);
    nbt.putBoolean(LOADED_KEY, loaded);
    nbt.putInt(ROUNDS_KEY, rounds);
    if (rare >= 0 && rare < kitRares) {
      nbt.putString(RARE_ITEM_KEY, rareItem);
    }
    if (pistolCarried) {
      ItemStack.OPTIONAL_CODEC
          .encodeStart(ops, pistol)
          .ifSuccess(saved -> nbt.put(PISTOL_KEY, saved));
    }
  }

  public void read(final NbtCompound nbt, final HunterKit kit, final DynamicOps<NbtElement> ops) {
    if (nbt.contains(HOLY_WATER_KEY) && nbt.contains(BOLTS_KEY)) {
      holyWater = Math.min(nbt.getInt(HOLY_WATER_KEY), kit.holyWater());
      bolts = Math.min(nbt.getInt(BOLTS_KEY), kit.pouch() ? kit.bolts() : 0);
      loaded = nbt.getBoolean(LOADED_KEY) && kit.handCrossbow().isPresent();
      pistolCarried = nbt.contains(PISTOL_KEY) && kit.pistol().isPresent();
      rare =
          nbt.contains(RARE_ITEM_KEY)
              ? KitBelt.rare(nbt.getString(RARE_ITEM_KEY), kit)
              : KitBelt.rare(nbt.getBoolean(RARE_KEY) ? 0 : KitRare.NONE, kit);
      remember(kit);
      rounds =
          pistolCarried ? Math.min(nbt.getInt(ROUNDS_KEY), kit.pistol().orElseThrow().rounds()) : 0;
      pistol =
          pistolCarried
              ? ItemStack.OPTIONAL_CODEC
                  .parse(ops, nbt.get(PISTOL_KEY))
                  .result()
                  .orElse(ItemStack.EMPTY)
              : ItemStack.EMPTY;
    } else {
      fill(kit, 1.0F);
    }
  }
}
