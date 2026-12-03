package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeaveReturnTest {

  @ParameterizedTest(name = "distances {0} make {1} returns")
  @CsvSource({
    "'10 6 2 9 2', 1",
    "'10 9 12', 0",
    "'2 7 2', 0",
    "'2 9 7 2 9 3 1', 2",
    "'2 9 NaN 2', 1",
    "'NaN NaN', 0",
    "'3 8 3', 0",
    "'3 8.1 3', 1"
  })
  void returns(final String distances, final int returns) {
    final LeaveReturn trips = new LeaveReturn();
    int seen = 0;
    for (final String distance : distances.split(" ")) {
      seen += trips.update(Double.parseDouble(distance)) ? 1 : 0;
    }
    assertEquals(returns, seen);
  }

  @ParameterizedTest(name = "{0} blocks is in reach: {1}")
  @CsvSource({"0.5, true", "3.0, true", "3.01, false", "NaN, false"})
  void near(final double distance, final boolean want) {
    assertEquals(want, LeaveReturn.near(distance));
  }
}
