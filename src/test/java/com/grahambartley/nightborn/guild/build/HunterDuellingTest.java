package com.grahambartley.nightborn.guild.build;

import static com.grahambartley.nightborn.guild.build.HunterBuildFixtures.id;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
  @CsvSource({"initiate, 0", "hunter, 40", "veteran, 40", "master, 40", "unknown, 0"})
  @DisplayName("every rank but the Initiate waits two seconds for a wind-up")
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

  @ParameterizedTest(name = "{0}: loads {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{} | true",
        "{\"open_wait_ticks\": {\"nightborn:hunter\": 200}} | true",
        "{\"open_wait_ticks\": {\"nightborn:hunter\": 201}} | false",
        "{\"open_within\": 32} | true",
        "{\"open_distance\": 33} | false",
        "{\"reload_beyond\": -1} | false",
        "{\"finish_give_up_hits\": 21} | false"
      })
  @DisplayName("duelling numbers stay within ten seconds, 32 blocks and 20 hits")
  void bounds(final String json, final boolean loads) {
    assertEquals(
        loads,
        HunterDuelling.MAP_CODEC
            .codec()
            .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
            .isSuccess());
  }
}
