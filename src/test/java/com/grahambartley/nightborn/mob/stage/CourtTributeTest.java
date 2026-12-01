package com.grahambartley.nightborn.mob.stage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.mob.ShippedClips;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CourtTributeTest {

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{} | true",
        "{\"blood\": 0} | false",
        "{\"blood\": 21} | false",
        "{\"reach\": 0.5} | false",
        "{\"reach\": 4.0} | true",
        "{\"give_clip\": \"talk\"} | true"
      })
  @DisplayName("the blood brought to a head and the reach to hand it over stay within bounds")
  void bounds(final String json, final boolean loads) {
    assertEquals(
        loads,
        CourtTribute.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "{0} rig")
  @CsvSource({"vampire", "vampire_lord"})
  @DisplayName("the default clips for handing blood over and taking it ship on every rig")
  void clipsShip(final String rig) {
    assertTrue(ShippedClips.of(rig).contains(CourtTribute.PLAIN.giveClip()));
    assertTrue(ShippedClips.of(rig).contains(CourtTribute.PLAIN.takeClip()));
  }
}
