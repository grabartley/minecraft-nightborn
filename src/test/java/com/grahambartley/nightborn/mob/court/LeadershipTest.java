package com.grahambartley.nightborn.mob.court;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeadershipTest {

  @ParameterizedTest(name = "head {0}, court {1}, sworn to a player {2}: leads {3}")
  @CsvSource({
    "true, true, false, true",
    "false, true, false, false",
    "true, false, false, false",
    "true, true, true, false"
  })
  @DisplayName(
      "only a household head whose stage holds court leads, and never inside a player's house")
  void leads(final boolean head, final boolean court, final boolean sworn, final boolean leads) {
    assertEquals(leads, Leadership.leads(head, court, sworn));
  }

  @ParameterizedTest(name = "same home {0}, sworn {1}, {2} blocks away within {3}: led {4}")
  @CsvSource({
    "true, false, 5.0, 16, true",
    "true, false, 16.0, 16, true",
    "true, false, 16.5, 16, false",
    "false, false, 2.0, 16, false",
    "true, true, 2.0, 16, false"
  })
  @DisplayName(
      "a housemate is led by its own head while both are at home, and a player's house is not")
  void led(
      final boolean sameHome,
      final boolean sworn,
      final double distance,
      final int radius,
      final boolean led) {
    assertEquals(led, Leadership.led(sameHome, sworn, distance * distance, radius));
  }

  @ParameterizedTest(name = "leads {0}, court chance {1}, config chance {2}: {3}")
  @CsvSource({"true, 10, 50, 10", "false, 10, 50, 50", "false, 0, 0, 0", "true, 0, 100, 0"})
  @DisplayName(
      "a head that leads rarely leaves to hunt, and every other vampire keeps the configured chance")
  void outingChance(final boolean leads, final int court, final int config, final int chance) {
    assertEquals(chance, Leadership.outingChance(leads, court, config));
  }

  @ParameterizedTest(name = "court house {0}, check tick {1}, awake head here {2}: waits {3}")
  @CsvSource({
    "false, true, true, false",
    "false, false, false, false",
    "true, false, false, true",
    "true, true, true, true",
    "true, true, false, false"
  })
  @DisplayName(
      "a housemate waits for its head's orders, but rolls its own outing when he is asleep or away")
  void awaitsOrders(
      final boolean court, final boolean check, final boolean head, final boolean waits) {
    assertEquals(waits, Leadership.awaitsOrders(court, check, head));
  }
}
