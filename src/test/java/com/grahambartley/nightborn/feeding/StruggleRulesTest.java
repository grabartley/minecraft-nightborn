package com.grahambartley.nightborn.feeding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StruggleRulesTest {

  @ParameterizedTest(
      name = "{0}/{1} health, resistance {2}, escape {3}, grip {4}, feeble {5}%: {6}")
  @CsvSource({
    "20, 20, 0.0, 1.0, 1.0, 100, 1.0",
    "10, 20, 0.0, 1.0, 1.0, 100, 0.75",
    "40, 40, 0.0, 1.0, 1.0, 100, 2.0",
    "80, 80, 0.0, 1.0, 1.0, 100, 2.0",
    "10, 10, 0.0, 1.0, 1.0, 100, 0.5",
    "20, 20, 0.5, 1.0, 1.0, 100, 1.5",
    "20, 20, 2.0, 1.0, 1.0, 100, 2.0",
    "20, 20, 0.0, 1.5, 1.0, 100, 1.5",
    "20, 20, 0.0, 1.0, 0.7, 100, 0.7",
    "20, 20, 0.0, 1.0, 1.5, 100, 1.0",
    "20, 20, 0.0, 1.0, 1.0, 25, 0.25",
    "30, 20, 0.0, 1.0, 1.0, 100, 1.0",
    "0, 20, 0.0, 1.0, 1.0, 100, 0.0",
    "20, 0, 0.0, 1.0, 1.0, 100, 0.0"
  })
  @DisplayName(
      "strength grows with size, vigour, resistance and escape, and falls with grip and feebleness")
  void strength(
      final float health,
      final float maxHealth,
      final double resistance,
      final double escape,
      final double grip,
      final int feeble,
      final float expected) {
    assertEquals(
        expected,
        StruggleRules.strength(health, maxHealth, resistance, escape, grip, feeble),
        1.0E-5F);
  }

  @ParameterizedTest(name = "finisher {0}, quarry struggles {1}, helpless {2}: struggles {3}")
  @CsvSource({
    "false, true, false, true",
    "true, true, false, false",
    "false, false, false, false",
    "false, true, true, false",
    "true, false, true, false"
  })
  @DisplayName(
      "a finisher, a quarry that never struggles and a sleeping, mesmerised or downed victim cannot struggle")
  void canStruggle(
      final boolean finisher,
      final boolean quarryStruggles,
      final boolean helpless,
      final boolean struggles) {
    assertEquals(struggles, StruggleRules.canStruggle(finisher, quarryStruggles, helpless));
  }

  @ParameterizedTest(name = "feeble {0}, setting {1}: {2}%")
  @CsvSource({"true, 25, 25", "false, 25, 100", "true, 0, 0", "false, 0, 100"})
  @DisplayName("only feeble prey takes the feeble share")
  void feeblePercent(final boolean feeble, final int setting, final int expected) {
    assertEquals(expected, StruggleRules.feeblePercent(feeble, setting));
  }

  @ParameterizedTest(name = "push {0}% at strength {1}: {2}")
  @CsvSource({"5, 1.0, 0.05", "5, 2.0, 0.1", "100, 1.0, 1.0", "5, 0.0, 0.0", "5, -1.0, 0.0"})
  @DisplayName("a press fills the push share times the victim's strength")
  void push(final int push, final float strength, final float expected) {
    assertEquals(expected, StruggleRules.push(push, strength), 1.0E-6F);
  }

  @ParameterizedTest(name = "{0}% a second, {1}% a stage, stage {2}: {3} a tick")
  @CsvSource({
    "40, 20, 0, 0.02",
    "40, 20, 1, 0.024",
    "40, 20, 3, 0.032",
    "0, 20, 3, 0.0",
    "100, 100, 3, 0.2",
    "40, 20, -1, 0.02"
  })
  @DisplayName("an older vampire grips harder")
  void gripPerTick(final int grip, final int stagePercent, final int stage, final float expected) {
    assertEquals(expected, StruggleRules.gripPerTick(grip, stagePercent, stage), 1.0E-6F);
  }

  @ParameterizedTest(name = "roll {0} at {1} a second: presses {2}")
  @CsvSource({"0.0, 4, true", "0.19, 4, true", "0.2, 4, false", "0.0, 0, false", "0.99, 20, true"})
  @DisplayName("a creature presses on its own about as often as the setting says")
  void npcPresses(final float roll, final int presses, final boolean pressed) {
    assertEquals(pressed, StruggleRules.npcPresses(roll, presses));
  }

  @ParameterizedTest(name = "fill {0}: chance {1}")
  @CsvSource({"0.0, 0.0", "0.5, 0.125", "0.2, 0.008", "1.0, 1.0", "1.5, 1.0", "-0.5, 0.0"})
  @DisplayName("an empty bar never breaks, a full one always does, and a low one rarely")
  void breakChance(final float fill, final float chance) {
    assertEquals(chance, StruggleRules.breakChance(fill), 1.0E-6F);
  }

  @ParameterizedTest(name = "roll {0} against fill {1}: breaks {2}")
  @CsvSource({"0.0, 0.0, false", "0.99, 1.0, true", "0.1, 0.5, true", "0.2, 0.5, false"})
  @DisplayName("a victim breaks free when the roll lands under the chance")
  void breaks(final float roll, final float fill, final boolean breaks) {
    assertEquals(breaks, StruggleRules.breaks(roll, fill));
  }

  @ParameterizedTest(name = "fighter at {0} health against feeble prey at {1}")
  @CsvSource({"33, 20", "22, 20", "20, 20"})
  @DisplayName("a fighter struggles at least four times as hard as feeble prey of no more health")
  void fighterOutStrugglesFeeblePrey(final float fighter, final float prey) {
    assertTrue(
        StruggleRules.strength(fighter, fighter, 0.0, 1.0, 1.0, 100)
            >= StruggleRules.strength(prey, prey, 0.0, 1.0, 1.0, 25) * 4);
  }

  @ParameterizedTest(name = "fill {0}: shown as {1}%")
  @CsvSource({"0.0, 0", "0.334, 35", "0.32, 30", "0.996, 100", "1.0, 100", "1.4, 100", "-0.2, 0"})
  @DisplayName("the bar is shown to clients in steps of five percent")
  void shownPercent(final float fill, final int percent) {
    assertEquals(percent, StruggleRules.shownPercent(fill));
  }
}
