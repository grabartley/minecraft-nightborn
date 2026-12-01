package com.grahambartley.nightborn.rank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RankGiftsTest {

  @ParameterizedTest(name = "rank {0} -> {1} health, {2} a blow, {3} a shot")
  @CsvSource({
    "0, 0.0, 0.0, 0.0",
    "1, 4.0, 0.5, 0.5",
    "2, 8.0, 1.0, 2.0",
    "3, 12.0, 1.5, 4.0",
    "9, 12.0, 1.5, 4.0",
    "-1, 0.0, 0.0, 0.0"
  })
  @DisplayName("a rank has the gifts its data gives, the top rank's past the top and none below")
  void ofTheRank(final int rank, final double health, final float blow, final float shot) {
    final RankGifts gifts = RankGifts.of(RankFixtures.LADDER, rank);
    assertEquals(health, gifts.health());
    assertEquals(blow, gifts.against(true, false));
    assertEquals(shot, gifts.against(true, true));
  }

  @ParameterizedTest(name = "rank {0}, shot {1}")
  @CsvSource({"0, false", "1, false", "3, false", "0, true", "1, true", "3, true"})
  @DisplayName("a rank adds nothing against anyone but a vampire, blow or shot")
  void nothingAgainstOthers(final int rank, final boolean shot) {
    assertEquals(0.0F, RankGifts.of(RankFixtures.LADDER, rank).against(false, shot));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{} | true",
        "{\"health\": 12, \"vampire_damage\": 1.5} | true",
        "{\"health\": 12, \"vampire_damage\": 1.5, \"shot_damage\": 4} | true",
        "{\"shot_damage\": -1} | false",
        "{\"shot_damage\": 100.5} | false",
        "{\"health\": -1} | false",
        "{\"vampire_damage\": -0.5} | false",
        "{\"health\": 1000.5} | false"
      })
  @DisplayName("a rank's gifts only add, within bounds")
  void bounds(final String json, final boolean loads) {
    assertEquals(
        loads, RankGifts.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }
}
