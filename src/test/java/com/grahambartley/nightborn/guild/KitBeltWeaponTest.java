package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KitBeltWeaponTest {

  private static final Identifier CHAIN = Identifier.of("nightborn", "silver_chain");

  @ParameterizedTest(name = "drawn before {0}, {1} blocks, reachable {2}: drawn {3}")
  @CsvSource({
    "false, 5.0, true, false",
    "false, 5.5, true, true",
    "false, 0.5, false, true",
    "true, 3.5, true, true",
    "true, 3.0, true, false",
    "true, 3.0, false, true"
  })
  @DisplayName("the weapon is drawn past its reach and put away inside its sheathing range")
  void drawnPastReach(
      final boolean wasDrawn, final double distance, final boolean reachable, final boolean drawn) {
    assertEquals(drawn, new KitBeltWeapon(CHAIN, 5.0, 3.0).drawn(wasDrawn, distance, reachable));
  }

  @ParameterizedTest(name = "draw beyond {0}, sheathe within {1}: valid {2}")
  @CsvSource({"5.0, 3.0, true", "5.0, 5.0, false", "3.0, 5.0, false"})
  @DisplayName("a weapon must be sheathed nearer than it is drawn")
  void sheathedNearerThanDrawn(final double beyond, final double within, final boolean valid) {
    assertEquals(valid, KitBeltWeapon.fits(new KitBeltWeapon(CHAIN, beyond, within)).isSuccess());
  }
}
