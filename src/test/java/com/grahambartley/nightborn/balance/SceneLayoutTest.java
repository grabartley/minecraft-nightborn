package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.balance.SceneLayout.Cell;
import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class SceneLayoutTest {

  @ParameterizedTest(name = "{0} at {1},{2},{3} is {4}")
  @CsvSource({
    "OPEN, 0, 0, 0, FLOOR",
    "OPEN, 0, 3, 0, AIR",
    "OPEN, 11, 3, 0, WALL",
    "OPEN, 0, 3, 11, WALL",
    "OPEN, 0, 6, 0, WALL",
    "OPEN, 0, 6, -8, WALL",
    "OPEN, 0, 3, -14, AIR",
    "PREPARED, 0, 6, -8, WALL",
    "SUNLIGHT, 0, 6, -8, AIR",
    "SUNLIGHT, 0, 6, -4, AIR",
    "SUNLIGHT, 0, 6, -3, WALL",
    "SUNLIGHT, 11, 3, -8, WALL",
    "HOUSE, 5, 2, 5, AIR",
    "HOUSE, 5, 4, 5, WALL",
    "HOUSE, 5, 5, 5, AIR",
    "HOUSE, 0, 1, 3, WALL",
    "HOUSE, 0, 1, 5, AIR",
    "HOUSE, 0, 2, -6, AIR",
    "HOUSE, 0, 3, 5, WALL",
    "HOUSE, 3, 1, 0, WALL",
    "HOUSE, -6, 1, 0, AIR",
    "HOUSE, 4, 1, -11, AIR",
    "HOUSE, 5, 2, -11, AIR",
    "HOUSE, 6, 1, -11, WALL",
    "HOUSE, -4, 1, -11, WALL",
    "HOUSE, 4, 1, 11, WALL",
    "HOUSE, 4, 1, -14, AIR",
    "HOUSE, 4, 1, -17, WALL",
    "HOUSE, 11, 3, -14, WALL",
    "HOUSE, -11, 6, -12, WALL",
    "HOUSE, 12, 1, -14, AIR",
    "HOUSE, 11, 1, -17, WALL",
    "HOUSE, -11, 1, -17, WALL",
    "HOUSE, 4, 1, -12, AIR",
    "HOUSE, 5, 2, -12, AIR",
    "OPEN, 0, 3, -17, AIR",
    "PREPARED, 11, 3, -14, AIR",
    "PREPARED, 0, 1, -17, AIR",
    "SUNLIGHT, 11, 3, -14, AIR"
  })
  void cell(final Scene scene, final int x, final int y, final int z, final Cell want) {
    assertEquals(want, SceneLayout.cell(scene, x, y, z));
  }

  @ParameterizedTest(name = "every fighter in {0} spawns on open floor inside the scene")
  @EnumSource(Scene.class)
  void spotsAreOpen(final Scene scene) {
    for (final int size : new int[] {1, 3, 5}) {
      for (int i = 0; i < size; i++) {
        open(scene, SceneLayout.vampireSpot(scene, i, size));
        open(scene, SceneLayout.hunterSpot(scene, i, size));
      }
    }
    final SceneLayout.Home home = SceneLayout.home(scene);
    assertEquals(Cell.AIR, SceneLayout.cell(scene, home.x(), home.y(), home.z()));
  }

  private static void open(final Scene scene, final SceneLayout.Spot spot) {
    final int x = (int) Math.floor(spot.x());
    final int z = (int) Math.floor(spot.z());
    assertEquals(Cell.FLOOR, SceneLayout.cell(scene, x, 0, z), "floor under " + spot);
    assertEquals(Cell.AIR, SceneLayout.cell(scene, x, 1, z), "feet at " + spot);
    assertEquals(Cell.AIR, SceneLayout.cell(scene, x, 2, z), "head at " + spot);
    assertTrue(x >= SceneLayout.MIN_X && x <= SceneLayout.MAX_X, "inside at " + spot);
  }

  @ParameterizedTest(name = "{0} puts vampires {1} and hunters {2} along z")
  @CsvSource({"OPEN, 7.5, -6.5", "PREPARED, 9.5, -6.5", "SUNLIGHT, 7.5, -6.5", "HOUSE, 7.5, -13.5"})
  void sides(final Scene scene, final double vampires, final double hunters) {
    assertEquals(vampires, SceneLayout.vampireSpot(scene, 0, 1).z(), 1e-9);
    assertEquals(hunters, SceneLayout.hunterSpot(scene, 0, 1).z(), 1e-9);
  }

  @ParameterizedTest(name = "hunters in {0} are sent to a place: {1}")
  @CsvSource({"OPEN, false", "PREPARED, false", "SUNLIGHT, false", "HOUSE, true"})
  void sentTo(final Scene scene, final boolean sent) {
    assertEquals(
        sent ? Optional.of(SceneLayout.home(Scene.HOUSE)) : Optional.empty(),
        SceneLayout.sentTo(scene));
  }

  @ParameterizedTest(name = "a chase of {0} with rounds {1} apart looks {2} blocks")
  @CsvSource({"16, 64, 16", "32, 64, 32", "64, 64, 32", "256, 64, 32", "64, 200, 64"})
  void chase(final int configured, final int spacing, final int want) {
    assertEquals(want, SceneLayout.chase(configured, spacing));
  }
}
