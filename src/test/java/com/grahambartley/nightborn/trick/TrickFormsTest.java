package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrickFormsTest {

  static final Path WEAPONS = Path.of("src/main/resources/data/nightborn/nightborn/hunter_weapon");

  static TrickForms shipped(final String item) throws IOException {
    return TrickForms.CODEC
        .parse(
            JsonOps.INSTANCE,
            JsonParser.parseString(Files.readString(WEAPONS.resolve(item + ".json")))
                .getAsJsonObject()
                .get("forms"))
        .getOrThrow();
  }

  @ParameterizedTest(name = "{0} {1}")
  @CsvSource({
    "saw_blade, SHORT, 5, 2, 12, 0.0, false, 3.0, 6, 0.0",
    "saw_blade, LONG, 7, 2, 20, 1.5, true, 3.0, 8, 1.5",
    "silver_saw_blade, SHORT, 5, 3, 12, 0.0, false, 3.0, 6, 0.0",
    "silver_saw_blade, LONG, 7, 3, 20, 1.5, true, 3.0, 8, 1.5",
    "ashen_silver_saw_blade, SHORT, 5, 4, 12, 0.0, false, 3.0, 6, 0.0",
    "ashen_silver_saw_blade, LONG, 7, 4, 20, 1.5, true, 3.0, 8, 1.5"
  })
  @DisplayName("every saw-blade grade carries the issue's numbers for each form")
  void shippedForms(
      final String item,
      final TrickForm form,
      final float damage,
      final float vampire,
      final int ticks,
      final double reach,
      final boolean sweep,
      final double window,
      final float strike,
      final double strikeReach)
      throws IOException {
    final TrickForms forms = shipped(item);
    assertEquals(
        new FormStats(
            damage, vampire, ticks, reach, sweep, window, new ChangeStrike(strike, strikeReach)),
        forms.of(form));
    assertEquals("saw_blade", forms.clips());
  }
}
