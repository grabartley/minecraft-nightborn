package com.grahambartley.nightborn.mob.stage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StageRecoveryTest {

  @ParameterizedTest(name = "{0}: loads {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{} | true",
        "{\"recover_below\": 100} | true",
        "{\"recover_below\": 101} | false",
        "{\"recover_gain\": -1} | false",
        "{\"recover_seconds\": 60} | true",
        "{\"recover_seconds\": 61} | false",
        "{\"recover_rest_seconds\": 61} | false",
        "{\"recover_near\": 48} | true",
        "{\"recover_far\": 49} | false",
        "{\"recover_clear\": -1} | false"
      })
  @DisplayName("recovery numbers stay within a whole health bar, a minute and 48 blocks")
  void bounds(final String json, final boolean loads) {
    assertEquals(
        loads,
        StageRecovery.MAP_CODEC
            .codec()
            .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
            .isSuccess());
  }

  @ParameterizedTest(name = "{0}: recovers {1}")
  @CsvSource(
      delimiter = '|',
      value = {"{} | false", "{\"recover_seconds\": 6} | true", "{\"recover_below\": 50} | false"})
  @DisplayName("a stage breaks off to recover only when it gives recovering some time")
  void recovers(final String json, final boolean recovers) {
    assertEquals(
        recovers,
        StageRecovery.MAP_CODEC
            .codec()
            .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
            .getOrThrow()
            .recovers());
  }
}
