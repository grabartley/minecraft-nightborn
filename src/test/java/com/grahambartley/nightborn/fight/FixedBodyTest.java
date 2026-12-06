package com.grahambartley.nightborn.fight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.config.NightbornConfig;
import java.util.OptionalDouble;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FixedBodyTest {

  @ParameterizedTest(name = "health {0}")
  @CsvSource({"50", "195"})
  @DisplayName("a fixed body that names only its health keeps its own blow")
  void fixesOnlyHealthByDefault(final double health) {
    final FixedBody body = settings -> OptionalDouble.of(health);
    assertEquals(OptionalDouble.of(health), body.fixedHealth(NightbornConfig.DEFAULTS.mobs()));
    assertEquals(OptionalDouble.empty(), body.fixedDamage(NightbornConfig.DEFAULTS.mobs()));
  }
}
