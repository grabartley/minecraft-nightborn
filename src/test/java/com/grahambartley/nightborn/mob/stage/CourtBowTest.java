package com.grahambartley.nightborn.mob.stage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CourtBowTest {

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{} | true",
        "{\"reach\": 0.5} | false",
        "{\"ticks\": 5} | false",
        "{\"ticks\": 201} | false",
        "{\"cooldown_seconds\": 0} | false",
        "{\"clip\": \"talk\"} | true"
      })
  @DisplayName("a bow keeps its reach, length and cooldown within sensible bounds")
  void bounds(final String json, final boolean loads) {
    assertEquals(
        loads, CourtBow.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "{0}: {1} ticks, cooldown {2} ticks")
  @CsvSource(
      delimiter = '|',
      value = {"{} | 50 | 1800", "{\"ticks\": 30, \"cooldown_seconds\": 3} | 30 | 60"})
  @DisplayName("a bow lasts its ticks and its cooldown is read in seconds")
  void reads(final String json, final int ticks, final int cooldown) {
    final CourtBow bow =
        CourtBow.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    assertEquals(ticks, bow.ticks());
    assertEquals(cooldown, bow.cooldownTicks());
  }
}
