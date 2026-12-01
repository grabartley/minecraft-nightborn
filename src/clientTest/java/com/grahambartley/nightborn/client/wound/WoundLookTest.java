package com.grahambartley.nightborn.client.wound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.client.state.GoreLevel;
import com.grahambartley.nightborn.dismember.WoundStage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class WoundLookTest {

  @ParameterizedTest(name = "{0}, {1}: {2}")
  @CsvSource({
    "FULL, FRESH, FRESH",
    "FULL, CLOSED, CLOSED",
    "FULL, BONE, BONE",
    "FULL, FLESH, FLESH",
    "REDUCED, FRESH, DRIED",
    "REDUCED, CLOSED, CLOSED",
    "REDUCED, BONE, BONE",
    "REDUCED, FLESH, FLESH",
    "OFF, FRESH, WRAPPED",
    "OFF, CLOSED, WRAPPED",
    "OFF, BONE, WRAPPED",
    "OFF, FLESH, WRAPPED"
  })
  @DisplayName("gore picks wet or dried blood, and Off always shows a wrapped stump")
  void look(final GoreLevel gore, final WoundStage stage, final WoundLook expected) {
    assertEquals(expected, WoundLook.of(gore, stage));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({"FULL, FRESH", "REDUCED, DRIED", "OFF, ''"})
  @DisplayName("a severed piece shows a fresh cut, a dried one on Reduced, and none on Off")
  void piece(final GoreLevel gore, final String expected) {
    assertEquals(
        expected.isEmpty() ? Optional.empty() : Optional.of(WoundLook.valueOf(expected)),
        WoundLook.ofPiece(gore));
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(WoundLook.class)
  @DisplayName("every look ships its texture")
  void ships(final WoundLook look) {
    assertTrue(
        Files.exists(
            Path.of("src/main/resources/assets/nightborn").resolve(look.texture().getPath())));
  }
}
