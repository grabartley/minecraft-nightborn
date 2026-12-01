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

class SilverLimbDataTest {

  private static final Path TERMS_DIR =
      Path.of("src/main/resources/data/nightborn/nightborn/silver_limb");

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"silver_limb"})
  @DisplayName("the shipped silver limb terms load and match the built-in fallback")
  void shippedMatchesFallback(final String id) throws IOException {
    assertEquals(id, SilverLimbData.SILVER_LIMB.getPath());
    assertEquals(
        SilverLimbTerms.DEFAULT,
        SilverLimbTerms.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(TERMS_DIR.resolve(id + ".json"))))
            .getOrThrow());
  }

  @Test
  @DisplayName("with no silver limb data loaded the built-in terms are used")
  void fallsBack() {
    assertEquals(SilverLimbTerms.DEFAULT, SilverLimbData.terms(DynamicRegistryManager.EMPTY));
  }
}
