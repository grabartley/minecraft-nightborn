package com.grahambartley.nightborn.trap;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrapArmingTest {

  private static TrapArming read(final String json) {
    return TrapArming.MAP_CODEC
        .codec()
        .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
        .getOrThrow();
  }

  @ParameterizedTest(name = "{0}, vampire near {1}: arms in {2}")
  @CsvSource(
      delimiter = ';',
      value = {
        "{\"arm_ticks\":40,\"rushed_arm_ticks\":10,\"rushed_within\":4}; true; 10",
        "{\"arm_ticks\":40,\"rushed_arm_ticks\":10,\"rushed_within\":4}; false; 40",
        "{\"arm_ticks\":40}; true; 40",
        "{\"arm_ticks\":40,\"rushed_arm_ticks\":10}; true; 40",
        "{}; true; 0"
      })
  @DisplayName("a trap arms faster only when it says so and a vampire is close")
  void ticks(final String json, final boolean vampireNear, final int ticks) {
    assertEquals(ticks, read(json).ticks(vampireNear));
  }

  @ParameterizedTest(name = "{0}: rushes {1}")
  @CsvSource(
      delimiter = ';',
      value = {
        "{\"arm_ticks\":40,\"rushed_arm_ticks\":10,\"rushed_within\":4}; true",
        "{\"arm_ticks\":40,\"rushed_within\":4}; false",
        "{\"arm_ticks\":40,\"rushed_arm_ticks\":10}; false"
      })
  @DisplayName("a trap rushes its arming only with both a time and a reach")
  void rushes(final String json, final boolean rushes) {
    assertEquals(rushes, read(json).rushes());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = ';',
      value = {"{\"arm_ticks\":401}", "{\"rushed_arm_ticks\":-1}", "{\"rushed_within\":17}"})
  @DisplayName("an arming time or reach out of bounds is refused")
  void refuses(final String json) {
    assertEquals(
        true,
        TrapArming.MAP_CODEC
            .codec()
            .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
            .isError());
  }
}
