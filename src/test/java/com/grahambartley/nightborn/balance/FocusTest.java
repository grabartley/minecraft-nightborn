package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FocusTest {

  @ParameterizedTest(name = "targets {0} give {1} attackers a target")
  @CsvSource({"'a a a', 3.0", "'a b c', 1.0", "'a a b -', 1.5", "'- -', -1.0", "'', -1.0"})
  void attackersPerTarget(final String targets, final double want) {
    final List<String> aimed = new ArrayList<>();
    for (final String target : targets.isBlank() ? new String[0] : targets.split(" ")) {
      aimed.add(target.equals("-") ? null : target);
    }
    assertEquals(want, Focus.attackersPerTarget(aimed).orElse(-1.0), 1e-9);
  }

  @ParameterizedTest(name = "a team of {0} is measured {1}")
  @CsvSource({"1, false", "2, false", "3, true", "5, true"})
  void counts(final int size, final boolean want) {
    assertEquals(want, Focus.counts(size));
  }
}
