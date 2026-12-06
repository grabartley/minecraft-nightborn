package com.grahambartley.nightborn.guild.raiding;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RaidLeaderTest {

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"kit\":\"nightborn:raid_leader\",\"rank\":\"nightborn:master\"} | nightborn:raid_leader"
            + " | nightborn:master",
        "{\"kit\":\"nightborn:slayer\",\"rank\":\"nightborn:veteran\"} | nightborn:slayer"
            + " | nightborn:veteran",
        "{\"kit\":\"nightborn:raid_leader\"} | | ",
        "{\"rank\":\"nightborn:master\"} | | "
      })
  @DisplayName("a leader names both its kit and its rank")
  void readsKitAndRank(final String json, final String kit, final String rank) {
    final Optional<RaidLeader> leader =
        RaidLeader.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).result();
    assertEquals(
        kit == null
            ? Optional.empty()
            : Optional.of(new RaidLeader(Identifier.of(kit), Identifier.of(rank))),
        leader);
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"nightborn:master", "nightborn:veteran"})
  @DisplayName("a leader always rolls its own rank")
  void rollsItsOwnRank(final String rank) {
    assertEquals(
        Map.of(Identifier.of(rank), 1),
        new RaidLeader(Identifier.of("nightborn", "raid_leader"), Identifier.of(rank)).rankOdds());
  }
}
