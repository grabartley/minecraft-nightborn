package com.grahambartley.nightborn.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.config.BloodSettings;
import com.grahambartley.nightborn.config.CoreSettings;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoreBoostsTest {

  private static final CoreSettings SETTINGS = new CoreSettings(4, 16, 30, 20, 30, 20, 30, 15, 6);
  private static final BloodSettings BLOOD =
      new BloodSettings(30, 50, 100, 150, 60, 60, 10, 300, 10, 50, 50, 4, 8, 15, 60, 20, 3, 25);

  @ParameterizedTest(name = "empty hand {0}, night {1}, starving {2}, skill hands {3}")
  @CsvSource({
    "true, true, 0, 0, 4, -2.75, 0.2, 0.3",
    "true, false, 0, 0, 4, -2.75, 0, 0",
    "false, true, 0, 0, 0, 0, 0.2, 0.3",
    "false, false, 0, 0, 0, 0, 0, 0",
    "true, true, 25, 0, 3.5, -2.75, 0.1, 0.15",
    "true, true, 50, 0, 3, -2.75, 0, 0",
    "true, true, 100, 0, 2, -2.75, 0, 0",
    "true, false, 0, 2, 6, -2.75, 0, 0",
    "true, false, 50, 2, 4.5, -2.75, 0, 0",
    "false, false, 0, 2, 0, 0, 0, 0"
  })
  void boosts(
      final boolean emptyHand,
      final boolean night,
      final int starving,
      final double skillHands,
      final double hands,
      final double pace,
      final double speed,
      final double jump) {
    final CoreBoosts boosts =
        CoreBoosts.of(SETTINGS, BLOOD, emptyHand, night, starving, skillHands);
    assertEquals(1.0, boosts.maxHealthMultiplier(), 0.0001);
    assertEquals(hands, boosts.bareHandDamage(), 0.0001);
    assertEquals(pace, boosts.bareHandSpeed(), 0.0001);
    assertEquals(speed, boosts.speedMultiplier(), 0.0001);
    assertEquals(jump, boosts.jumpMultiplier(), 0.0001);
  }

  @ParameterizedTest(name = "a strike every {0} ticks -> {1} a second")
  @CsvSource({"16, 1.25", "20, 1.0", "4, 5.0", "40, 0.5", "0, 20.0"})
  @DisplayName("a strike every so many ticks is that many strikes a second")
  void strikesPerSecond(final int ticks, final double perSecond) {
    assertEquals(perSecond, CoreBoosts.strikesPerSecond(ticks), 0.0001);
  }
}
