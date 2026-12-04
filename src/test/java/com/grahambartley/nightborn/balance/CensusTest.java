package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CensusTest {

  @ParameterizedTest(name = "{0}, top {1}: {2}")
  @CsvSource(
      delimiter = '|',
      value = {
        "bolt=5 hunter=3 vampire=4 | 2 | bolt=5 vampire=4",
        "bolt=5 hunter=3 vampire=4 | 5 | bolt=5 vampire=4 hunter=3",
        "trap=2 bolt=2 hunter=9 | 3 | hunter=9 bolt=2 trap=2",
        "bolt=1 | 0 | ''",
        "'' | 5 | ''"
      })
  @DisplayName("the most common entities come first, ties by name")
  void top(final String counts, final int limit, final String expected) {
    assertEquals(
        expected.isEmpty() ? List.of() : List.of(expected.split(" ")),
        Census.top(counts(counts), limit));
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {"bolt=5 hunter=3 vampire=4 | 12", "bolt=1 | 1", "'' | 0"})
  @DisplayName("the total adds every type")
  void total(final String counts, final int total) {
    assertEquals(total, Census.total(counts(counts)));
  }

  private static Map<String, Integer> counts(final String text) {
    return text.isEmpty()
        ? Map.of()
        : Arrays.stream(text.split(" "))
            .map(pair -> pair.split("="))
            .collect(Collectors.toMap(pair -> pair[0], pair -> Integer.parseInt(pair[1])));
  }
}
