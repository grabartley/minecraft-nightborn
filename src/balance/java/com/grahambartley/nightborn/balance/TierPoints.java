package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.rank.RankNeeds;
import java.util.List;

public final class TierPoints {

  public static final List<Integer> STAGE_POINTS = List.of(6, 16, 30, 48);

  private TierPoints() {}

  public static int vampire(final int tier) {
    return STAGE_POINTS.get(Math.max(0, Math.min(tier, STAGE_POINTS.size() - 1)));
  }

  public static int hunter(final RankNeeds needs, final int tier) {
    return needs.pointsFor(tier).orElse(0);
  }
}
