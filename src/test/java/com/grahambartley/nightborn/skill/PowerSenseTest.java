package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PowerSenseTest {

  @ParameterizedTest(name = "{0} is {1}")
  @CsvSource({"eyes, EYES", "voice, VOICE"})
  @DisplayName("each sense a power can work through reads from its data name")
  void reads(final String name, final PowerSense sense) {
    assertEquals(
        sense, PowerSense.CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive(name)).getOrThrow());
    assertEquals(name, sense.asString());
  }

  @ParameterizedTest(name = "\"{0}\"")
  @ValueSource(strings = {"EYES", "ears", "mouth", ""})
  @DisplayName("a sense the game does not know is refused")
  void refuses(final String name) {
    assertFalse(PowerSense.CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive(name)).isSuccess());
  }
}
