package com.grahambartley.nightborn.balance;

import java.util.List;
import java.util.Optional;

public final class TierGrid {

  private final MatchupRow[][] cells = new MatchupRow[Tier.STAGES.size()][Tier.RANKS.size()];

  public TierGrid(final List<MatchupRow> rows) {
    for (final MatchupRow row : rows) {
      final Matchup matchup = row.matchup();
      if (matchup.npcOnly()
          && matchup.size() == 1
          && matchup.scene() == Scene.OPEN
          && matchup.tierGap().isPresent()
          && row.rounds() > 0) {
        cells[matchup.vampires().tier().getAsInt()][matchup.hunters().tier().getAsInt()] = row;
      }
    }
  }

  public Optional<MatchupRow> cell(final int stage, final int rank) {
    return Optional.ofNullable(cells[stage][rank]);
  }
}
