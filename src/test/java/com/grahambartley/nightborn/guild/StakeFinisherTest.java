package com.grahambartley.nightborn.guild;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StakeFinisherTest {

  private static StakeFinisher.Candidate candidate(final String spec) {
    final String[] parts = spec.split("@");
    final String state = parts.length > 3 ? parts[3] : "free";
    return new StakeFinisher.Candidate(
        Integer.parseInt(parts[0]),
        Double.parseDouble(parts[1]),
        state.equals("pressed"),
        Float.parseFloat(parts[2]),
        state.equals("declined"));
  }

  private static List<StakeFinisher.Candidate> others(final String spec) {
    return spec.isEmpty()
        ? List.of()
        : Arrays.stream(spec.split(";")).map(StakeFinisherTest::candidate).toList();
  }

  @ParameterizedTest(name = "me {0}, others {1}: finishes {2}")
  @CsvSource({
    "1@4.0@1.0, '', true",
    "1@4.0@1.0, '1@4.0@1.0', true",
    "1@4.0@1.0, '2@9.0@1.0;3@16.0@1.0', true",
    "1@9.0@1.0, '2@4.0@1.0', false",
    "1@4.0@1.0, '2@4.0@1.0', true",
    "2@4.0@1.0, '1@4.0@1.0', false",
    "1@9.0@1.0, '2@4.0@1.0@pressed', true",
    "1@9.0@1.0@pressed, '2@16.0@0.2', false",
    "1@4.0@0.5@pressed, '2@1.0@0.9@pressed', false",
    "1@4.0@0.9@pressed, '2@1.0@0.5@pressed', true",
    "1@4.0@0.5@pressed, '2@1.0@0.5@pressed', true",
    "1@9.0@1.0, '2@4.0@1.0@declined', true",
    "1@4.0@1.0@declined, '2@9.0@1.0', false",
    "1@4.0@1.0@declined, '', false"
  })
  @DisplayName(
      "the nearest hunter not fought in melee stakes; if all are fought, the healthiest does,"
          + " and one that gave up is passed over")
  void picksTheFinisher(final String me, final String others, final boolean finishes) {
    assertEquals(finishes, StakeFinisher.chosen(candidate(me), others(others)));
  }
}
