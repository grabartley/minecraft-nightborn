package com.grahambartley.nightborn.formview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FormViewReachTest {

  @ParameterizedTest(name = "near {0}, far {1}: loads {2}")
  @CsvSource({
    "4, 14, true",
    "0, 1, true",
    "14, 14, false",
    "14, 4, false",
    "-1, 4, false",
    "4, 300, false"
  })
  @DisplayName("a reach fades from near to far, so far must lie past near and within range")
  void loads(final float near, final float far, final boolean loads) {
    assertEquals(
        loads,
        FormViewReach.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString("{\"near\":" + near + ",\"far\":" + far + "}"))
            .isSuccess());
  }
}
