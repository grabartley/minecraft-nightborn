package com.grahambartley.nightborn.moment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.io.IOException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class MomentScriptTest {

  @ParameterizedTest(name = "{0} with the server at {1} ticks -> {2}")
  @CsvSource({"TURNING, 100, 100", "TURNING, 400, 400", "OATH, 100, 240", "OATH, 400, 240"})
  @DisplayName("a turning lasts as long as the server says, and an oath as long as its ceremony")
  void cameraTicks(final Moment moment, final int configured, final int ticks) throws IOException {
    assertEquals(ticks, MomentAssets.script(moment).cameraTicks(configured));
  }

  @ParameterizedTest(name = "{0} has an officiant: {1}, and a framed camera: {1}")
  @CsvSource({"TURNING, false", "OATH, true"})
  @DisplayName("only the oath is led by someone and framed shot by shot")
  void officiantAndCamera(final Moment moment, final boolean led) throws IOException {
    final MomentScript script = MomentAssets.script(moment);
    assertEquals(led, script.officiant().isPresent());
    assertEquals(led, !script.camera().isEmpty());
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

  @ParameterizedTest(name = "server at {0} ticks")
  @CsvSource({"20", "100"})
  @DisplayName("a moment with no script is silent and takes the server's length")
  void silent(final int configured) {
    assertEquals(configured, MomentScript.SILENT.cameraTicks(configured));
    assertTrue(MomentScript.SILENT.beats().isEmpty());
  }
}
