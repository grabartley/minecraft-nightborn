package com.grahambartley.nightborn.mob.stage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StageBodyTest {

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{} | true",
        "{\"health\": 1.5, \"speed\": 0.2, \"damage\": 0.9} | true",
        "{\"health\": -0.9} | true",
        "{\"health\": -1.0} | false",
        "{\"damage\": 30.0} | true",
        "{\"damage\": 30.1} | false",
        "{\"sweeps\": true, \"beset\": 0.18} | true",
        "{\"beset\": 5.0} | true",
        "{\"beset\": 5.1} | false",
        "{\"beset\": -0.1} | false"
      })
  @DisplayName("each part of a stage's body scales between -0.9 and 30 times the base")
  void bounds(final String json, final boolean loads) {
    assertEquals(
        loads, StageBody.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {"{}", "{\"health\": 0, \"speed\": 0, \"damage\": 0}"})
  @DisplayName("a body that names nothing leaves the vampire as it is")
  void defaultsToSame(final String json) {
    assertEquals(
        StageBody.SAME,
        StageBody.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow());
  }

  @ParameterizedTest(name = "beset {0}, {1} foes on it: a blow lands at {2}")
  @CsvSource({
    "0.18, 1, 1.0",
    "0.18, 0, 1.0",
    "0.18, 2, 0.847458",
    "0.18, 4, 0.649351",
    "0.5, 3, 0.5",
    "0.0, 4, 1.0"
  })
  @DisplayName("each foe on it after the first cuts what a blow lands on a body that stands beset")
  void besetScale(final double beset, final int foes, final float scale) {
    assertEquals(scale, new StageBody(0.0, 0.0, 0.0, false, beset).besetScale(foes), 0.0001F);
  }

  @ParameterizedTest(name = "{0}: sweeps {1}")
  @CsvSource(
      delimiter = '|',
      value = {"{} | false", "{\"sweeps\": true} | true", "{\"sweeps\": false} | false"})
  @DisplayName("only a body that says so sweeps every foe in reach with a blow")
  void sweeps(final String json, final boolean sweeps) {
    assertEquals(
        sweeps,
        StageBody.CODEC
            .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
            .getOrThrow()
            .sweeps());
  }
}
