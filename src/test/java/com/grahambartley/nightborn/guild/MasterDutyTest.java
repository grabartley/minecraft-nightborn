package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MasterDutyTest {

  @ParameterizedTest(name = "{0} ticks left, {1} blocks squared away: settled {2}")
  @CsvSource({
    "30, 4.0, false",
    "30, 0.0, true",
    "30, 0.01, true",
    "0, 4.0, true",
    "1, 0.02, false"
  })
  @DisplayName("a Guild Master takes his stance once he reaches it or his time to walk is up")
  void settled(final int ticks, final double distanceSq, final boolean settled) {
    assertEquals(settled, MasterDuty.settled(ticks, distanceSq));
  }

  @ParameterizedTest(name = "vampire customer {0}, fighting {1}: closes {2}")
  @CsvSource({"false, false, false", "true, false, true", "false, true, true", "true, true, true"})
  @DisplayName("the counter closes for a vampire customer or when the Guild Master fights")
  void closesForAVampireOrAFight(
      final boolean vampireCustomer, final boolean fighting, final boolean closes) {
    assertEquals(closes, MasterDuty.closesCounter(vampireCustomer, fighting));
  }
}
