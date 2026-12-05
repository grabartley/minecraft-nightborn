package com.grahambartley.nightborn.guild.build;

import static com.grahambartley.nightborn.guild.build.HunterBuildFixtures.id;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class HunterDuellingTest {

  private static final HunterDuelling SHIPPED = HunterBuildFixtures.build().duelling();

  @ParameterizedTest(name = "{0}: waits {1} ticks")
  @CsvSource({"initiate, 0", "hunter, 30", "veteran, 50", "master, 50", "unknown, 0"})
  @DisplayName(
      "a Hunter waits a second and a half for a wind-up,"
          + " a Veteran and a Master two and a half, an Initiate never")
  void openWaitTicks(final String rank, final int ticks) {
    assertEquals(ticks, SHIPPED.openWaitTicks(Optional.of(id(rank))));
  }

  @ParameterizedTest(name = "no rank waits {0}")
  @CsvSource({"0"})
  @DisplayName("a hunter with no rank never waits for a wind-up")
  void noRank(final int ticks) {
    assertEquals(ticks, SHIPPED.openWaitTicks(Optional.empty()));
  }

  @ParameterizedTest(name = "within {0}, back to {1}, reload beyond {2}, give up after {3}")
  @CsvSource({"6, 4, 5, 2"})
  @DisplayName("the shipped numbers match the duelling rules")
  void shipped(final float within, final float distance, final float beyond, final int hits) {
    assertEquals(within, SHIPPED.openWithin());
    assertEquals(distance, SHIPPED.openDistance());
    assertEquals(beyond, SHIPPED.reloadBeyond());
    assertEquals(hits, SHIPPED.finishGiveUpHits());
  }

  private static final String SHIPPED_JSON =
      "{\"open_wait_ticks\": {\"nightborn:hunter\": 30}, \"open_within\": 6,"
          + " \"open_distance\": 4, \"reload_beyond\": 5, \"finish_give_up_hits\": 2}";

  private static boolean loads(final JsonObject json) {
    return HunterDuelling.MAP_CODEC.codec().parse(JsonOps.INSTANCE, json).isSuccess();
  }

  @ParameterizedTest(name = "{0} {1}: loads {2}")
  @CsvSource(
      delimiter = '|',
      value = {
        "open_wait_ticks | {\"nightborn:hunter\": 200} | true",
        "open_wait_ticks | {\"nightborn:hunter\": 201} | false",
        "open_within | 32 | true",
        "open_distance | 33 | false",
        "reload_beyond | -1 | false",
        "finish_give_up_hits | 21 | false"
      })
  @DisplayName("duelling numbers stay within ten seconds, 32 blocks and 20 hits")
  void bounds(final String key, final String value, final boolean loads) {
    final JsonObject json = JsonParser.parseString(SHIPPED_JSON).getAsJsonObject();
    json.add(key, JsonParser.parseString(value));
    assertEquals(loads, loads(json));
  }

  @ParameterizedTest(name = "without {0}")
  @CsvSource({
    "open_wait_ticks",
    "open_within",
    "open_distance",
    "reload_beyond",
    "finish_give_up_hits"
  })
  @DisplayName("a hunter build that leaves out a duelling number fails to load")
  void rejectsAMissingNumber(final String key) {
    final JsonObject json = JsonParser.parseString(SHIPPED_JSON).getAsJsonObject();
    json.remove(key);
    assertEquals(false, loads(json));
  }
}
