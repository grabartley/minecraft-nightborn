package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.registry.DynamicRegistryManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RegrowStageDataTest {

  private static final Path STAGES =
      Path.of("src/main/resources/data/nightborn/nightborn/regrow_stages");

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"humanoid"})
  @DisplayName("the shipped regrow stages load and match the built-in fallback")
  void shippedMatchesFallback(final String id) throws IOException {
    assertEquals(id, RegrowStageData.HUMANOID.getPath());
    assertEquals(
        RegrowStages.DEFAULT,
        RegrowStages.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(STAGES.resolve(id + ".json"))))
            .getOrThrow());
  }

  @Test
  @DisplayName("with no stage data loaded the built-in stages are used")
  void fallsBack() {
    assertEquals(RegrowStages.DEFAULT, RegrowStageData.stages(DynamicRegistryManager.EMPTY));
  }
}
