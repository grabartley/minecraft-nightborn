package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.balance.Band.Unit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BandTest {

  @ParameterizedTest(name = "{0} {1} to {2} holds {3}: {4}")
  @CsvSource({
    "between, 0.45, 0.55, 0.45, true",
    "between, 0.45, 0.55, 0.55, true",
    "between, 0.45, 0.55, 0.56, false",
    "under, 0, 0.45, 0.4499, true",
    "under, 0, 0.45, 0.45, false",
    "atLeast, 3, 0, 3.0, true",
    "atLeast, 3, 0, 2.99, false"
  })
  void contains(
      final String kind,
      final double low,
      final double high,
      final double value,
      final boolean want) {
    final Band band =
        switch (kind) {
          case "under" -> Band.under(high, Unit.SHARE);
          case "atLeast" -> Band.atLeast(low, Unit.COUNT);
          default -> Band.between(low, high, Unit.SHARE);
        };
    assertEquals(want, band.contains(value));
  }

  @ParameterizedTest(name = "{0} reads {1} and shows 0.5 as {2}")
  @CsvSource({
    "SHARE, 30% to 40%, 50%",
    "SECONDS, 0.3 s to 0.4 s, 0.5 s",
    "COUNT, 0.3 to 0.4, 0.5",
    "TIMES, 0.30x to 0.40x, 0.50x"
  })
  void text(final Unit unit, final String text, final String shown) {
    final Band band = Band.between(0.3, 0.4, unit);
    assertEquals(text, band.text());
    assertEquals(shown, band.format(0.5));
  }

  @ParameterizedTest(name = "open bands read {0}")
  @CsvSource({"under 45%", "3.0 or more"})
  void openText(final String text) {
    final Band band =
        text.startsWith("under") ? Band.under(0.45, Unit.SHARE) : Band.atLeast(3.0, Unit.COUNT);
    assertEquals(text, band.text());
  }
}
