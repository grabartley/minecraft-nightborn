package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LimbCostsTest {

  @ParameterizedTest(name = "{0}: speed {1}, jump {2}, attack {3}, sprint {4}")
  @CsvSource({
    "'', 0, 0, 0, true",
    "ONE_LEG, -0.4, -0.1, 0, false",
    "MAIN_ARM, 0, 0, -0.25, true",
    "ONE_LEG MAIN_ARM, -0.4, -0.1, -0.25, false",
    "OFF_ARM, 0, 0, 0, true",
    "BOTH_ARMS ONE_LEG, -0.4, -0.1, 0, false",
    "SILVER_LEG, -0.15, 0, 0, true",
    "SILVER_ARM, 0, 0, -0.15, true",
    "SILVER_LEG SILVER_ARM, -0.15, 0, -0.15, true",
    "MAIN_ARM SILVER_ARM, 0, 0, -0.4, true"
  })
  @DisplayName(
      "the shipped costs slow a one-legged body, a fighter on the off hand, and silver a little")
  void total(
      final String losses,
      final float speed,
      final float jump,
      final float attack,
      final boolean sprint) {
    assertEquals(new LimbCost(speed, jump, attack, sprint), LimbCosts.DEFAULT.total(parse(losses)));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"ONE_LEG", "MAIN_ARM", "OFF_ARM", "BOTH_ARMS", "SILVER_LEG", "SILVER_ARM"})
  @DisplayName("a loss the table leaves out costs nothing")
  void leftOut(final LimbLoss loss) {
    assertEquals(LimbCost.NONE, new LimbCosts(Map.of()).total(List.of(loss)));
  }

  private static List<LimbLoss> parse(final String losses) {
    return Arrays.stream(losses.split(" "))
        .filter(name -> !name.isEmpty())
        .map(LimbLoss::valueOf)
        .toList();
  }
}
