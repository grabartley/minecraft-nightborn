package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BeheadingMessageTest {

  @ParameterizedTest(name = "cut {0} at 100, now {1}, vampire {2}, by anyone {3}: {4}")
  @CsvSource({
    "HEAD, 100, false, true, death.attack.nightborn.beheaded.player",
    "HEAD, 100, false, false, death.attack.nightborn.beheaded",
    "HEAD, 120, false, true, death.attack.nightborn.beheaded.player",
    "HEAD, 121, false, true, ",
    "HEAD, 100, true, true, ",
    "RIGHT_ARM, 100, false, true, ",
    ", 100, false, true, "
  })
  @DisplayName(
      "only a human's death on the blow that took the head is told as a beheading, never a"
          + " vampire's stake or sun")
  void key(
      final BodyPart cut,
      final long now,
      final boolean vampire,
      final boolean byAnyone,
      final String key) {
    final BodyState body = cut == null ? BodyState.WHOLE : BodyState.WHOLE.cut(cut, 100L, 0);
    assertEquals(Optional.ofNullable(key), BeheadingMessage.key(body, now, vampire, byAnyone));
  }

  @ParameterizedTest(name = "head lost at {0}, arm at {1}: {2}")
  @CsvSource({"100, 50, death.attack.nightborn.beheaded", "50, 100, "})
  @DisplayName("an old head wound does not name a death that came from a newer cut")
  void newestCutDecides(final long headAt, final long armAt, final String key) {
    final BodyState body =
        headAt < armAt
            ? BodyState.WHOLE.cut(BodyPart.HEAD, headAt, 0).cut(BodyPart.RIGHT_ARM, armAt, 0)
            : BodyState.WHOLE.cut(BodyPart.RIGHT_ARM, armAt, 0).cut(BodyPart.HEAD, headAt, 0);
    assertEquals(Optional.ofNullable(key), BeheadingMessage.key(body, 100L, false, false));
  }
}
