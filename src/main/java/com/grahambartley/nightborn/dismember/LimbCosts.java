package com.grahambartley.nightborn.dismember;

import com.mojang.serialization.Codec;
import java.util.Collection;
import java.util.Map;

public record LimbCosts(Map<LimbLoss, LimbCost> costs) {

  public static final LimbCosts DEFAULT =
      new LimbCosts(
          Map.of(
              LimbLoss.ONE_LEG, new LimbCost(-0.4F, -0.1F, 0.0F, false),
              LimbLoss.MAIN_ARM, new LimbCost(0.0F, 0.0F, -0.25F, true),
              LimbLoss.SILVER_LEG, new LimbCost(-0.15F, 0.0F, 0.0F, true),
              LimbLoss.SILVER_ARM, new LimbCost(0.0F, 0.0F, -0.15F, true)));

  public static final Codec<LimbCosts> CODEC =
      Codec.unboundedMap(LimbLoss.CODEC, LimbCost.CODEC).xmap(LimbCosts::new, LimbCosts::costs);

  public LimbCosts {
    costs = Map.copyOf(costs);
  }

  public LimbCost of(final LimbLoss loss) {
    return costs.getOrDefault(loss, LimbCost.NONE);
  }

  public LimbCost total(final Collection<LimbLoss> losses) {
    return losses.stream().map(this::of).reduce(LimbCost.NONE, LimbCost::plus);
  }
}
