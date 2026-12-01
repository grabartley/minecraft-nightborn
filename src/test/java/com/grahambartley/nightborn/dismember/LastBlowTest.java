package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LastBlowTest {

  @ParameterizedTest(name = "recorded {0}, dealt {1}: {2}")
  @CsvSource({"6, 10, 6", "10, 10, 10", "0, 10, 0", ", 10, 10", ", 3.5, 3.5"})
  @DisplayName(
      "a blow counts what the body took after armour, or what was dealt if none is on record")
  void taken(final Float recorded, final float dealt, final float taken) {
    assertEquals(taken, LastBlow.taken(Optional.ofNullable(recorded), dealt));
  }
}
