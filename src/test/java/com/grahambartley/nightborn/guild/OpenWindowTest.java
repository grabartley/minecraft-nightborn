package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OpenWindowTest {

  @ParameterizedTest(name = "wait {0}, tool {1}, held {2}, down {3}, at {4}, spent {5}: opens {6}")
  @CsvSource({
    "40, true, false, false, 5, false, true",
    "40, true, false, false, 6, false, true",
    "40, true, false, false, 6.1, false, false",
    "40, false, false, false, 5, false, false",
    "40, true, true, false, 5, false, false",
    "40, true, false, true, 5, false, false",
    "40, true, false, false, 5, true, false",
    "0, true, false, false, 5, false, false"
  })
  @DisplayName(
      "a hunter with a window tool ready waits for a wind-up only when its foe is close, free and"
          + " it has not just waited in vain, and an Initiate never does")
  void opens(
      final int waitTicks,
      final boolean toolReady,
      final boolean held,
      final boolean down,
      final double distance,
      final boolean spent,
      final boolean opens) {
    assertEquals(opens, OpenWindow.opens(waitTicks, toolReady, held, down, distance, 6.0F, spent));
  }

  @ParameterizedTest(name = "{0} of {1} ticks, tool {2}, held {3}, down {4}: holds {5}")
  @CsvSource({
    "0, 40, true, false, false, true",
    "39, 40, true, false, false, true",
    "40, 40, true, false, false, false",
    "10, 40, false, false, false, false",
    "10, 40, true, true, false, false",
    "10, 40, true, false, true, false"
  })
  @DisplayName(
      "the hunter holds its guard until the wait runs out, the tool is used, or the foe is held"
          + " or down")
  void holds(
      final int ticks,
      final int waitTicks,
      final boolean toolReady,
      final boolean held,
      final boolean down,
      final boolean holds) {
    assertEquals(holds, OpenWindow.holds(ticks, waitTicks, toolReady, held, down));
  }

  @ParameterizedTest(name = "{0} of {1} ticks: spent {2}")
  @CsvSource({"40, 40, true", "39, 40, false", "50, 40, true"})
  @DisplayName("a wait that runs its full length is spent")
  void spentAfter(final int ticks, final int waitTicks, final boolean spent) {
    assertEquals(spent, OpenWindow.spentAfter(ticks, waitTicks));
  }

  @ParameterizedTest(name = "spent {0}, tool {1}, foe at {2}: still spent {3}")
  @CsvSource({
    "true, true, 5, true",
    "true, false, 5, false",
    "true, true, 7, false",
    "false, true, 5, false",
    "false, false, 7, false"
  })
  @DisplayName("a spent wait is freed once the hunter uses its window tool or its foe draws off")
  void stillSpent(
      final boolean spent, final boolean toolReady, final double distance, final boolean still) {
    assertEquals(still, OpenWindow.stillSpent(spent, toolReady, distance, 6.0F));
  }

  @ParameterizedTest(name = "wait {0}, held {1}, down {2}, foe at {3}: near {4}")
  @CsvSource({
    "40, false, false, 6, true",
    "40, false, false, 6.5, false",
    "40, true, false, 3, false",
    "40, false, true, 3, false",
    "0, false, false, 3, false"
  })
  @DisplayName(
      "a hunter only thinks of waiting for a foe inside six blocks that is neither held nor down")
  void near(
      final int waitTicks,
      final boolean held,
      final boolean down,
      final double distance,
      final boolean near) {
    assertEquals(near, OpenWindow.near(waitTicks, held, down, distance, 6.0F));
  }

  @ParameterizedTest(name = "spent {0}, foe at {1}: still spent {2}")
  @CsvSource({"true, 5, true", "true, 7, false", "false, 5, false"})
  @DisplayName("a spent wait is freed once the foe draws off")
  void spentWhileNear(final boolean spent, final double distance, final boolean still) {
    assertEquals(still, OpenWindow.spentWhileNear(spent, distance, 6.0F));
  }
}
