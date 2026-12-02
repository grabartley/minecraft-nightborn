package com.grahambartley.nightborn.client.wound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LimbModelTest {

  @ParameterizedTest(name = "{0}")
  @CsvSource({"silver_limb", "regrowing_limb"})
  @DisplayName("a limb model is named after its geometry and texture, and both ship")
  void ships(final String name) {
    final LimbModel model = LimbModel.named(name);
    assertEquals("geo/entity/" + name + ".geo.json", model.geo().getPath());
    assertEquals("textures/entity/" + name + ".png", model.texture().getPath());
    assertTrue(
        Files.exists(
            Path.of("src/client/resources/assets/nightborn").resolve(model.geo().getPath())),
        model.geo().toString());
    assertTrue(
        Files.exists(
            Path.of("src/main/resources/assets/nightborn").resolve(model.texture().getPath())),
        model.texture().toString());
  }
}
