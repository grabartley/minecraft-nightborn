package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class TrickBraceTest {

  static final Identifier SOUND = Identifier.of("nightborn", "item.boar_spear.stop");

  static TrickBrace shipped(final String item) throws IOException {
    return TrickFormsTest.shipped(item).brace().orElseThrow();
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"boar_spear", "silver_boar_spear", "ashen_silver_boar_spear"})
  @DisplayName(
      "every spear grade braces with the tuned numbers: 60% pace, 90% jump, 90 degrees, 2.5 blocks, 7 damage, 2.5 seconds, 4 seconds")
  void numbers(final String item) throws IOException {
    final TrickBrace brace = shipped(item);
    assertEquals(0.6, brace.speed());
    assertEquals(0.9, brace.jump());
    assertEquals(90.0F, brace.arc());
    assertEquals(2.5, brace.reach());
    assertEquals(7.0F, brace.damage());
    assertEquals(50, brace.staggerTicks());
    assertEquals(80, brace.restTicks());
  }

  @ParameterizedTest(name = "speed {0}, jump {1}")
  @CsvSource({"0.6, 0.9, -0.4, -0.1", "1.0, 1.0, 0.0, 0.0", "0.0, 0.5, -1.0, -0.5"})
  @DisplayName("the brace's pace and jump become a share taken off the holder's own")
  void modifiers(
      final double speed, final double jump, final double speedMod, final double jumpMod) {
    final TrickBrace brace = new TrickBrace(speed, jump, 90.0F, 2.5, 10, 6.0F, 40, 80, SOUND);
    assertEquals(speedMod, brace.speedModifier(), 1.0E-9);
    assertEquals(jumpMod, brace.jumpModifier(), 1.0E-9);
  }

  @ParameterizedTest(name = "jump {0}")
  @CsvSource({"0.9, true", "0.8, false", "1.0, false"})
  @DisplayName("the braced jump clears one block and no more")
  void jumpClearsOneBlock(final double jump, final boolean clearsOnlyOne) {
    double velocity = 0.42 * jump;
    double height = 0.0;
    double peak = 0.0;
    for (int tick = 0; tick < 40; tick++) {
      height += velocity;
      peak = Math.max(peak, height);
      velocity = (velocity - 0.08) * 0.98;
    }
    assertEquals(clearsOnlyOne, peak >= 1.0 && peak < 1.25, () -> "peak");
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"boar_spear", "silver_boar_spear", "ashen_silver_boar_spear"})
  @DisplayName("the stop sound is a defined sound event")
  void sound(final String item) throws IOException {
    final var id = shipped(item).stopSound();
    final JsonObject sounds =
        JsonParser.parseString(Files.readString(TrickCastTest.SOUNDS)).getAsJsonObject();
    assertEquals("nightborn", id.getNamespace());
    assertTrue(sounds.has(id.getPath()), () -> id + " is not in sounds.json");
  }
}
