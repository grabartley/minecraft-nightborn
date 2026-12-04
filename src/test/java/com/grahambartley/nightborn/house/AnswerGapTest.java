package com.grahambartley.nightborn.house;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AnswerGapTest {

  private static final UUID SPEAKER = UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final UUID OTHER = UUID.fromString("00000000-0000-0000-0000-000000000002");

  @ParameterizedTest(name = "spoke at {0}, asked again at {1} -> {2}")
  @CsvSource({
    "100, 100, false",
    "100, 101, false",
    "100, 159, false",
    "100, 160, true",
    "100, 1000, true",
    "100, 40, true"
  })
  @DisplayName("a vampire answers again only once the gap has passed, or the clock was reset")
  void speaks(final long first, final long again, final boolean answers) {
    final AnswerGap gap = new AnswerGap();
    gap.speaks(SPEAKER, first);
    assertEquals(answers, gap.speaks(SPEAKER, again));
  }

  @Test
  @DisplayName("one vampire's silence does not hush another")
  void eachSpeakerHasItsOwnGap() {
    final AnswerGap gap = new AnswerGap();
    gap.speaks(SPEAKER, 100);
    assertTrue(gap.speaks(OTHER, 101));
  }

  @Test
  @DisplayName("speakers whose gap has passed are forgotten")
  void forgetsTheQuiet() {
    final AnswerGap gap = new AnswerGap();
    gap.speaks(SPEAKER, 0);
    gap.speaks(OTHER, AnswerGap.TICKS);
    assertEquals(1, gap.remembered());
  }

  @Test
  @DisplayName("a stopped server leaves no vampire hushed")
  void forget() {
    final AnswerGap gap = new AnswerGap();
    gap.speaks(SPEAKER, 100);
    gap.forget();
    assertTrue(gap.speaks(SPEAKER, 101));
  }
}
