package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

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
