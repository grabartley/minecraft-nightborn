package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReportMarkdownTest {

  @ParameterizedTest(name = "{0} rounds of {1} show {2}")
  @CsvSource(
      delimiter = ';',
      value = {
        "2;adult-hunter-1-house;## A vampire's house",
        "2;adult-hunter-1-sunlight;## Sunlight in reach",
        "2;adult-hunter-1-prepared;## Prepared ground",
        "2;adult-hunter-1;| adult | - | 100% in 30.0 s | - | - |",
        "2;adult-hunter-1;| adult-hunter-1 | vampires | nightborn:noble/mesmerise | 2 | 2.00 |",
        "2;adult-hunter-1;| adult-hunter-1 | hunters | nightborn:sun | 4.0 |",
        "2;adult-hunter-1;| 2 | 2 | 0 | 0 | 100% | 30.0 | 2 | 2 | 0 | 1.5 |",
        "2;adult-hunter-1;| Same-tier duel, average seconds | adult-hunter-1 | 30.0 s |  | 30.0 s to 60.0 s | yes | yes |",
        "2;adult-hunter-1;| Lone duel, open ground at night, vampire share | adult-hunter-1 | 100% | 34% to 100% | 55% to 65% | no | no |",
        "2;adult-hunter-3;| 2.50 |"
      })
  void sections(final int rounds, final String key, final String expected) {
    final Matchup matchup = Matchup.chosen(key).get(0);
    final List<RoundResult> results = new ArrayList<>();
    for (int i = 0; i < rounds; i++) {
      results.add(
          new RoundResult(
              key,
              Optional.of(Side.VAMPIRES),
              600,
              Map.of(),
              Map.of(Side.VAMPIRES, Set.of(), Side.HUNTERS, Set.of()),
              new DownLog.Summary(1, 1, 0, OptionalDouble.of(1.5)),
              Map.of(
                  Side.VAMPIRES,
                  new SideStats(
                      1,
                      60.0,
                      0,
                      0,
                      600,
                      0,
                      0,
                      0,
                      0,
                      2.5,
                      1,
                      0,
                      0,
                      1,
                      Map.of("nightborn:noble/mesmerise", 1),
                      Map.of()),
                  Side.HUNTERS,
                  new SideStats(
                      1,
                      24.0,
                      0,
                      0,
                      600,
                      0,
                      0,
                      0,
                      0,
                      0,
                      0,
                      0,
                      0,
                      0,
                      Map.of(),
                      Map.of("nightborn:sun", 2.0))),
              OptionalDouble.of(0.3)));
    }
    final String markdown = new BalanceReport(List.of(matchup), results).markdown();
    assertEquals(true, markdown.contains(expected), markdown);
  }
}
