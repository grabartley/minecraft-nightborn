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

  @ParameterizedTest(name = "{0} {1}")
  @CsvSource({
    "censer_flail, SHORT, 5, 2, 14, 0.0, false, 6, 0.0",
    "censer_flail, LONG, 6, 2, 24, 2.0, true, 7, 2.0",
    "silver_censer_flail, SHORT, 5, 3, 14, 0.0, false, 6, 0.0",
    "silver_censer_flail, LONG, 6, 3, 24, 2.0, true, 7, 2.0",
    "ashen_silver_censer_flail, SHORT, 5, 4, 14, 0.0, false, 6, 0.0",
    "ashen_silver_censer_flail, LONG, 6, 4, 24, 2.0, true, 7, 2.0"
  })
  @DisplayName(
      "every censer grade swings close and quick or wide and slow, with the issue's numbers")
  void shippedCensers(
      final String item,
      final TrickForm form,
      final float damage,
      final float vampire,
      final int ticks,
      final double reach,
      final boolean sweep,
      final float strike,
      final double strikeReach)
      throws IOException {
    final TrickForms forms = shipped(item);
    assertEquals(
        new FormStats(
            damage, vampire, ticks, reach, sweep, 3.0, new ChangeStrike(strike, strikeReach)),
        forms.of(form));
    assertEquals(false, forms.casts(form));
    assertEquals("censer_flail", forms.clips());
  }

  @ParameterizedTest(name = "{0} {1}")
  @CsvSource({
    "silver_chain, SHORT, 4, 2, 16, 1.5, 3.0, 5, 1.5, false",
    "silver_chain, LONG, 2, 2, 20, 0.0, 1.0, 0, 0.0, true",
    "ashen_silver_chain, SHORT, 4, 3, 16, 1.5, 3.0, 5, 1.5, false",
    "ashen_silver_chain, LONG, 2, 3, 20, 0.0, 1.0, 0, 0.0, true"
  })
  @DisplayName("every chain grade lashes coiled and casts loose, with the issue's numbers")
  void shippedChains(
      final String item,
      final TrickForm form,
      final float damage,
      final float vampire,
      final int ticks,
      final double reach,
      final double window,
      final float strike,
      final double strikeReach,
      final boolean casts)
      throws IOException {
    final TrickForms forms = shipped(item);
    assertEquals(
        new FormStats(
            damage, vampire, ticks, reach, false, window, new ChangeStrike(strike, strikeReach)),
        forms.of(form));
    assertEquals(casts, forms.casts(form));
    assertEquals("silver_chain", forms.clips());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"saw_blade", "silver_saw_blade", "ashen_silver_saw_blade"})
  @DisplayName("a weapon with no cast never casts in either form")
  void noCast(final String item) throws IOException {
    final TrickForms forms = shipped(item);
    assertEquals(false, forms.casts(TrickForm.SHORT));
    assertEquals(false, forms.casts(TrickForm.LONG));
  }

  @ParameterizedTest(name = "{0} {1}")
  @CsvSource({
    "boar_spear, SHORT, 4, 2, 14, 1.0, 5, 1.0",
    "boar_spear, LONG, 6, 2, 22, 2.5, 7, 2.5",
    "silver_boar_spear, SHORT, 4, 3, 14, 1.0, 5, 1.0",
    "silver_boar_spear, LONG, 6, 3, 22, 2.5, 7, 2.5",
    "ashen_silver_boar_spear, SHORT, 4, 4, 14, 1.0, 5, 1.0",
    "ashen_silver_boar_spear, LONG, 6, 4, 22, 2.5, 7, 2.5"
  })
  @DisplayName("every boar spear grade carries the issue's numbers and braces only when long")
  void shippedSpears(
      final String item,
      final TrickForm form,
      final float damage,
      final float vampire,
      final int ticks,
      final double reach,
      final float strike,
      final double strikeReach)
      throws IOException {
    final TrickForms forms = shipped(item);
    assertEquals(
        new FormStats(
            damage, vampire, ticks, reach, false, 3.0, new ChangeStrike(strike, strikeReach)),
        forms.of(form));
    assertEquals("boar_spear", forms.clips());
    assertEquals(form == TrickForm.LONG, forms.braces(form).isPresent());
    assertEquals(false, forms.casts(form));
  }
}
