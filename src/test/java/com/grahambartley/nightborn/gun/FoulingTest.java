package com.grahambartley.nightborn.gun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FoulingTest {

  private static final Fouling PISTOL = Fouling.of(10, 8, 6, 0);

  @ParameterizedTest(name = "shot {0}: {1}")
  @CsvSource({
    "0, CLEAN",
    "1, CLEAN",
    "10, CLEAN",
    "11, FOULED",
    "18, FOULED",
    "19, CHOKED",
    "40, CHOKED"
  })
  @DisplayName("ten shots are clean, the next eight fouled, and the rest choked")
  void stages(final int shots, final Fouling.Stage stage) {
    assertEquals(stage, PISTOL.stage(shots));
  }

  @ParameterizedTest(name = "Clean Bore {0}: clean to {1}, fouled for {2}")
  @CsvSource({"0, 10, 8", "1, 12, 10", "2, 14, 11", "3, 16, 13", "-1, 10, 8"})
  @DisplayName("each level of Clean Bore gives a fifth more shots before each stage")
  void cleanBore(final int level, final int clean, final int fouled) {
    final Fouling fouling = Fouling.of(10, 8, 6, level);
    assertEquals(clean, fouling.cleanShots());
    assertEquals(fouled, fouling.fouledShots());
    assertEquals(6, fouling.chokedShots());
  }

  @ParameterizedTest(name = "shot {0} at {1}%: {2}")
  @CsvSource({
    "10, 33, 1.0",
    "11, 33, 1.04125",
    "14, 33, 1.165",
    "18, 33, 1.33",
    "30, 33, 1.33",
    "18, 0, 1.0",
    "18, 100, 2.0"
  })
  @DisplayName("a fouled reload grows evenly to the penalty at the last fouled shot")
  void reloadStretch(final int shots, final int percent, final double stretch) {
    assertEquals(stretch, PISTOL.reloadStretch(shots, percent), 1.0E-9);
  }

  @ParameterizedTest(name = "next shot {0}, misfires {1}: {2}")
  @CsvSource({
    "18, true, 0.0",
    "19, true, 0.1",
    "20, true, 0.2",
    "24, true, 0.6",
    "40, true, 0.6",
    "19, false, 0.0",
    "40, false, 0.0"
  })
  @DisplayName(
      "a choked gun misfires from 10% and 10 points a shot to 60%, unless misfires are off")
  void misfireChance(final int nextShot, final boolean misfires, final double chance) {
    assertEquals(chance, PISTOL.misfireChance(nextShot, 10, 10, misfires), 1.0E-9);
  }

  @ParameterizedTest(name = "start {0}, step {1}, shot {2}: {3}")
  @CsvSource({"50, 30, 19, 0.5", "50, 30, 21, 1.0", "0, 0, 24, 0.0", "100, 0, 19, 1.0"})
  @DisplayName("the misfire start and step come from the settings and never pass certainty")
  void misfireSettings(final int start, final int step, final int nextShot, final double chance) {
    assertEquals(chance, PISTOL.misfireChance(nextShot, start, step, true), 1.0E-9);
  }

  @ParameterizedTest(name = "{0} shots: {1}")
  @CsvSource({"0, 0.0", "12, 0.5", "24, 1.0", "50, 1.0"})
  @DisplayName("the fouling bar fills over all three stages")
  void share(final int shots, final double share) {
    assertEquals(share, PISTOL.share(shots), 1.0E-9);
  }
}
