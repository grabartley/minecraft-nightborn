package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HealLogTest {

  @ParameterizedTest(name = "health steps {0} heal {1}")
  @CsvSource({
    "'20 18 19 20', 2.0",
    "'20 10 15', 5.0",
    "'20 1d 1d 1d', 0.0",
    "'20 1d 30', 0.0",
    "'20 1d 30 32', 2.0",
    "'20 5d 8d', 0.0",
    "'20 20 20', 0.0",
    "'20', 0.0"
  })
  void healed(final String steps, final float want) {
    final HealLog log = new HealLog();
    final UUID fighter = UUID.randomUUID();
    float healed = 0.0F;
    for (final String step : steps.split(" ")) {
      final boolean helpless = step.endsWith("d");
      healed += log.healed(fighter, Float.parseFloat(step.replace("d", "")), helpless);
    }
    assertEquals(want, healed, 1e-6);
  }

  @ParameterizedTest(name = "two fighters are kept apart ({0})")
  @CsvSource({"5.0"})
  void fightersApart(final float gain) {
    final HealLog log = new HealLog();
    final UUID one = UUID.randomUUID();
    final UUID two = UUID.randomUUID();
    log.healed(one, 10.0F, false);
    log.healed(two, 30.0F, false);
    assertEquals(gain, log.healed(one, 10.0F + gain, false), 1e-6);
    assertEquals(0.0F, log.healed(two, 25.0F, false), 1e-6);
  }
}
