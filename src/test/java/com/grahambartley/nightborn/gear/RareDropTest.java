package com.grahambartley.nightborn.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RareDropTest {

  static final RareDrop SAW =
      new RareDrop(
          0.08F, 0.1F, 0.4F, Optional.of(Identifier.of("nightborn", "saw_blade_pattern")), 0.1F);

  @ParameterizedTest(name = "roll {0}: weapon {1}, pattern {2}")
  @CsvSource({"0.05, true, true", "0.09, false, true", "0.1, false, false", "0.5, false, false"})
  @DisplayName("the weapon drops 8% of the time and its pattern 10%")
  void rolls(final float roll, final boolean weapon, final boolean pattern) {
    assertEquals(weapon, SAW.dropsWeapon(roll));
    assertEquals(pattern, SAW.dropsPattern(roll));
  }

  @ParameterizedTest(name = "max {0}, roll {1}: {2} damage")
  @CsvSource({"250, 0.0, 225", "250, 1.0, 150", "250, 0.5, 187", "10, 0.0, 9"})
  @DisplayName("a dropped weapon keeps between 10% and 40% of its durability")
  void wear(final int max, final float roll, final int damage) {
    assertEquals(damage, SAW.damageLeft(max, roll));
  }

  @ParameterizedTest(name = "roll {0}")
  @CsvSource({"0.0", "0.05"})
  @DisplayName("no pattern drops when none is named")
  void noPattern(final float roll) {
    assertEquals(false, new RareDrop(1.0F, 1.0F, 1.0F, Optional.empty(), 1.0F).dropsPattern(roll));
  }
}
