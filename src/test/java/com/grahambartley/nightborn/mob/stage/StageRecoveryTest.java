package com.grahambartley.nightborn.mob.stage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StageRecoveryTest {

  private static final String ADULT =
      "{\"recover_below\": 50, \"recover_gain\": 15, \"recover_seconds\": 6,"
          + " \"recover_rest_seconds\": 8, \"recover_near\": 8, \"recover_far\": 12,"
          + " \"recover_clear\": 16}";

  private static JsonObject with(final String key, final int value) {
    final JsonObject json = JsonParser.parseString(ADULT).getAsJsonObject();
    json.addProperty(key, value);
    return json;
  }

  private static boolean loads(final JsonObject json) {
    return StageRecovery.MAP_CODEC.codec().parse(JsonOps.INSTANCE, json).isSuccess();
  }

  @ParameterizedTest(name = "{0} {1}: loads {2}")
  @CsvSource({
    "recover_below, 100, true",
    "recover_below, 101, false",
    "recover_gain, -1, false",
    "recover_seconds, 60, true",
    "recover_seconds, 61, false",
    "recover_rest_seconds, 61, false",
    "recover_near, 48, true",
    "recover_far, 49, false",
    "recover_clear, -1, false"
  })
  @DisplayName("recovery numbers stay within a whole health bar, a minute and 48 blocks")
  void bounds(final String key, final int value, final boolean loads) {
    assertEquals(loads, loads(with(key, value)));
  }

  @ParameterizedTest(name = "without {0}")
  @CsvSource({
    "recover_below",
    "recover_gain",
    "recover_seconds",
    "recover_rest_seconds",
    "recover_near",
    "recover_far",
    "recover_clear"
  })
  @DisplayName("recovery numbers that leave one out fail to load")
  void rejectsAMissingNumber(final String key) {
    final JsonObject json = JsonParser.parseString(ADULT).getAsJsonObject();
    json.remove(key);
    assertFalse(loads(json));
  }

  @ParameterizedTest(name = "recover for {0} seconds: recovers {1}")
  @CsvSource({"6, true", "0, false"})
  @DisplayName("a stage breaks off to recover only when it gives recovering some time")
  void recovers(final int seconds, final boolean recovers) {
    assertEquals(
        recovers,
        StageRecovery.MAP_CODEC
            .codec()
            .parse(JsonOps.INSTANCE, with("recover_seconds", seconds))
            .getOrThrow()
            .recovers());
  }
}
