package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
    belt.fill(kit(carried, 0));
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
    belt.fill(kit(0, carried));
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
      saved.fill(kit(savedWater, savedBolts));
      saved.write(nbt);
    }
    final KitBelt loaded = new KitBelt();
    loaded.read(nbt, kit(kitWater, kitBolts));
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
    belt.fill(kit(0, carried, true));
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
    belt.fill(kit(0, 8, true));
    if (!saved) {
      belt.unload();
    }
    final NbtCompound nbt = new NbtCompound();
    belt.write(nbt);
    final KitBelt read = new KitBelt();
    read.read(nbt, kit(0, 8, carries));
    assertEquals(loaded, read.loaded());
  }
}
