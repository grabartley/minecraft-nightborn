package com.grahambartley.nightborn.client.limb;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KeyHoldTest {

  @ParameterizedTest(name = "{0} over {1} ticks fires on {2}")
  @CsvSource({
    "3, 'XXXXX', '2'",
    "3, 'XX.XXX', '5'",
    "3, 'XXXXXXXX', '2'",
    "3, 'XXX.XXX', '2 6'",
    "3, 'XX.XX.', ''",
    "1, 'X.X', '0 2'"
  })
  @DisplayName(
      "a held key fires once when the hold reaches its length, and again only after a release")
  void tick(final int needed, final String presses, final String firedAt) {
    final KeyHold hold = new KeyHold(needed);
    final List<String> fired = new ArrayList<>();
    for (int tick = 0; tick < presses.length(); tick++) {
      if (hold.tick(presses.charAt(tick) == 'X')) {
        fired.add(String.valueOf(tick));
      }
    }
    assertEquals(firedAt, String.join(" ", fired));
  }
}
