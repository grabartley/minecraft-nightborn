package com.grahambartley.nightborn.client.censer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.censer.Incense;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class IncenseOverlayTest {

  @ParameterizedTest(name = "{0} left: {1} marks")
  @CsvSource({"60, 5", "13, 2", "1, 1", "0, 0"})
  @DisplayName("a censer shows marks for the incense it has left")
  void marks(final int left, final int marks) {
    assertEquals(marks, IncenseOverlay.marks(new Incense(left, 60)));
  }
}
