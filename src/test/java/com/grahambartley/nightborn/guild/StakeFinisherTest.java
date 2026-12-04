package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StakeFinisherTest {

  private static List<StakeFinisher.Candidate> others(final String spec) {
    return spec.isEmpty()
        ? List.of()
        : Arrays.stream(spec.split(";"))
            .map(entry -> entry.split("@"))
            .map(
                entry ->
                    new StakeFinisher.Candidate(
                        Integer.parseInt(entry[0]), Double.parseDouble(entry[1]), entry.length < 3))
            .toList();
  }

  @ParameterizedTest(name = "me {0} at {1}, others {2}: finishes {3}")
  @CsvSource({
    "1, 4.0, '', true",
    "1, 4.0, '1@4.0', true",
    "1, 4.0, '2@9.0;3@16.0', true",
    "1, 9.0, '2@4.0', false",
    "1, 4.0, '2@4.0', true",
    "2, 4.0, '1@4.0', false",
    "1, 9.0, '2@4.0@idle', true",
    "1, 9.0, '2@4.0@idle;3@1.0', false"
  })
  @DisplayName(
      "only the nearest hunter fighting the vampire draws its stake, and a tie goes to the lower id")
  void onlyTheNearestFinishes(
      final int id, final double distance, final String others, final boolean finishes) {
    assertEquals(
        finishes,
        StakeFinisher.chosen(new StakeFinisher.Candidate(id, distance, true), others(others)));
  }
}
