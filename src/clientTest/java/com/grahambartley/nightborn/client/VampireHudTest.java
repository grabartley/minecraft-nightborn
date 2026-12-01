package com.grahambartley.nightborn.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.dismember.BodyPart;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VampireHudTest {

  private static final Path ASSETS = Path.of("src/main/resources/assets/nightborn");

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "RIGHT_ARM, hud/lost_right_arm",
    "LEFT_ARM, hud/lost_left_arm",
    "RIGHT_LEG, hud/lost_right_leg",
    "LEFT_LEG, hud/lost_left_leg"
  })
  @DisplayName("each lost limb has its own shipped icon and a sign in every language")
  void lostPartSign(final BodyPart part, final String sprite) throws IOException {
    assertEquals("nightborn", VampireHud.lostPart(part).getNamespace());
    assertEquals(sprite, VampireHud.lostPart(part).getPath());
    assertTrue(Files.exists(ASSETS.resolve("textures/gui/sprites/" + sprite + ".png")), sprite);
    try (var langs = Files.list(ASSETS.resolve("lang"))) {
      for (final Path lang : langs.toList()) {
        assertTrue(
            JsonParser.parseString(Files.readString(lang))
                .getAsJsonObject()
                .has("nightborn.lost_part.sign." + part.asString()),
            lang + " " + part);
      }
    }
  }
}
