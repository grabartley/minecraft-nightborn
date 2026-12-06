package com.grahambartley.nightborn.guild.build;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.mob.brain.Disposition;
import com.grahambartley.nightborn.mob.brain.Mind;
import com.grahambartley.nightborn.mob.brain.Sharpness;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KitMindTest {

  private static final Mind RANKED = new Mind(30, Sharpness.KEEN, Disposition.EVEN);

  @ParameterizedTest(name = "{0}: think {1}, blur {2}, flee {3}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{} | 30 | 0.0 | 60",
        "{\"think_ticks\":20} | 20 | 0.0 | 60",
        "{\"sharpness\":{\"blur\":0.3,\"reads\":[],\"foresight\":1.0}} | 30 | 0.3 | 60",
        "{\"maimed_flee_chance\":0} | 30 | 0.0 | 0"
      })
  @DisplayName("a kit's mind changes only what it names and keeps the rank's for the rest")
  void overridesOnlyWhatItNames(
      final String json, final int thinkTicks, final float blur, final int flee) {
    final KitMind mind =
        KitMind.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    final Mind over = mind.over(RANKED);
    assertEquals(thinkTicks, over.thinkTicks());
    assertEquals(blur, over.sharpness().blur(), 0.0001F);
    assertEquals(RANKED.disposition(), over.disposition());
    assertEquals(flee, mind.fleeChance(60));
  }

  @ParameterizedTest(name = "{0}: loads {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"think_ticks\":0} | false",
        "{\"think_ticks\":401} | false",
        "{\"maimed_flee_chance\":101} | false",
        "{\"maimed_flee_chance\":-1} | false",
        "{\"think_ticks\":1,\"maimed_flee_chance\":100} | true"
      })
  @DisplayName("a kit's mind keeps its numbers in range")
  void keepsNumbersInRange(final String json, final boolean loads) {
    assertEquals(
        loads,
        KitMind.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).result().isPresent());
  }

  @ParameterizedTest(name = "flee {0} over {1}: {2}")
  @CsvSource({"'', 80, 80", "0, 80, 0", "25, 60, 25"})
  @DisplayName("a kit's flee chance replaces its rank's when set")
  void fleeChance(final String kit, final int ranked, final int flee) {
    assertEquals(
        flee,
        new KitMind(
                Optional.empty(),
                Optional.empty(),
                kit.isEmpty() ? Optional.empty() : Optional.of(Integer.parseInt(kit)))
            .fleeChance(ranked));
  }
}
