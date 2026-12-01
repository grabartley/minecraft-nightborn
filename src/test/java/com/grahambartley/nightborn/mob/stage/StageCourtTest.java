package com.grahambartley.nightborn.mob.stage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.mob.ShippedClips;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StageCourtTest {

  private static final Path STAGES =
      Path.of("src/main/resources/data/nightborn/nightborn/vampire_stage");

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{} | true",
        "{\"gather_reach\": 0.5} | false",
        "{\"bow_reach\": 9.0} | false",
        "{\"bow_cooldown_seconds\": 0} | false",
        "{\"rebuke_chance\": 101} | false",
        "{\"attend_seconds\": 5} | false",
        "{\"guard_reach\": 1.0} | true",
        "{\"outing_chance\": -1} | false",
        "{\"escorts\": 5} | false",
        "{\"keep_home\": 33} | false",
        "{\"tribute\": 0} | false",
        "{\"mourning_factor\": 11} | false",
        "{\"mourning_factor\": 1} | true"
      })
  @DisplayName("every court habit stays within sensible bounds")
  void bounds(final String json, final boolean loads) {
    assertEquals(
        loads, StageCourt.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "{0}: bow cooldown {1} ticks, turn {2} ticks")
  @CsvSource(
      delimiter = '|',
      value = {
        "{} | 1800 | 2400",
        "{\"bow_cooldown_seconds\": 3, \"attend_seconds\": 10} | 60 | 200"
      })
  @DisplayName("court timings are read in seconds and used in ticks")
  void ticks(final String json, final int bowTicks, final int attendTicks) {
    final StageCourt court =
        StageCourt.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    assertEquals(bowTicks, court.bowCooldownTicks());
    assertEquals(attendTicks, court.attendTicks());
  }

  @ParameterizedTest(name = "{0} holds court: {1}")
  @CsvSource({"lord, true", "ancient, false", "elder, false", "adult, false", "fledgling, false"})
  @DisplayName("only the lord's stage holds court, so every other household lives as before")
  void shippedStages(final String stage, final boolean court) throws IOException {
    final VampireStage parsed =
        VampireStage.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(STAGES.resolve(stage + ".json"))))
            .getOrThrow();
    assertEquals(court, parsed.court().isPresent());
    parsed
        .court()
        .map(StageCourt::bowClip)
        .ifPresent(clip -> assertTrue(ShippedClips.vampire().contains(clip)));
  }
}
