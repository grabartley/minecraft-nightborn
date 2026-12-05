package com.grahambartley.nightborn.trap;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FieldWeakeningTest {

  @ParameterizedTest(name = "{0}: refused {1}")
  @CsvSource(
      delimiter = ';',
      value = {
        "{\"source\":\"consecrated\",\"cue\":\"nightborn.faith.consecrated\"}; false",
        "{\"source\":\"consecrated\"}; true",
        "{\"cue\":\"nightborn.faith.consecrated\"}; true",
        "{\"source\":\"\",\"cue\":\"nightborn.faith.consecrated\"}; true",
        "{\"source\":\"consecrated\",\"cue\":\"nightborn.faith.consecrated\",\"strength\":25}; false",
        "{\"source\":\"consecrated\",\"cue\":\"nightborn.faith.consecrated\",\"strength\":0}; true",
        "{\"source\":\"consecrated\",\"cue\":\"nightborn.faith.consecrated\",\"strength\":101}; true"
      })
  @DisplayName("a weakening ground names the weakening it gives and the line a player reads")
  void reads(final String json, final boolean refused) {
    assertEquals(
        refused,
        FieldWeakening.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isError());
  }

  @ParameterizedTest(name = "{0}, raised crucifix {1}: weakens {2}")
  @CsvSource(
      delimiter = ';',
      value = {
        "{\"source\":\"consecrated\",\"cue\":\"c\",\"strength\":25}; 40; 25",
        "{\"source\":\"consecrated\",\"cue\":\"c\",\"strength\":25}; 64; 25",
        "{\"source\":\"consecrated\",\"cue\":\"c\"}; 40; 40",
        "{\"source\":\"consecrated\",\"cue\":\"c\"}; 64; 64"
      })
  @DisplayName("a ground with its own strength ignores faith, one without weakens as a crucifix")
  void strength(final String json, final int crucifix, final int strength) {
    assertEquals(
        strength,
        FieldWeakening.CODEC
            .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
            .getOrThrow()
            .strength(crucifix));
  }
}
