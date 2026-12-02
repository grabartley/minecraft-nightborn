package com.grahambartley.nightborn.village;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.mob.ShippedClips;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class MendingRiteTest {

  private static final MendingRite RITE =
      new MendingRite(UUID.randomUUID(), UUID.randomUUID(), BodyPart.RIGHT_ARM, 160L);

  @ParameterizedTest(
      name = "player {0}, cleric {1}, {2} away, missing {3}, vampire {4}, apple {5}, at {6}: {7}")
  @CsvSource({
    "true, true, 2.0, true, false, true, 100, PRAY",
    "true, true, 2.0, true, false, false, 100, PRAY",
    "true, true, 2.0, true, false, true, 159, PRAY",
    "true, true, 2.0, true, false, true, 160, MEND",
    "true, true, 6.0, true, false, true, 160, MEND",
    "true, true, 2.0, true, false, false, 160, NO_APPLE",
    "true, true, 6.5, true, false, true, 120, BREAK",
    "true, false, 0.0, true, false, true, 120, BREAK",
    "true, true, 2.0, false, false, true, 120, BREAK",
    "true, true, 2.0, true, true, true, 120, BREAK",
    "false, true, 2.0, true, false, true, 160, DROP"
  })
  @DisplayName(
      "the rite prays until its time and mends for the apple, and a rite broken before then,"
          + " by logging out or dying too, ends before any apple is taken")
  void step(
      final boolean playerHere,
      final boolean clericHere,
      final double distance,
      final boolean stillMissing,
      final boolean vampire,
      final boolean hasApple,
      final long now,
      final MendingRite.Step expected) {
    assertEquals(
        expected,
        RITE.step(playerHere, clericHere, distance, stillMissing, vampire, hasApple, now));
  }

  @ParameterizedTest(
      name = "adult cleric {0}, apple {1}, vampire {2}, busy {3}, mendable {4}, silver {5}: {6}")
  @CsvSource({
    "true, true, false, false, true, false, BEGIN",
    "true, true, false, false, true, true, BEGIN",
    "true, true, false, false, false, false, PASS",
    "true, true, false, false, false, true, SILVER_FIRST",
    "true, true, false, true, true, false, BUSY",
    "true, true, true, false, true, false, REFUSE",
    "true, false, true, false, true, false, PASS",
    "false, true, false, false, true, false, PASS",
    "false, true, true, false, true, true, PASS"
  })
  @DisplayName(
      "an adult cleric begins the rite for a human holding a golden apple with a closed limb"
          + " wound, refuses a vampire, asks for silver to come off first and runs one rite at a time")
  void offer(
      final boolean adultCleric,
      final boolean holdsApple,
      final boolean vampire,
      final boolean busy,
      final boolean mendable,
      final boolean silver,
      final MendingRite.Offer expected) {
    assertEquals(
        expected, MendingRite.offer(adultCleric, holdsApple, vampire, busy, mendable, silver));
  }

  static Stream<Arguments> clips() {
    return Stream.of(
        Arguments.of(MendingRite.KNEEL, MendingRite.TICKS), Arguments.of(MendingRite.RISE, 10));
  }

  @ParameterizedTest(name = "{0} lasts at least {1} ticks")
  @MethodSource("clips")
  @DisplayName("the kneel outlasts the rite, so the player never stands before the limb is back")
  void clipsCoverTheRite(final String clip, final int ticks) {
    final double seconds = ShippedClips.seconds("player", clip);
    assertTrue(seconds * 20.0 >= ticks, clip + " is " + seconds + "s");
  }
}
