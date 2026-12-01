package com.grahambartley.nightborn.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.LimbCondition;
import com.grahambartley.nightborn.dismember.LostPart;
import com.grahambartley.nightborn.dismember.Regrow;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.text.Text;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class LostPartSignsTest {

  private static final Path ASSETS = Path.of("src/main/resources/assets/nightborn");

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "RIGHT_ARM, hud/lost_right_arm",
    "LEFT_ARM, hud/lost_left_arm",
    "RIGHT_LEG, hud/lost_right_leg",
    "LEFT_LEG, hud/lost_left_leg",
    "HEAD, hud/lost_head"
  })
  @DisplayName("each lost part has its own shipped icon and a sign in every language")
  void lostPartSign(final BodyPart part, final String sprite) throws IOException {
    assertEquals("nightborn", LostPartSigns.sprite(part).getNamespace());
    assertEquals(sprite, LostPartSigns.sprite(part).getPath());
    assertTrue(Files.exists(ASSETS.resolve("textures/gui/sprites/" + sprite + ".png")), sprite);
    assertEverywhere(LostPartSigns.SIGN + part.asString());
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {LostPartSigns.REGROWING, LostPartSigns.HALTED})
  @DisplayName("the time left to regrow and a halted regrowth have their lines in every language")
  void regrowingLine(final String key) throws IOException {
    assertEverywhere(key);
  }

  @ParameterizedTest(name = "left {0} of 24000, healing speed {1}: {2}")
  @CsvSource({
    "24000, 0.0, 20:00",
    "1200, 0.0, 1:00",
    "1199, 0.0, 1:00",
    "30, 0.0, 0:02",
    "24000, 1.0, 10:00",
    "0, 0.0, 0:00",
    "24000, 0.5, 13:20"
  })
  @DisplayName("a regrowing limb's sign names it and the time left at the current healing speed")
  void regrowing(final int left, final double healingSpeed, final String clock) {
    final LostPart lost =
        new LostPart(LimbCondition.MISSING, 0L, 0, Optional.of(new Regrow(left, 24_000)));
    assertEquals(
        Text.translatable(
            LostPartSigns.REGROWING, Text.translatable(LostPartSigns.SIGN + "left_arm"), clock),
        LostPartSigns.text(BodyPart.LEFT_ARM, lost, true, true, healingSpeed));
  }

  @ParameterizedTest(name = "left {0}")
  @ValueSource(ints = {24_000, 30})
  @DisplayName("a vampire that cannot heal sees its limb is not regrowing instead of a time")
  void halted(final int left) {
    final LostPart lost =
        new LostPart(LimbCondition.MISSING, 0L, 0, Optional.of(new Regrow(left, 24_000)));
    assertEquals(
        Text.translatable(
            LostPartSigns.HALTED, Text.translatable(LostPartSigns.SIGN + "right_leg")),
        LostPartSigns.text(BodyPart.RIGHT_LEG, lost, true, false, 0.0));
  }

  @ParameterizedTest(name = "mends {0}")
  @ValueSource(booleans = {true, false})
  @DisplayName("a body that is no longer a vampire shows only the limb's name, timer or not")
  void cured(final boolean mends) {
    final LostPart lost =
        new LostPart(LimbCondition.MISSING, 0L, 0, Optional.of(new Regrow(600, 24_000)));
    assertEquals(
        Text.translatable(LostPartSigns.SIGN + "left_arm"),
        LostPartSigns.text(BodyPart.LEFT_ARM, lost, false, mends, 0.0));
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"RIGHT_ARM", "LEFT_LEG"})
  @DisplayName("a limb that is not growing back shows only its name")
  void notRegrowing(final BodyPart part) {
    assertEquals(
        Text.translatable(LostPartSigns.SIGN + part.asString()),
        LostPartSigns.text(part, LostPart.missing(0L, 400), true, true, 0.0));
  }

  @ParameterizedTest(name = "{0} s: {1}")
  @CsvSource({"0, 0:00", "9, 0:09", "61, 1:01", "1200, 20:00"})
  @DisplayName("the clock shows minutes and two-digit seconds")
  void clock(final int seconds, final String expected) {
    assertEquals(expected, LostPartSigns.clock(seconds));
  }

  private static void assertEverywhere(final String key) throws IOException {
    try (var langs = Files.list(ASSETS.resolve("lang"))) {
      for (final Path lang : langs.toList()) {
        assertTrue(
            JsonParser.parseString(Files.readString(lang)).getAsJsonObject().has(key),
            lang + " " + key);
      }
    }
  }
}
