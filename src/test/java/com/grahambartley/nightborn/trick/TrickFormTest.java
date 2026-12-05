package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrickFormTest {

  @ParameterizedTest(name = "{0} becomes {1}")
  @CsvSource({"SHORT, LONG", "LONG, SHORT"})
  @DisplayName("changing form swaps to the other one")
  void other(final TrickForm from, final TrickForm to) {
    assertEquals(to, from.other());
  }

  @ParameterizedTest(name = "{0} is saved as {1}")
  @CsvSource({"SHORT, short", "LONG, long"})
  @DisplayName("a form saves under its lower-case name and reads back")
  void roundTrips(final TrickForm form, final String name) {
    assertEquals(name, form.asString());
    assertEquals(
        form,
        TrickForm.CODEC
            .parse(
                JsonOps.INSTANCE, TrickForm.CODEC.encodeStart(JsonOps.INSTANCE, form).getOrThrow())
            .getOrThrow());
  }
}
