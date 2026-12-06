package com.grahambartley.nightborn.client.censer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.trick.TrickForm;
import net.minecraft.util.hit.HitResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CenserAirSwingTest {

  @ParameterizedTest(name = "censer {0}, {1}, lit {2}, aimed at {3}: sends {4}")
  @CsvSource({
    "true, LONG, true, MISS, true",
    "true, LONG, true, ENTITY, false",
    "true, LONG, true, BLOCK, false",
    "true, SHORT, true, MISS, false",
    "true, LONG, false, MISS, false",
    "false, LONG, true, MISS, false"
  })
  @DisplayName(
      "only a let-out, lit censer swung at the air tells the server, since a hit already does")
  void sends(
      final boolean censer,
      final TrickForm form,
      final boolean lit,
      final HitResult.Type aimed,
      final boolean sends) {
    assertEquals(sends, CenserAirSwing.sends(censer, form, lit, aimed));
  }
}
