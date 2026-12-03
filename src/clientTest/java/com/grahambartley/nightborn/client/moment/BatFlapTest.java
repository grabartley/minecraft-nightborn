package com.grahambartley.nightborn.client.moment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BatFlapTest {

  @ParameterizedTest(name = "age {0}, offset {1} -> frame {2}")
  @CsvSource({
    "0, 0, 0",
    "1, 0, 0",
    "2, 0, 1",
    "4, 0, 2",
    "6, 0, 1",
    "8, 0, 0",
    "0, 2, 1",
    "7, 3, 1",
    "0, -2, 1"
  })
  @DisplayName("wings beat down and back up every eight ticks, each bat on its own offset")
  void frame(final int age, final int offset, final int frame) {
    assertEquals(frame, BatFlap.frame(age, offset));
  }
}
