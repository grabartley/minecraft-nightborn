package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.mob.stage.VampireStage;
import com.grahambartley.nightborn.rank.RankNeeds;
import java.util.Optional;

public final class TierPoints {

  private TierPoints() {}

  public static int vampire(final Optional<VampireStage> stage) {
    return stage.flatMap(s -> s.skills().points()).orElse(0);
  }

  public static int hunter(final RankNeeds needs, final int tier) {
    return needs.pointsFor(tier).orElse(0);
  }
}
