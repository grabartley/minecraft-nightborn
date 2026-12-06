package com.grahambartley.nightborn.censer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class IncenseTest {

  @ParameterizedTest(name = "{0} of {1}: burning {2}, takes charcoal {3}")
  @CsvSource({
    "60, 60, true, false",
    "1, 60, true, false",
    "0, 60, false, true",
    "0, 0, false, true"
  })
  @DisplayName("a censer burns while incense is left and takes charcoal only when it is out")
  void burning(final int left, final int full, final boolean burning, final boolean takes) {
    final Incense incense = new Incense(left, full);
    assertEquals(burning, incense.burning());
    assertEquals(takes, incense.takesCharcoal());
  }

  @ParameterizedTest(name = "{0} swings: {1} left")
  @CsvSource({"1, 59", "30, 30", "59, 1", "60, 0", "61, 0"})
  @DisplayName("sixty swings use one charge, and a spent censer stays spent")
  void sixtySwingsToACharge(final int swings, final int left) {
    Incense incense = Incense.full(60);
    for (int swing = 0; swing < swings; swing++) {
      incense = incense.burn();
    }
    assertEquals(new Incense(left, 60), incense);
  }

  @ParameterizedTest(name = "{0} of {1}: {2} marks")
  @CsvSource({"60, 60, 5", "48, 60, 4", "49, 60, 5", "1, 60, 1", "0, 60, 0", "0, 0, 0"})
  @DisplayName("the marks under the slot round the charge left up to fifths")
  void marks(final int left, final int full, final int marks) {
    assertEquals(marks, new Incense(left, full).marks());
  }

  @ParameterizedTest(name = "{0} of {1} reads as {2} of {3}")
  @CsvSource({"70, 60, 60, 60", "-3, 60, 0, 60", "5, -1, 0, 0"})
  @DisplayName("a charge never holds more than full or less than nothing")
  void clamped(final int left, final int full, final int keptLeft, final int keptFull) {
    assertEquals(new Incense(keptLeft, keptFull), new Incense(left, full));
  }
}
