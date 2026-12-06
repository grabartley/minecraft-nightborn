package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SmokeRuleTest {

  @ParameterizedTest(
      name = "radius {0}, ticks {1}, strength {2}, linger {3}, limit {4}, swings {5}: {6}")
  @CsvSource({
    "1.25, 80, 25, 20, 3, 60, true",
    "0.25, 1, 1, 1, 1, 1, true",
    "8.0, 1200, 100, 1200, 16, 1000, true",
    "0.1, 80, 25, 20, 3, 60, false",
    "1.25, 0, 25, 20, 3, 60, false",
    "1.25, 80, 101, 20, 3, 60, false",
    "1.25, 80, 25, 20, 0, 60, false",
    "1.25, 80, 25, 20, 3, 0, false"
  })
  @DisplayName("smoke data reads inside its bounds and refuses anything outside them")
  void bounds(
      final double radius,
      final int ticks,
      final int strength,
      final int linger,
      final int limit,
      final int swings,
      final boolean reads) {
    final String json =
        "{\"smoke_radius\":%s,\"smoke_ticks\":%d,\"smoke_strength\":%d,\"smoke_linger_ticks\":%d,\"smoke_limit\":%d,\"incense_swings\":%d}"
            .formatted(radius, ticks, strength, linger, limit, swings);
    final var parsed = SmokeRule.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json));
    assertEquals(reads, parsed.result().isPresent());
    parsed
        .result()
        .ifPresent(
            rule ->
                assertEquals(new SmokeRule(radius, ticks, strength, linger, limit, swings), rule));
  }
}
