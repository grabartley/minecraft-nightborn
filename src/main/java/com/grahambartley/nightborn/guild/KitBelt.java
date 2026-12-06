package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.censer.Incense;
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
  static final String INCENSE_KEY = "BeltIncense";
  static final String REFILLS_KEY = "BeltRefills";
  static final int FRESH = -1;

  private int holyWater;
  private int bolts;
  private boolean loaded;
  private int rounds;
  private boolean pistolCarried;
  private boolean rareCarried;
  private int incenseLeft = FRESH;
  private int refills;
  private ItemStack pistol = ItemStack.EMPTY;

  public void fill(final HunterKit kit, final float pistolRoll) {
    fill(kit, pistolRoll, 1.0F);
  }

  public void fill(final HunterKit kit, final float pistolRoll, final float rareRoll) {
    rareCarried = kit.rareMainHand().filter(rare -> rare.carried(rareRoll)).isPresent();
    refills = rareCarried ? kit.rareMainHand().orElseThrow().refills() : 0;
    incenseLeft = FRESH;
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

  public boolean carriesRare() {
    return rareCarried;
  }

  public boolean carriesPistol() {
    return pistolCarried;
  }

  public int refills() {
    return refills;
  }

  public Incense incense(final int full) {
    return incenseLeft == FRESH ? Incense.full(full) : new Incense(incenseLeft, full);
  }

  public boolean burned(final Incense now) {
    incenseLeft = now.left();
    if (now.burning() || refills <= 0) {
      return false;
    }
    refills--;
    incenseLeft = FRESH;
    return true;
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

  public void write(final NbtCompound nbt, final DynamicOps<NbtElement> ops) {
    nbt.putInt(HOLY_WATER_KEY, holyWater);
    nbt.putInt(BOLTS_KEY, bolts);
    nbt.putBoolean(LOADED_KEY, loaded);
    nbt.putInt(ROUNDS_KEY, rounds);
    nbt.putBoolean(RARE_KEY, rareCarried);
    nbt.putInt(INCENSE_KEY, incenseLeft);
    nbt.putInt(REFILLS_KEY, refills);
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
      rareCarried = nbt.getBoolean(RARE_KEY) && kit.rareMainHand().isPresent();
      incenseLeft = nbt.contains(INCENSE_KEY) ? Math.max(FRESH, nbt.getInt(INCENSE_KEY)) : FRESH;
      refills =
          rareCarried
              ? Math.min(nbt.getInt(REFILLS_KEY), kit.rareMainHand().orElseThrow().refills())
              : 0;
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
