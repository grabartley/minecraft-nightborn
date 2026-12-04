package com.grahambartley.nightborn.wheel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import net.minecraft.text.Text;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WheelChoiceTest {

  @ParameterizedTest(name = "shown {0}, there {1}, alive {2}, in reach {3} -> {4}")
  @CsvSource({
    "true, true, true, true, ACCEPTED",
    "false, true, true, true, UNKNOWN",
    "false, false, false, false, UNKNOWN",
    "true, false, false, false, GONE",
    "true, true, false, true, GONE",
    "true, true, false, false, GONE",
    "true, true, true, false, OUT_OF_REACH"
  })
  @DisplayName(
      "a choice counts only if it was shown, and its target is still there, alive and near")
  void of(
      final boolean shown,
      final boolean there,
      final boolean alive,
      final boolean inReach,
      final WheelChoice expected) {
    assertEquals(expected, WheelChoice.of(shown, there, alive, inReach));
  }

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({
    "ACCEPTED, ''",
    "UNKNOWN, ''",
    "GONE, nightborn.wheel.gone",
    "OUT_OF_REACH, nightborn.wheel.out_of_reach",
    "BUSY, nightborn.wheel.busy"
  })
  @DisplayName("every refused choice the player made tells them why, and an accepted one is quiet")
  void line(final WheelChoice choice, final String key) {
    final Text name = Text.literal("Jadwiga");
    assertEquals(
        key.isEmpty() ? Optional.empty() : Optional.of(Text.translatable(key, name)),
        choice.line(name));
  }
}
