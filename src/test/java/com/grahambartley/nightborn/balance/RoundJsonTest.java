package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class RoundJsonTest {

  static Stream<Arguments> rounds() {
    final SideStats vampires =
        new SideStats(
            1,
            40.0,
            10.192268371582031,
            32.0,
            590L,
            309L,
            12L,
            3L,
            2,
            1.5,
            4,
            22.87999987602234,
            0.1,
            3,
            Map.of("nightborn:mist_form", 2),
            Map.of("minecraft:arrow", 32.0));
    return Stream.of(
        Arguments.of(
            new RoundResult(
                "fledgling-initiate-1",
                Optional.of(Side.VAMPIRES),
                590,
                Map.of(
                    Side.VAMPIRES,
                    new Tally.Blows(26, 22.879995F, 0, 0.0F),
                    Side.HUNTERS,
                    new Tally.Blows(0, 0.0F, 9, 32.0F)),
                Map.of(
                    Side.VAMPIRES,
                    Set.of("vampire bloodline nightborn:occult"),
                    Side.HUNTERS,
                    Set.of("hunter kit nightborn:crossbow", "hunter path nightborn:seeker")),
                new DownLog.Summary(1, 1, 0, OptionalDouble.of(2.35)),
                Map.of(Side.VAMPIRES, vampires, Side.HUNTERS, SideStats.NONE),
                OptionalDouble.of(0.5949949026107788))),
        Arguments.of(
            new RoundResult(
                "adult-hunter-3-house",
                Optional.empty(),
                3600,
                Map.of(),
                Map.of(),
                DownLog.Summary.NONE,
                Map.of(),
                OptionalDouble.empty())));
  }

  @ParameterizedTest
  @MethodSource("rounds")
  @DisplayName("a round written as a line reads back as the same round")
  void roundTrip(final RoundResult round) {
    assertEquals(round, RoundJson.read(RoundJson.write(round)));
  }

  @ParameterizedTest
  @MethodSource("rounds")
  @DisplayName("a report built from rounds read back is the report built from the rounds")
  void sameReport(final RoundResult round) {
    final List<Matchup> matchups = Matchup.ALL;
    assertEquals(
        new BalanceReport(matchups, List.of(round)).markdown(),
        new BalanceReport(matchups, List.of(RoundJson.read(RoundJson.write(round)))).markdown());
  }
}
