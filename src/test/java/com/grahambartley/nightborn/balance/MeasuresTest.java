package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MeasuresTest {

  @ParameterizedTest(name = "healed {0} of {1} taken is {2}")
  @CsvSource({"5, 20, 0.25", "0, 20, 0.0", "4, 0, 0.0", "-3, 10, 0.0"})
  void healed(final float healed, final float taken, final double share) {
    final Measures measures = new Measures();
    measures.healed(Side.VAMPIRES, healed);
    measures.taken(Side.VAMPIRES, "minecraft:mob_attack", taken);
    assertEquals(share, measures.stats(Side.VAMPIRES).healedShare(), 1e-9);
    assertEquals(SideStats.NONE, measures.stats(Side.HUNTERS));
  }

  @ParameterizedTest(name = "{0} window damage out of {1} dealt is {2}")
  @CsvSource({"6, 4, 0.6", "0, 10, 0.0", "10, 0, 1.0"})
  void window(final float inWindow, final float outside, final double share) {
    final Measures measures = new Measures();
    measures.dealt(Side.HUNTERS, inWindow, true);
    measures.dealt(Side.HUNTERS, outside, false);
    measures.dealt(Side.HUNTERS, 0.0F, true);
    assertEquals(share, measures.stats(Side.HUNTERS).windowShare(), 1e-9);
  }

  @ParameterizedTest(name = "weakened {0}, {1}, {2}, stopped at {3}, {4}, {5} gives {6} and {7}")
  @CsvSource({
    "0, 0, 0, false, false, false, 0.0, 0.0",
    "10, 0, 60, false, false, true, 0.6667, 0.3333",
    "50, 49, 1, true, false, true, 1.0, 0.6667"
  })
  void weakened(
      final int first,
      final int second,
      final int third,
      final boolean firstStopped,
      final boolean secondStopped,
      final boolean thirdStopped,
      final double any,
      final double stopped) {
    final Measures measures = new Measures();
    measures.standing(Side.VAMPIRES, true, first, firstStopped);
    measures.standing(Side.VAMPIRES, false, second, secondStopped);
    measures.standing(Side.VAMPIRES, false, third, thirdStopped);
    final SideStats stats = measures.stats(Side.VAMPIRES);
    assertEquals(any, stats.weakenedShare(), 1e-3);
    assertEquals(stopped, stats.powersStoppedShare(), 1e-3);
    assertEquals(1.0 / 3.0, stats.reachShare(), 1e-9);
  }

  @ParameterizedTest(name = "casts {0} over {1} standing ticks is {2} a minute")
  @CsvSource({"2, 1200, 2.0", "3, 600, 6.0", "0, 1200, 0.0", "4, 0, 0.0"})
  void casts(final int casts, final int ticks, final double perMinute) {
    final Measures measures = new Measures();
    measures.arrived(Side.HUNTERS, UUID.randomUUID(), 1, 20.0F);
    for (int i = 0; i < casts; i++) {
      measures.cast(Side.HUNTERS, "nightborn:slayer/sidestep");
    }
    for (int i = 0; i < ticks; i++) {
      measures.standing(Side.HUNTERS, false, 0, false);
    }
    final SideStats stats = measures.stats(Side.HUNTERS);
    assertEquals(perMinute, stats.castsPerFighterMinute(), 1e-9);
    assertEquals(perMinute, stats.powerPerFighterMinute("nightborn:slayer/sidestep"), 1e-9);
    assertEquals(casts, stats.casts());
  }

  @ParameterizedTest(name = "{0} shots and {1} interrupts are tallied without counting as casts")
  @CsvSource({"3, 1", "0, 0", "5, 5"})
  void used(final int shots, final int interrupts) {
    final Measures measures = new Measures();
    measures.arrived(Side.HUNTERS, UUID.randomUUID(), 1, 20.0F);
    for (int i = 0; i < shots; i++) {
      measures.used(Side.HUNTERS, "hand crossbow shot");
    }
    for (int i = 0; i < interrupts; i++) {
      measures.used(Side.HUNTERS, "hand crossbow interrupt");
    }
    final SideStats stats = measures.stats(Side.HUNTERS);
    assertEquals(shots, stats.powers().getOrDefault("hand crossbow shot", 0));
    assertEquals(interrupts, stats.powers().getOrDefault("hand crossbow interrupt", 0));
    assertEquals(0, stats.casts());
  }

  @ParameterizedTest(name = "focus samples {0} and {1} average {2}")
  @CsvSource({"3.0, 1.0, 2.0", "1.5, -1, 1.5"})
  void focus(final double first, final double second, final double average) {
    final Measures measures = new Measures();
    measures.focus(Side.VAMPIRES, OptionalDouble.of(first));
    measures.focus(Side.VAMPIRES, second < 0 ? OptionalDouble.empty() : OptionalDouble.of(second));
    assertEquals(average, measures.stats(Side.VAMPIRES).attackersPerTarget(), 1e-9);
  }

  @ParameterizedTest(name = "{0} returns by {1} fighters is {2} each")
  @CsvSource({"4, 2, 2.0", "0, 1, 0.0", "3, 0, 0.0"})
  void returns(final int returns, final int fighters, final double each) {
    final Measures measures = new Measures();
    for (int i = 0; i < fighters; i++) {
      measures.arrived(Side.VAMPIRES, UUID.randomUUID(), 1, 60.0F);
    }
    for (int i = 0; i < returns; i++) {
      measures.returned(Side.VAMPIRES);
    }
    assertEquals(each, measures.stats(Side.VAMPIRES).returnsPerFighter(), 1e-9);
  }

  @ParameterizedTest(name = "taking {0} and {1} of mob attack and {2} of sun is sorted by type")
  @CsvSource({"2, 3, 4", "1, 0, 0"})
  void takenByType(final float first, final float second, final float sun) {
    final Measures measures = new Measures();
    measures.taken(Side.VAMPIRES, "minecraft:mob_attack", first);
    measures.taken(Side.VAMPIRES, "minecraft:mob_attack", second);
    measures.taken(Side.VAMPIRES, "nightborn:sun", sun);
    final Map<String, Double> byType = measures.stats(Side.VAMPIRES).takenByType();
    assertEquals(first + second, byType.get("minecraft:mob_attack"), 1e-6);
    assertEquals(sun > 0.0F, byType.containsKey("nightborn:sun"));
  }

  @ParameterizedTest(name = "a fighter read at {0} then {1} has {0} health at spawn")
  @CsvSource({"30, 20", "20, 42", "45.1, 45.1"})
  void arrivedOnce(final float first, final float later) {
    final Measures measures = new Measures();
    final UUID fighter = UUID.randomUUID();
    measures.arrived(Side.HUNTERS, fighter, 1, first);
    measures.arrived(Side.HUNTERS, fighter, 2, later);
    measures.arrived(Side.HUNTERS, fighter, 3, later);
    final SideStats stats = measures.stats(Side.HUNTERS);
    assertEquals(1, stats.fighters());
    assertEquals(first, stats.averageSpawnHealth(), 1e-6);
  }

  @ParameterizedTest(name = "a fighter aged {0} is read: {1}")
  @CsvSource({"0, false", "-1, false", "1, true", "40, true"})
  void arrivedAfterFirstTick(final int age, final boolean read) {
    final Measures measures = new Measures();
    assertEquals(read, measures.arrived(Side.HUNTERS, UUID.randomUUID(), age, 30.0F));
    assertEquals(read ? 1 : 0, measures.stats(Side.HUNTERS).fighters());
  }

  @ParameterizedTest(name = "unbuilt at {0} then built at {1} has {1} health at spawn")
  @CsvSource({"20, 30", "21, 42"})
  void arrivedOnceBuilt(final float unbuilt, final float built) {
    final Measures measures = new Measures();
    final UUID fighter = UUID.randomUUID();
    measures.arrived(Side.VAMPIRES, fighter, 0, unbuilt);
    measures.arrived(Side.VAMPIRES, fighter, 1, built);
    assertEquals(built, measures.stats(Side.VAMPIRES).averageSpawnHealth(), 1e-6);
  }

  @ParameterizedTest(name = "fighters of {0} and {1} health average {2}")
  @CsvSource({"22, 30, 26", "40, 40, 40"})
  void arrivedApart(final float first, final float second, final double average) {
    final Measures measures = new Measures();
    measures.arrived(Side.VAMPIRES, UUID.randomUUID(), 1, first);
    measures.arrived(Side.VAMPIRES, UUID.randomUUID(), 1, second);
    assertEquals(2, measures.stats(Side.VAMPIRES).fighters());
    assertEquals(average, measures.stats(Side.VAMPIRES).averageSpawnHealth(), 1e-6);
  }
}
