package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BeheadingMessageTest {

  @ParameterizedTest(name = "cut {0} at 100, now {1}, by anyone {2}: {3}")
  @CsvSource({
    "HEAD, 100, true, death.attack.nightborn.beheaded.player",
    "HEAD, 100, false, death.attack.nightborn.beheaded",
    "HEAD, 120, true, death.attack.nightborn.beheaded.player",
    "HEAD, 121, true, ",
    "RIGHT_ARM, 100, true, ",
    ", 100, true, "
  })
  @DisplayName("only a death on the blow that took the head is told as a beheading")
  void key(final BodyPart cut, final long now, final boolean byAnyone, final String key) {
    final BodyState body = cut == null ? BodyState.WHOLE : BodyState.WHOLE.cut(cut, 100L, 0);
    assertEquals(Optional.ofNullable(key), BeheadingMessage.key(body, now, byAnyone));
  }

  @ParameterizedTest(name = "head lost at {0}, arm at {1}: {2}")
  @CsvSource({"100, 50, death.attack.nightborn.beheaded", "50, 100, "})
  @DisplayName("an old head wound does not name a death that came from a newer cut")
  void newestCutDecides(final long headAt, final long armAt, final String key) {
    final BodyState body =
        headAt < armAt
            ? BodyState.WHOLE.cut(BodyPart.HEAD, headAt, 0).cut(BodyPart.RIGHT_ARM, armAt, 0)
            : BodyState.WHOLE.cut(BodyPart.RIGHT_ARM, armAt, 0).cut(BodyPart.HEAD, headAt, 0);
    assertEquals(Optional.ofNullable(key), BeheadingMessage.key(body, 100L, false));
  }
}
