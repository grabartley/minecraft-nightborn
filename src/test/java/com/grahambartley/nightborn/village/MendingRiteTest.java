package com.grahambartley.nightborn.village;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MendingRiteTest {

  private static final MendingRite RITE =
      new MendingRite(UUID.randomUUID(), UUID.randomUUID(), BodyPart.RIGHT_ARM, 160L);

  @ParameterizedTest(
      name = "player {0}, cleric {1}, {2} away, missing {3}, vampire {4}, at {5}: {6}")
  @CsvSource({
    "true, true, 2.0, true, false, 100, PRAY",
    "true, true, 2.0, true, false, 159, PRAY",
    "true, true, 2.0, true, false, 160, MEND",
    "true, true, 6.0, true, false, 160, MEND",
    "true, true, 6.5, true, false, 120, BREAK",
    "true, false, 0.0, true, false, 120, BREAK",
    "true, true, 2.0, false, false, 120, BREAK",
    "true, true, 2.0, true, true, 120, BREAK",
    "false, true, 2.0, true, false, 160, DROP"
  })
  @DisplayName("the rite prays until its time, then mends, and breaks if anything goes wrong")
  void step(
      final boolean playerHere,
      final boolean clericHere,
      final double distance,
      final boolean stillMissing,
      final boolean vampire,
      final long now,
      final MendingRite.Step expected) {
    assertEquals(expected, RITE.step(playerHere, clericHere, distance, stillMissing, vampire, now));
  }
}
