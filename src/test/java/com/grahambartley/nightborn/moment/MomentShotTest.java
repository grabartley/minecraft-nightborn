package com.grahambartley.nightborn.moment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MomentShotTest {

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"at\": 0.5, \"bearing\": 90, \"pitch\": 10, \"distance\": 3} | true",
        "{\"at\": 1.5, \"bearing\": 90, \"pitch\": 10, \"distance\": 3} | false",
        "{\"at\": 0.5, \"bearing\": 90, \"pitch\": 90, \"distance\": 3} | false",
        "{\"at\": 0.5, \"bearing\": 90, \"pitch\": 10, \"distance\": 0} | false",
        "{\"at\": 0.5, \"bearing\": 90, \"pitch\": 10} | false"
      })
  @DisplayName("a shot stays outside the player's head and never looks straight down")
  void parsing(final String json, final boolean valid) {
    assertEquals(
        valid, MomentShot.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {"{\"at\": 0.5, \"bearing\": 90, \"pitch\": 10, \"distance\": 3}"})
  @DisplayName("a shot that names no lift or lead looks at the player's eyes")
  void defaults(final String json) {
    final MomentShot shot =
        MomentShot.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    assertEquals(0.0F, shot.lift());
    assertEquals(0.0F, shot.ahead());
  }
}
