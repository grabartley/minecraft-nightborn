package com.grahambartley.nightborn.moment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class MomentScriptTest {

  @ParameterizedTest(name = "{0} -> {1} ticks")
  @CsvSource({"TURNING, 240", "OATH, 240"})
  @DisplayName("every ceremony runs for the length its script sets")
  void cameraTicks(final Moment moment, final int ticks) throws IOException {
    assertEquals(ticks, MomentAssets.script(moment).cameraTicks());
  }

  @ParameterizedTest(name = "{0} has an officiant: {1}")
  @CsvSource({"TURNING, false", "OATH, true"})
  @DisplayName("only the oath is led by someone, and both are framed shot by shot")
  void officiantAndCamera(final Moment moment, final boolean led) throws IOException {
    final MomentScript script = MomentAssets.script(moment);
    assertEquals(led, script.officiant().isPresent());
    assertFalse(script.camera().isEmpty());
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(Moment.class)
  @DisplayName("camera shots run in order from the first tick to the last")
  void shotsRunInOrder(final Moment moment) throws IOException {
    float last = 0.0F;
    for (final MomentShot shot : MomentAssets.script(moment).camera()) {
      assertTrue(shot.at() >= last, shot + " is out of order");
      last = shot.at();
    }
    assertTrue(MomentAssets.script(moment).camera().isEmpty() || last == 1.0F);
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"{}", "{\"beats\": []}"})
  @DisplayName("a script must say how long its camera runs")
  void needsALength(final String json) {
    assertTrue(MomentScript.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isError());
  }

  @ParameterizedTest(name = "{0} ticks")
  @CsvSource({"100"})
  @DisplayName("a moment with no script is silent and short")
  void silent(final int ticks) {
    assertEquals(ticks, MomentScript.SILENT.cameraTicks());
    assertTrue(MomentScript.SILENT.beats().isEmpty());
  }
}
