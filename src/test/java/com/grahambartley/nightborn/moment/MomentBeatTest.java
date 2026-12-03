package com.grahambartley.nightborn.moment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class MomentBeatTest {

  private static boolean parses(final String json) {
    return MomentBeat.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess();
  }

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"tick\": 4} | true",
        "{\"at\": 0.5} | true",
        "{} | false",
        "{\"tick\": 4, \"at\": 0.5} | false",
        "{\"at\": 1.5} | false",
        "{\"tick\": -1} | false",
        "{\"tick\": 0, \"clip\": {\"actor\": \"subject\", \"name\": \"kneel\"}} | true",
        "{\"tick\": 0, \"clip\": {\"actor\": \"crowd\", \"name\": \"kneel\"}} | false",
        "{\"tick\": 0, \"equip\": {\"slot\": \"mainhand\"}} | true",
        "{\"tick\": 0, \"sound\": {\"sound\": \"minecraft:block.bell.use\", \"category\": \"record\"}} | true",
        "{\"tick\": 0, \"sound\": {\"sound\": \"minecraft:block.bell.use\", \"category\": \"loud\"}} | false",
        "{\"tick\": 0, \"burst\": {\"particle\": \"minecraft:smoke\", \"count\": 0}} | false"
      })
  @DisplayName("a beat is timed one way only and names things that exist")
  void parsing(final String json, final boolean valid) {
    assertEquals(valid, parses(json));
  }

  @ParameterizedTest(name = "{0} with a camera of {1} ticks -> tick {2}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"tick\": 44} | 100 | 44",
        "{\"tick\": 44} | 400 | 44",
        "{\"at\": 0.5} | 100 | 50",
        "{\"at\": 0.45} | 100 | 45",
        "{\"at\": 1.0} | 400 | 400",
        "{\"at\": 0.5} | -20 | 0"
      })
  @DisplayName("a tick is fixed and a fraction stretches with the camera")
  void tick(final String json, final int camera, final int tick) {
    final MomentBeat beat =
        MomentBeat.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    assertEquals(tick, beat.tick(camera));
  }

  @ParameterizedTest(name = "{0} -> sustained {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"tick\": 0, \"sound\": {\"sound\": \"minecraft:block.bell.use\"}} | false",
        "{\"tick\": 0, \"sound\": {\"sound\": \"minecraft:block.bell.use\", \"sustained\": true}} | true"
      })
  @DisplayName("only a sound marked as sustained is cut short when a moment skips ahead")
  void sustained(final String json, final boolean sustained) {
    final MomentBeat beat =
        MomentBeat.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    assertEquals(sustained, beat.sound().orElseThrow().sustained());
  }

  @ParameterizedTest(name = "{0} -> eyes {1}")
  @CsvSource(
      delimiter = '|',
      value = {"{\"tick\": 0} | false", "{\"tick\": 0, \"eyes\": true} | true"})
  @DisplayName("a beat lights the subject's eyes only when it says so")
  void eyes(final String json, final boolean eyes) {
    final MomentBeat beat =
        MomentBeat.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    assertEquals(eyes, beat.eyes());
  }
}
