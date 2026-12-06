package com.grahambartley.nightborn.guild.build;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class HunterDefenceTest {

  private static final String SHIPPED_JSON =
      "{\"threat_memory_ticks\": 100, \"threat_near_player\": 12}";

  @ParameterizedTest(name = "remembers {0} ticks, near within {1} blocks")
  @CsvSource({"100, 12"})
  @DisplayName("the shipped data and the plain fallback both hold five seconds and 12 blocks")
  void shipped(final int ticks, final float near) {
    final HunterDefence shipped = HunterBuildFixtures.build().defence();
    assertEquals(ticks, shipped.threatMemoryTicks());
    assertEquals(near, shipped.threatNearPlayer());
    assertEquals(shipped, HunterDefence.PLAIN);
  }

  @ParameterizedTest(name = "{0} {1}: loads {2}")
  @CsvSource({
    "threat_memory_ticks, 100, true",
    "threat_memory_ticks, 101, false",
    "threat_memory_ticks, -1, false",
    "threat_near_player, 32, true",
    "threat_near_player, 33, false",
    "threat_near_player, -1, false"
  })
  @DisplayName(
      "defence numbers stay within the 5 seconds a creature remembers its attacker, and 32 blocks")
  void bounds(final String key, final String value, final boolean loads) {
    final JsonObject json = JsonParser.parseString(SHIPPED_JSON).getAsJsonObject();
    json.add(key, JsonParser.parseString(value));
    assertEquals(loads, loads(json));
  }

  @ParameterizedTest(name = "without {0}")
  @CsvSource({"threat_memory_ticks", "threat_near_player"})
  @DisplayName("both defence numbers are required")
  void required(final String key) {
    final JsonObject json = JsonParser.parseString(SHIPPED_JSON).getAsJsonObject();
    json.remove(key);
    assertEquals(false, loads(json));
  }

  private static boolean loads(final JsonObject json) {
    return HunterDefence.MAP_CODEC.codec().parse(JsonOps.INSTANCE, json).isSuccess();
  }
}
