package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.accessory.GiftAttributes;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PowersTest {

  private static final Set<String> EVERYTHING_WRONG =
      Set.of(
          "NO_POWER",
          "HELPLESS",
          "HELD",
          "HEADLESS",
          "REBUKED",
          "BARRED",
          "REVEALED",
          "GROUNDED",
          "IN_WINGED_FORM",
          "AS_A_BAT",
          "WEAKENED",
          "SUNLIT",
          "COOLING",
          "THIRSTY",
          "NO_STAKE",
          "UNLOADED",
          "UNSEEN",
          "NOWHERE",
          "NO_GROUND",
          "NO_SUBJECT",
          "NO_SCENE",
          "NO_CRUCIFIX",
          "NO_WEAPON",
          "TOO_HURT",
          "SMOTHERED");

  @ParameterizedTest(name = "{0}")
  @CsvFileSource(resources = "/power_refusals.csv", delimiter = '|', maxCharsPerColumn = 8192)
  @DisplayName(
      "with everything wrong at once, putting right each reason a power gives shows the next one,"
          + " in the set order")
  void refusals(final String skill, final String expected) throws IOException {
    assertEquals(expected, String.join(" ", refusalsOf(skill)));
  }

  @ParameterizedTest(name = "{0}")
  @CsvFileSource(resources = "/power_casts.csv", delimiter = '|', maxCharsPerColumn = 8192)
  @DisplayName("a cast power does exactly what its blocks say, in order")
  void casts(final String skill, final String expected) throws IOException {
    assertEquals(expected, String.join(", ", castOf(skill)));
  }

  @ParameterizedTest(name = "{0} while {1}: {2}, {3}")
  @CsvSource({
    "beast/bat_form, AS_A_BAT, READY, BatForm.leave(caster)",
    "beast/bat_form, AS_A_BAT HELD COOLING THIRSTY, READY, BatForm.leave(caster)",
    "beast/bat_form, AS_A_BAT CRAMPED, CRAMPED, BatForm.leave(caster)",
    "beast/bat_form, AS_A_BAT IN_WINGED_FORM, IN_WINGED_FORM, ''",
    "beast/night_terror, AS_A_BAT, AS_A_BAT, ''",
    "core/blood_rush, AS_A_BAT, AS_A_BAT, ''"
  })
  @DisplayName(
      "bat form used again as a bat only turns its caster back, whatever else is wrong, and no"
          + " other power does")
  void turnsBack(
      final String skill, final String wrong, final PowerUse.Verdict expected, final String calls)
      throws IOException {
    try (PowerStage stage = new PowerStage(Set.of(wrong.split(" ")), skill)) {
      assertEquals(expected, Powers.cast(stage.caster(), PowerStage.SKILL));
      assertEquals(calls, String.join(", ", stage.calls()));
    }
  }

  @ParameterizedTest(name = "{0}: {1} blood, {2} ticks")
  @CsvSource({
    "beast/bat_form, 1, 100",
    "beast/pounce, 2, 400",
    "hunter/tracking, 0, 960",
    "hunter/second_wind, 0, 900"
  })
  @DisplayName(
      "a gift of cheaper bat form and one of quicker tracking each change only their own power")
  void giftsForOnePower(final String skill, final int blood, final int cooldown)
      throws IOException {
    try (PowerStage stage = new PowerStage(Set.of(), skill)) {
      stage.gift(GiftAttributes.BAT_FORM_COST, -1.0);
      stage.gift(GiftAttributes.TRACKING_COOLDOWN, 0.8);
      final SkillPower power = PowerStage.skill(skill).power().orElseThrow();
      assertEquals(blood, Powers.bloodCost(stage.caster(), PowerStage.SKILL, power));
      assertEquals(cooldown, Powers.cooldownTicks(stage.caster(), PowerStage.SKILL, power));
    }
  }

  private static List<String> refusalsOf(final String skill) throws IOException {
    final Set<String> wrong = new HashSet<>(EVERYTHING_WRONG);
    final List<String> refusals = new ArrayList<>();
    try (PowerStage stage = new PowerStage(wrong, skill)) {
      PowerUse.Verdict verdict = Powers.check(stage.caster(), PowerStage.SKILL);
      while (verdict != PowerUse.Verdict.READY) {
        assertTrue(wrong.remove(verdict.name()), verdict + " after it was put right");
        refusals.add(verdict.name());
        verdict = Powers.check(stage.caster(), PowerStage.SKILL);
      }
    }
    return refusals;
  }

  private static List<String> castOf(final String skill) throws IOException {
    try (PowerStage stage = new PowerStage(Set.of(), skill)) {
      assertEquals(
          PowerUse.Verdict.READY, Powers.cast(stage.caster(), PowerStage.SKILL), "verdict");
      return stage.calls();
    }
  }
}
