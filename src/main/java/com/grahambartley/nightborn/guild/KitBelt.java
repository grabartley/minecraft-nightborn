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
  static final String GUN_KEY = "BeltPistol";
  static final String MUSKETOON_KEY = "BeltMusketoon";
  static final String RARE_KEY = "BeltRare";
  static final String RARE_ITEM_KEY = "BeltRareItem";
  static final String INCENSE_KEY = "BeltIncense";
  static final String REFILLS_KEY = "BeltRefills";
  static final int FRESH = -1;

  private int holyWater;
  private int bolts;
  private boolean loaded;
  private int rounds;
  private boolean pistolCarried;
  private boolean musketoonCarried;
  private int rare = KitRare.NONE;
  private String rareItem = "";
  private int incenseLeft = FRESH;
  private int refills;
  private ItemStack gun = ItemStack.EMPTY;

  public void fill(final HunterKit kit, final float pistolRoll) {
    fill(kit, pistolRoll, 1.0F, 1.0F);
  }

  public void fill(
      final HunterKit kit,
      final float pistolRoll,
      final float rareRoll,
      final float musketoonRoll) {
    rare = KitRare.pick(kit.rareWeapons(), rareRoll);
    remember(kit);
    refills = refillsOf(kit);
    incenseLeft = FRESH;
    holyWater = kit.holyWater();
    bolts = kit.pouch() ? kit.bolts() : 0;
    loaded = false;
    if (kit.handCrossbow().isPresent()) {
      load();
    }
    musketoonCarried =
        kit.musketoon().filter(carried -> carried.carried(musketoonRoll)).isPresent();
    pistolCarried =
        !musketoonCarried
            && kit.pistol().filter(carried -> carried.carried(pistolRoll)).isPresent();
    rounds = carriesGun() ? kit.gun(musketoonCarried).orElseThrow().rounds() : 0;
    gun = ItemStack.EMPTY;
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

  public boolean carriesMusketoon() {
    return musketoonCarried;
  }

  public boolean carriesGun() {
    return pistolCarried || musketoonCarried;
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

  public ItemStack gun() {
    return gun;
  }

  public void holdGun(final ItemStack held) {
    gun = held;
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

  static int legacyRare(final int saved, final HunterKit kit) {
    return saved >= 0 && saved < kit.rareWeapons().size() ? saved : KitRare.NONE;
  }

  static int rareByItem(final String saved, final HunterKit kit) {
    for (int index = 0; index < kit.rareWeapons().size(); index++) {
      if (kit.rareWeapons().get(index).item().toString().equals(saved)) {
        return index;
      }
    }
    return KitRare.NONE;
  }

  private int refillsOf(final HunterKit kit) {
    return rare >= 0 && rare < kit.rareWeapons().size() ? kit.rareWeapons().get(rare).refills() : 0;
  }

  private void remember(final HunterKit kit) {
    rareItem =
        rare >= 0 && rare < kit.rareWeapons().size()
            ? kit.rareWeapons().get(rare).item().toString()
            : "";
  }

  public void write(final NbtCompound nbt, final DynamicOps<NbtElement> ops) {
    nbt.putInt(HOLY_WATER_KEY, holyWater);
    nbt.putInt(BOLTS_KEY, bolts);
    nbt.putBoolean(LOADED_KEY, loaded);
    nbt.putInt(ROUNDS_KEY, rounds);
    if (!rareItem.isEmpty()) {
      nbt.putString(RARE_ITEM_KEY, rareItem);
    }
    nbt.putInt(INCENSE_KEY, incenseLeft);
    nbt.putInt(REFILLS_KEY, refills);
    nbt.putBoolean(MUSKETOON_KEY, musketoonCarried);
    if (carriesGun()) {
      ItemStack.OPTIONAL_CODEC.encodeStart(ops, gun).ifSuccess(saved -> nbt.put(GUN_KEY, saved));
    }
  }

  public void read(final NbtCompound nbt, final HunterKit kit, final DynamicOps<NbtElement> ops) {
    if (nbt.contains(HOLY_WATER_KEY) && nbt.contains(BOLTS_KEY)) {
      holyWater = Math.min(nbt.getInt(HOLY_WATER_KEY), kit.holyWater());
      bolts = Math.min(nbt.getInt(BOLTS_KEY), kit.pouch() ? kit.bolts() : 0);
      loaded = nbt.getBoolean(LOADED_KEY) && kit.handCrossbow().isPresent();
      musketoonCarried =
          nbt.contains(GUN_KEY) && nbt.getBoolean(MUSKETOON_KEY) && kit.musketoon().isPresent();
      pistolCarried = nbt.contains(GUN_KEY) && !musketoonCarried && kit.pistol().isPresent();
      rare =
          nbt.contains(RARE_ITEM_KEY)
              ? rareByItem(nbt.getString(RARE_ITEM_KEY), kit)
              : legacyRare(nbt.getBoolean(RARE_KEY) ? 0 : KitRare.NONE, kit);
      remember(kit);
      incenseLeft = nbt.contains(INCENSE_KEY) ? Math.max(FRESH, nbt.getInt(INCENSE_KEY)) : FRESH;
      refills = Math.min(nbt.getInt(REFILLS_KEY), refillsOf(kit));
      rounds =
          carriesGun()
              ? Math.min(nbt.getInt(ROUNDS_KEY), kit.gun(musketoonCarried).orElseThrow().rounds())
              : 0;
      gun =
          carriesGun()
              ? ItemStack.OPTIONAL_CODEC
                  .parse(ops, nbt.get(GUN_KEY))
                  .result()
                  .orElse(ItemStack.EMPTY)
              : ItemStack.EMPTY;
    } else {
      fill(kit, 1.0F);
    }
  }
}
