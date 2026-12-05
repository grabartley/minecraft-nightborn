package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FinishingTest {

  private static final UUID VAMPIRE = UUID.fromString("00000000-0000-0000-0000-000000000001");
  private static final UUID OTHER = UUID.fromString("00000000-0000-0000-0000-000000000002");

  @ParameterizedTest(name = "hit at {0}: gives up {1}, declines after {2}")
  @CsvSource({
    "'', false, false",
    "'10', false, false",
    "'10 10 10', false, false",
    "'10 20', true, true",
    "'10 20 30', true, true"
  })
  @DisplayName("a hunter going to stake gives up after it is hit twice on the way, and declines")
  void hits(final String hits, final boolean givesUp, final boolean declines) {
    final Finishing finishing = new Finishing();
    finishing.begin(VAMPIRE, 0);
    if (!hits.isBlank()) {
      for (final String at : hits.split(" ")) {
        finishing.tick(Integer.parseInt(at));
      }
    }
    assertEquals(givesUp, finishing.givesUp(2));
    finishing.end(2);
    assertEquals(declines, finishing.declines(VAMPIRE));
    assertEquals(false, finishing.declines(OTHER));
  }

  @ParameterizedTest(name = "still down {0}: declines {1}")
  @CsvSource({"true, true", "false, false"})
  @DisplayName("a hunter forgets a vampire it gave up on once that vampire is no longer down")
  void forget(final boolean stillDown, final boolean declines) {
    final Finishing finishing = new Finishing();
    finishing.begin(VAMPIRE, 0);
    finishing.tick(5);
    finishing.tick(6);
    finishing.end(2);
    finishing.forget(id -> stillDown);
    assertEquals(declines, finishing.declines(VAMPIRE));
  }

  @ParameterizedTest(name = "asked about {0}: on {1}")
  @CsvSource({
    "00000000-0000-0000-0000-000000000001, true",
    "00000000-0000-0000-0000-000000000002, false"
  })
  @DisplayName("a hunter is finishing only the vampire it set out to stake")
  void on(final UUID asked, final boolean on) {
    final Finishing finishing = new Finishing();
    finishing.begin(VAMPIRE, 0);
    assertEquals(on, finishing.on(asked));
    finishing.end(2);
    assertEquals(false, finishing.on(asked));
  }

  @ParameterizedTest(name = "give up after {0}: gives up {1}")
  @CsvSource({"0, false", "1, true", "3, false"})
  @DisplayName("giving up needs as many hits as the data says, and none never gives up")
  void giveUpHits(final int giveUpHits, final boolean givesUp) {
    final Finishing finishing = new Finishing();
    finishing.begin(VAMPIRE, 0);
    finishing.tick(4);
    assertEquals(givesUp, finishing.givesUp(giveUpHits));
  }
}
