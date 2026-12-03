package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TierGridTest {

  @ParameterizedTest(name = "{0} lands in cell {1},{2}: {3}")
  @CsvSource({
    "adult-hunter-1, 1, 1, true",
    "fledgling-master-1, 0, 3, true",
    "adult-hunter-3, 1, 1, false",
    "adult-hunter-1-house, 1, 1, false",
    "player-adult-hunter-1, 1, 1, false"
  })
  void cells(final String key, final int stage, final int rank, final boolean present) {
    final Matchup matchup = Matchup.chosen(key).get(0);
    final MatchupRow row =
        MatchupRow.of(
            matchup,
            List.of(
                MatchupRowTest.round(
                    key, Optional.of(Side.VAMPIRES), 400, DownLog.Summary.NONE, 0.5)));
    final TierGrid grid = new TierGrid(List.of(row));
    assertEquals(present, grid.cell(stage, rank).isPresent());
    assertEquals(false, grid.cell(3, 0).isPresent());
  }
}
