package com.grahambartley.nightborn.client.censer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.censer.Incense;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class IncenseOverlayTest {

  @ParameterizedTest(name = "censer {0}, {1} left: {2} marks")
  @CsvSource({"true, 60, 5", "true, 13, 2", "true, 0, 0", "false, 60, 0"})
  @DisplayName("only a censer shows marks for the incense it has left")
  void marks(final boolean censer, final int left, final int marks) {
    assertEquals(marks, IncenseOverlay.marks(censer, new Incense(left, 60)));
  }
}
