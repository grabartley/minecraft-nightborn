package com.grahambartley.nightborn.faction;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.config.CombatSettings;
import com.grahambartley.nightborn.config.NightbornConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FeudScaleTest {

  private static final CombatSettings DEFAULTS = NightbornConfig.DEFAULTS.combat();

  @ParameterizedTest(name = "{0} on {1} -> {2}%")
  @CsvSource({
    "HUNTERS, VAMPIRES, 26",
    "VAMPIRES, HUNTERS, 27",
    "VAMPIRES, VAMPIRES, 100",
    "HUNTERS, HUNTERS, 100",
    "VAMPIRES, NONE, 100",
    "HUNTERS, NONE, 100",
    "NONE, VAMPIRES, 100",
    "NONE, HUNTERS, 100",
    "NONE, NONE, 100"
  })
  @DisplayName("only a blow across the feud is scaled, each way by its own setting")
  void scalesOnlyAcrossTheFeud(
      final Feud.Side attacker, final Feud.Side victim, final int percent) {
    assertEquals(percent, FeudScale.percent(attacker, victim, DEFAULTS));
  }

  @ParameterizedTest(name = "{0} at {1}% -> {2}")
  @CsvSource({"10, 20, 2", "10, 22, 2.2", "7.5, 100, 7.5", "0, 20, 0", "40, 5, 2"})
  @DisplayName("a scaled blow keeps that share of its damage")
  void scaled(final float amount, final int percent, final float scaled) {
    assertEquals(scaled, FeudScale.scaled(amount, percent), 0.0001F);
  }

  @ParameterizedTest(name = "{0} on {1}, exempt {2} -> {3}%")
  @CsvSource({
    "HUNTERS, VAMPIRES, true, 100",
    "VAMPIRES, HUNTERS, true, 100",
    "HUNTERS, VAMPIRES, false, 26",
    "VAMPIRES, HUNTERS, false, 27",
    "NONE, VAMPIRES, true, 100"
  })
  @DisplayName("a blow that a feud-exempt boss gives or takes is never scaled")
  void exemptBlowsAreWhole(
      final Feud.Side attacker, final Feud.Side victim, final boolean exempt, final int percent) {
    assertEquals(percent, FeudScale.percent(attacker, victim, DEFAULTS, exempt));
  }
}
