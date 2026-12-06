package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.censer.Incense;
import com.grahambartley.nightborn.gun.GunComponents;
import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.gun.GunState;
import java.util.List;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class KitBeltTest {

  private static HunterKit kit(final int holyWater, final int bolts) {
    return kit(holyWater, bolts, false);
  }

  private static HunterKit kit(final int holyWater, final int bolts, final boolean handCrossbow) {
    return new HunterKit(
        Optional.empty(),
        Identifier.of("minecraft", "crossbow"),
        Optional.empty(),
        Optional.of(Identifier.of("nightborn", "stake_bolt")),
        bolts,
        Optional.empty(),
        Optional.empty(),
        handCrossbow ? Optional.of(HunterKit.Carry.OFF_HAND) : Optional.empty(),
        Optional.empty(),
        holyWater,
        0.0,
        0.0);
  }

  @ParameterizedTest(name = "{0} holy water, {1} throws: {2} thrown, {3} left")
  @CsvSource({"3, 2, 2, 1", "3, 3, 3, 0", "3, 5, 3, 0", "0, 1, 0, 0"})
  @DisplayName("holy water is thrown from the count and runs out")
  void holyWaterRunsOut(
      final int carried, final int throwsTried, final int thrown, final int left) {
    final KitBelt belt = new KitBelt();
    belt.fill(kit(carried, 0), 1.0F);
    int done = 0;
    for (int i = 0; i < throwsTried; i++) {
      done += belt.takeHolyWater() ? 1 : 0;
    }
    assertEquals(thrown, done);
    assertEquals(left, belt.holyWater());
  }

  @ParameterizedTest(name = "{0} bolts, {1} shots: {2} left")
  @CsvSource({"16, 15, 1", "16, 16, 0", "16, 20, 0", "0, 1, 0"})
  @DisplayName("bolts are shot from the count and run out")
  void boltsRunOut(final int carried, final int shots, final int left) {
    final KitBelt belt = new KitBelt();
    belt.fill(kit(0, carried), 1.0F);
    for (int i = 0; i < shots; i++) {
      belt.takeBolt();
    }
    assertEquals(left, belt.bolts());
  }

  @ParameterizedTest(name = "saved {0} and {1}, kit {2} and {3}: {4} and {5}")
  @CsvSource({"1, 4, 3, 16, 1, 4", "9, 40, 3, 16, 3, 16", "-1, -1, 3, 16, 3, 16"})
  @DisplayName("a saved belt reloads, never above the kit, and a belt never saved is full")
  void reloadsWhatWasLeft(
      final int savedWater,
      final int savedBolts,
      final int kitWater,
      final int kitBolts,
      final int water,
      final int bolts) {
    final NbtCompound nbt = new NbtCompound();
    if (savedWater >= 0) {
      final KitBelt saved = new KitBelt();
      saved.fill(kit(savedWater, savedBolts), 1.0F);
      saved.write(nbt, NbtOps.INSTANCE);
    }
    final KitBelt loaded = new KitBelt();
    loaded.read(nbt, kit(kitWater, kitBolts), NbtOps.INSTANCE);
    assertEquals(water, loaded.holyWater());
    assertEquals(bolts, loaded.bolts());
  }

  @ParameterizedTest(name = "{0} bolts, {1} shots: loaded {2}, {3} left")
  @CsvSource({
    "8, 0, true, 7",
    "8, 1, true, 6",
    "8, 7, true, 0",
    "8, 8, false, 0",
    "1, 0, true, 0",
    "1, 1, false, 0",
    "0, 0, false, 0"
  })
  @DisplayName("a hand crossbow starts loaded from the pouch and each reload takes a bolt")
  void handCrossbowLoadsFromThePouch(
      final int carried, final int shots, final boolean loaded, final int left) {
    final KitBelt belt = new KitBelt();
    belt.fill(kit(0, carried, true), 1.0F);
    for (int i = 0; i < shots; i++) {
      belt.unload();
      belt.load();
    }
    assertEquals(loaded, belt.loaded());
    assertEquals(left, belt.bolts());
  }

  @ParameterizedTest(name = "saved loaded {0}, kit carries one {1}: loaded {2}")
  @CsvSource({"true, true, true", "false, true, false", "true, false, false"})
  @DisplayName("a loaded hand crossbow stays loaded across a save")
  void loadedSurvivesASave(final boolean saved, final boolean carries, final boolean loaded) {
    final KitBelt belt = new KitBelt();
    belt.fill(kit(0, 8, true), 1.0F);
    if (!saved) {
      belt.unload();
    }
    final NbtCompound nbt = new NbtCompound();
    belt.write(nbt, NbtOps.INSTANCE);
    final KitBelt read = new KitBelt();
    read.read(nbt, kit(0, 8, carries), NbtOps.INSTANCE);
    assertEquals(loaded, read.loaded());
  }

  private static HunterKit pistolKit(final float chance, final int rounds) {
    return new HunterKit(
        Optional.empty(),
        Identifier.of("nightborn", "silver_sword"),
        Optional.empty(),
        Optional.empty(),
        0,
        Optional.empty(),
        Optional.of(HunterKit.Carry.OFF_HAND),
        Optional.empty(),
        Optional.of(
            new KitGun(
                Identifier.of("nightborn", "wheellock_pistol"),
                chance,
                rounds,
                Identifier.of("nightborn", "iron_ball"),
                Optional.of(Identifier.of("nightborn", "silver_ball")))),
        0,
        0.0,
        0.0);
  }

  @ParameterizedTest(name = "chance {0}, roll {1}: carried {2}, {3} rounds")
  @CsvSource({
    "0.3333, 0.1, true, 6",
    "0.3333, 0.5, false, 0",
    "1, 0.99, true, 6",
    "0, 0, false, 0"
  })
  @DisplayName("a kit carries its pistol and its rounds on the roll, and nothing else carries them")
  void pistolOnTheRoll(
      final float chance, final float roll, final boolean carried, final int rounds) {
    final KitBelt belt = new KitBelt();
    belt.fill(pistolKit(chance, 6), roll);
    assertEquals(carried, belt.carriesPistol());
    assertEquals(rounds, belt.rounds());
    assertEquals(true, belt.gun().isEmpty());
  }

  @ParameterizedTest(name = "{0} rounds, {1} taken: {2} left")
  @CsvSource({"6, 2, 4", "6, 6, 0", "6, 9, 0", "1, 1, 0"})
  @DisplayName("each reload takes one round from the belt and the belt runs out")
  void roundsRunOut(final int carried, final int taken, final int left) {
    final KitBelt belt = new KitBelt();
    belt.fill(pistolKit(1.0F, carried), 0.0F);
    int took = 0;
    for (int i = 0; i < taken; i++) {
      took += belt.takeRound() ? 1 : 0;
    }
    assertEquals(Math.min(carried, taken), took);
    assertEquals(left, belt.rounds());
  }

  @ParameterizedTest(name = "carried {0}, {1} left, kit {2} rounds: carried {3}, {4} left")
  @CsvSource({"true, 3, 6, true, 3", "true, 9, 6, true, 6", "false, 0, 6, false, 0"})
  @DisplayName("a saved belt keeps its pistol, its load and its rounds, never more than the kit")
  void pistolSurvivesASave(
      final boolean carried,
      final int left,
      final int kitRounds,
      final boolean carriedAfter,
      final int leftAfter) {
    final KitBelt saved = new KitBelt();
    saved.fill(pistolKit(1.0F, 64), carried ? 0.0F : 1.0F);
    for (int i = 64; i > left; i--) {
      saved.takeRound();
    }
    final ItemStack gun = new ItemStack(GunItems.WHEELLOCK_PISTOL);
    GunComponents.set(
        gun, new GunState(17, new ItemStack(GunItems.SILVER_BALL), GunState.STEPS, 3, 2));
    if (carried) {
      saved.holdGun(gun);
    }
    final NbtCompound nbt = new NbtCompound();
    saved.write(nbt, NbtOps.INSTANCE);
    final KitBelt read = new KitBelt();
    read.read(nbt, pistolKit(1.0F, kitRounds), NbtOps.INSTANCE);
    assertEquals(carriedAfter, read.carriesPistol());
    assertEquals(leftAfter, read.rounds());
    assertEquals(
        carriedAfter ? GunComponents.state(gun) : GunState.EMPTY, GunComponents.state(read.gun()));
  }

  private static HunterKit gunsKit() {
    return new HunterKit(
        Optional.empty(),
        Identifier.of("nightborn", "silver_sword"),
        Optional.empty(),
        Optional.empty(),
        0,
        Optional.empty(),
        Optional.of(HunterKit.Carry.OFF_HAND),
        Optional.empty(),
        Optional.of(
            new KitGun(
                Identifier.of("nightborn", "wheellock_pistol"),
                0.3333F,
                6,
                Identifier.of("nightborn", "iron_ball"),
                Optional.empty())),
        0,
        0.0,
        0.0,
        List.of(),
        Optional.empty(),
        Optional.of(
            new KitGun(
                Identifier.of("nightborn", "musketoon"),
                0.25F,
                4,
                Identifier.of("nightborn", "iron_shot"),
                Optional.empty())));
  }

  @ParameterizedTest(
      name = "pistol roll {0}, musketoon roll {1}: pistol {2}, musketoon {3}, {4} rounds")
  @CsvSource({
    "0.1, 0.1, false, true, 4",
    "0.9, 0.1, false, true, 4",
    "0.1, 0.9, true, false, 6",
    "0.9, 0.9, false, false, 0"
  })
  @DisplayName("a musketoon takes the place of the pistol, and the belt carries its rounds")
  void musketoonOnTheRoll(
      final float pistolRoll,
      final float musketoonRoll,
      final boolean pistol,
      final boolean musketoon,
      final int rounds) {
    final KitBelt belt = new KitBelt();
    belt.fill(gunsKit(), pistolRoll, 1.0F, musketoonRoll);
    assertEquals(pistol, belt.carriesPistol());
    assertEquals(musketoon, belt.carriesMusketoon());
    assertEquals(pistol || musketoon, belt.carriesGun());
    assertEquals(rounds, belt.rounds());
  }

  @ParameterizedTest(name = "musketoon {0}")
  @CsvSource({"true", "false"})
  @DisplayName("a saved belt remembers which gun it carries")
  void gunSurvivesASave(final boolean musketoon) {
    final KitBelt saved = new KitBelt();
    saved.fill(gunsKit(), musketoon ? 0.9F : 0.1F, 1.0F, musketoon ? 0.1F : 0.9F);
    final ItemStack gun = new ItemStack(musketoon ? GunItems.MUSKETOON : GunItems.WHEELLOCK_PISTOL);
    saved.holdGun(gun);
    final NbtCompound nbt = new NbtCompound();
    saved.write(nbt, NbtOps.INSTANCE);
    final KitBelt read = new KitBelt();
    read.read(nbt, gunsKit(), NbtOps.INSTANCE);
    assertEquals(musketoon, read.carriesMusketoon());
    assertEquals(!musketoon, read.carriesPistol());
    assertEquals(gun.getItem(), read.gun().getItem());
    assertEquals(musketoon ? 4 : 6, read.rounds());
  }

  private static HunterKit rareKit(final float first, final float second) {
    return new HunterKit(
        Optional.of(Identifier.of("nightborn", "slayer")),
        Identifier.of("nightborn", "hunting_knife"),
        Optional.empty(),
        Optional.empty(),
        0,
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        0,
        0.0,
        0.0,
        List.of(
            new KitRare(
                Identifier.of("nightborn", "saw_blade"),
                first,
                List.of(Identifier.of("nightborn", "veteran"))),
            new KitRare(
                Identifier.of("nightborn", "boar_spear"),
                second,
                List.of(Identifier.of("nightborn", "veteran")))),
        Optional.empty(),
        Optional.empty());
  }

  @ParameterizedTest(name = "chances {0} and {1}, roll {2}: rare {3}")
  @CsvSource({
    "0.5, 0.25, 0.49, 0",
    "0.5, 0.25, 0.5, 1",
    "0.5, 0.25, 0.74, 1",
    "0.5, 0.25, 0.75, -1",
    "0.0, 0.0, 0.0, -1",
    "1.0, 0.0, 0.99, 0"
  })
  @DisplayName("the rare weapon rolled is carried and survives a save")
  void rareOnTheRoll(final float first, final float second, final float roll, final int rare) {
    final KitBelt belt = new KitBelt();
    belt.fill(rareKit(first, second), 1.0F, roll, 1.0F);
    assertEquals(rare, belt.rare());
    final NbtCompound nbt = new NbtCompound();
    belt.write(nbt, NbtOps.INSTANCE);
    final KitBelt read = new KitBelt();
    read.read(nbt, rareKit(first, second), NbtOps.INSTANCE);
    assertEquals(rare, read.rare());
  }

  @ParameterizedTest(name = "saved {0}, {1} rares: {2}")
  @CsvSource({"0, 2, 0", "1, 2, 1", "2, 2, -1", "-1, 2, -1", "1, 1, -1"})
  @DisplayName("a saved rare weapon the kit no longer has is dropped")
  void savedRareOutOfRange(final int saved, final int rares, final int kept) {
    final HunterKit kit = rareKit(0.5F, 0.25F);
    final HunterKit trimmed =
        new HunterKit(
            kit.path(),
            kit.mainHand(),
            kit.offHand(),
            kit.bolt(),
            kit.bolts(),
            kit.stake(),
            kit.crucifix(),
            kit.handCrossbow(),
            kit.pistol(),
            kit.holyWater(),
            kit.meleeWithin(),
            kit.rangedBeyond(),
            kit.rareWeapons().subList(0, rares),
            kit.beltWeapon(),
            kit.musketoon());
    assertEquals(kept, KitBelt.legacyRare(saved, trimmed));
  }

  @Test
  @DisplayName("a belt saved when only one rare weapon existed reads back as the first")
  void oldSaveReadsTheFirstRare() {
    final NbtCompound nbt = new NbtCompound();
    nbt.putInt(KitBelt.HOLY_WATER_KEY, 0);
    nbt.putInt(KitBelt.BOLTS_KEY, 0);
    nbt.putBoolean(KitBelt.RARE_KEY, true);
    final KitBelt read = new KitBelt();
    read.read(nbt, rareKit(0.5F, 0.25F), NbtOps.INSTANCE);
    assertEquals(0, read.rare());
  }

  @ParameterizedTest(name = "rolled {0}: reads back {1} from the reordered kit")
  @CsvSource({"0.1, 1", "0.6, 0", "0.9, -1"})
  @DisplayName("a saved rare weapon is found by its item even when the kit lists it elsewhere")
  void savedRareFollowsItsItem(final float roll, final int readBack) {
    final HunterKit kit = rareKit(0.5F, 0.25F);
    final KitBelt belt = new KitBelt();
    belt.fill(kit, 1.0F, roll, 1.0F);
    final NbtCompound nbt = new NbtCompound();
    belt.write(nbt, NbtOps.INSTANCE);
    final HunterKit reordered =
        new HunterKit(
            kit.path(),
            kit.mainHand(),
            kit.offHand(),
            kit.bolt(),
            kit.bolts(),
            kit.stake(),
            kit.crucifix(),
            kit.handCrossbow(),
            kit.pistol(),
            kit.holyWater(),
            kit.meleeWithin(),
            kit.rangedBeyond(),
            List.of(kit.rareWeapons().get(1), kit.rareWeapons().get(0)),
            kit.beltWeapon(),
            kit.musketoon());
    final KitBelt read = new KitBelt();
    read.read(nbt, reordered, NbtOps.INSTANCE);
    assertEquals(readBack, read.rare());
  }

  private static HunterKit censerKit(final int refills) {
    return new HunterKit(
        Optional.of(Identifier.of("nightborn", "faithful")),
        Identifier.of("nightborn", "hunting_knife"),
        Optional.empty(),
        Optional.empty(),
        0,
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        0,
        0.0,
        0.0,
        List.of(
            new KitRare(
                Identifier.of("nightborn", "censer_flail"),
                1.0F,
                List.of(Identifier.of("nightborn", "veteran")),
                Optional.empty(),
                refills)),
        Optional.empty(),
        Optional.empty());
  }

  @ParameterizedTest(name = "refills {0}, burnt out {1} times: refilled {2}, {3} left")
  @CsvSource({
    "2, 1, true, 1",
    "2, 2, true, 0",
    "2, 3, false, 0",
    "0, 1, false, 0",
    "1, 1, true, 0"
  })
  @DisplayName("a burnt-out censer is refilled from the belt's charcoal until it runs out")
  void refillsFromTheBelt(
      final int refills, final int burnouts, final boolean lastRefilled, final int left) {
    final KitBelt belt = new KitBelt();
    belt.fill(censerKit(refills), 1.0F, 0.0F, 1.0F);
    assertEquals(new Incense(60, 60), belt.incense(60));
    boolean refilled = false;
    for (int burnout = 0; burnout < burnouts; burnout++) {
      refilled = belt.burned(new Incense(0, 60));
    }
    assertEquals(lastRefilled, refilled);
    assertEquals(left, belt.refills());
    assertEquals(lastRefilled ? 60 : 0, belt.incense(60).left());
  }

  @ParameterizedTest(name = "{0} swings left, {1} refills")
  @CsvSource({"59, 2", "1, 0", "0, 1"})
  @DisplayName("the incense left and the spare charcoal survive a save, so nothing is made or lost")
  void incenseSurvivesASave(final int swingsLeft, final int refills) {
    final KitBelt belt = new KitBelt();
    belt.fill(censerKit(2), 1.0F, 0.0F, 1.0F);
    for (int used = 2; used > refills; used--) {
      belt.burned(new Incense(0, 60));
    }
    belt.burned(new Incense(swingsLeft, 60));
    final NbtCompound nbt = new NbtCompound();
    belt.write(nbt, NbtOps.INSTANCE);
    final KitBelt read = new KitBelt();
    read.read(nbt, censerKit(2), NbtOps.INSTANCE);
    assertEquals(belt.refills(), read.refills());
    assertEquals(belt.incense(60), read.incense(60));
  }
}
