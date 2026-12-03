package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RoundResultTest {

  @ParameterizedTest(name = "{0} ticks last {1} seconds, won by vampires {2}")
  @CsvSource({"20, 1.0, VAMPIRES, true", "410, 20.5, HUNTERS, false", "0, 0.0, '', false"})
  void seconds(final int ticks, final double seconds, final String winner, final boolean vampires) {
    final RoundResult result =
        new RoundResult(
            "adult-hunter-1",
            winner.isEmpty() ? Optional.empty() : Optional.of(Side.valueOf(winner)),
            ticks,
            Map.of(Side.VAMPIRES, new Tally.Blows(1, 2.0F, 0, 0.0F)),
            Map.of(Side.HUNTERS, Set.of("hunter kit nightborn:stake")));
    assertEquals(seconds, result.seconds(), 1e-9);
    assertEquals(vampires, result.wonBy(Side.VAMPIRES));
    assertEquals(Tally.Blows.NONE, result.blowsOf(Side.HUNTERS));
    assertEquals(Set.of(), result.tagsOf(Side.VAMPIRES));
    assertEquals(SideStats.NONE, result.statsOf(Side.HUNTERS));
    assertEquals(DownLog.Summary.NONE, result.downs());
  }
}
