package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PowerBodyTest {

  private static DataResult<PowerBody> parse(final String json) {
    return PowerBody.CODEC.codec().parse(JsonOps.INSTANCE, JsonParser.parseString(json));
  }

  @ParameterizedTest(name = "{0}: clip {1}, needs a head {2}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{} | | false",
        "{\"clip\":\"gaze\"} | gaze | false",
        "{\"clip\":\"gaze\",\"needs\":[\"eyes\"]} | gaze | true",
        "{\"needs\":[\"voice\"]} | | true",
        "{\"needs\":[\"eyes\",\"voice\"]} | | true",
        "{\"needs\":[]} | | false"
      })
  @DisplayName("a power reads its clip and the senses it works through")
  void reads(final String json, final String clip, final boolean needsAHead) {
    final PowerBody body = parse(json).getOrThrow();
    assertEquals(Optional.ofNullable(clip), body.clip());
    assertEquals(needsAHead, body.needsAHead());
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(
      strings = {
        "{\"needs\":[\"eyes\",\"eyes\"]}",
        "{\"needs\":[\"nose\"]}",
        "{\"needs\":\"eyes\"}"
      })
  @DisplayName("a repeated or unknown sense is refused when the data loads")
  void refuses(final String json) {
    assertFalse(parse(json).isSuccess());
  }
}
